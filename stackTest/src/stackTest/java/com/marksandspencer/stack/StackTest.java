package com.marksandspencer.stack;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.marksandspencer.stack.configuration.ApplicationConfig;
import com.marksandspencer.stack.domain.PurchaseOrder;
import com.marksandspencer.stack.domain.event.PurchaseOrderEvent;
import com.marksandspencer.stack.helper.HttpUtils;
import com.marksandspencer.stack.repository.PurchaseOrderRepository;
import com.marksandspencer.utils.files.FileUtils;
import io.kubernetes.client.openapi.ApiClient;
import io.kubernetes.client.openapi.ApiException;
import io.kubernetes.client.openapi.Configuration;
import io.kubernetes.client.openapi.apis.AppsV1Api;
import io.kubernetes.client.openapi.models.V1Deployment;
import io.kubernetes.client.openapi.models.V1DeploymentSpec;
import io.kubernetes.client.util.ClientBuilder;
import io.kubernetes.client.util.KubeConfig;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthenticationException;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.config.SaslConfigs;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.json.JSONException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.xml.sax.SAXException;

import org.apache.kafka.clients.CommonClientConfigs;

import javax.xml.parsers.ParserConfigurationException;
import java.io.FileReader;
import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import static com.marksandspencer.stack.helper.JsonUtil.getJsonFromHttpResponse;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the Kafka -> Webservice API connection.
 */
@ExtendWith(SpringExtension.class)
@DirtiesContext
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@SpringBootTest(classes = {ApplicationConfig.class})
public class StackTest {

    private static final String EXPECTED_RESULT_JSON_FILENAME = "expected_result.json";

    private static final String PO_JSON_FILENAME = "purchase-order-msg.json";

    private static final String PATH_BASE = "/api/purchaseorder/v1/";

    private static final String PATH_INITIAL_ORDER_REF = "details/";

    private static final String APPLICATION_NAME = "?applicationName=test";

    private static final int POLLING_INTERVAL_MS = 1000;

    @Value("${wait.time}")
    private int waitTime;

    @Value("#{'${stackTest.deploymentNames}'.split(',')}")
    private List<String> deploymentNames;

    @Value("${spring.kafka.sourceTopic}")
    private String sourceTopic;

    @Value("${spring.kafka.destinationTopic}")
    private String destinationTopic;

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServer;

    @Value("${spring.kafka.group}")
    private String groupId;

    @Value("${spring.kafka.properties.sasl.jaas.config}")
    private String jaasConfig;

    @Autowired
    private ApplicationConfig applicationConfig;

    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;

    @Autowired
    private HttpUtils httpUtils;

    private String baseApiPath;

    private String expected;

    private static final String msgID = "0000004564028361";

    private static final String EXPECTED_ORDER_NO = "2117208713";

    private String expectedId = "2117208712";

    private String expectedInitialOrderRef = "Q117335754";

    private String namespace = "esi-dev";

    public static final int OFFSET_DIFFERENCE_BETWEEN_SOURCE_AND_DESTINATION_TOPICS = 209;

    private long offset;

    private String jsonMessage;

    private HttpResponse response;

    private final KafkaTemplate<String, String> kafkaTemplate;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    public StackTest(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @BeforeEach
    public void setup() {
        baseApiPath = applicationConfig.getEndpoint() + PATH_BASE;
    }

    public void tearDown() {
        purchaseOrderRepository.deleteById(expectedId);
    }

    @Test
    public void shouldGetLocationWhenMessageIsPushedToKafka() throws Exception {
        //podStatusCheck();
        useJsonFromFile(PO_JSON_FILENAME);
        expectFromFile(EXPECTED_RESULT_JSON_FILENAME);
        assertExpectedNotInDatabase();
        putMessageToKafka();
        checkForEventOutput();
        pollRequests(PATH_INITIAL_ORDER_REF + expectedInitialOrderRef + APPLICATION_NAME);
        assertResponseAsExpected();
    }

    private void checkForEventOutput() throws IOException, InterruptedException {
        Consumer<String, String> consumer = createConsumer();
        consumer.subscribe(Collections.singletonList(destinationTopic));
        int pollTryCount = 0;
        /*
        * Here we are trying to fetch the message using the offset for that consumer.seekToEnd() is not consistent in returning the last offset
        * So here we are using the offset difference between source and destination topic and adding this difference
        * with last offset of source topic will give the latest offset of destination topic
        * By this way we can get the latest offset of destination topic to poll the correct message using consumer.seek()
        * Without the consumer.seek() method the message returned from polling will be random and hard to predict and assert
        */
        offset += OFFSET_DIFFERENCE_BETWEEN_SOURCE_AND_DESTINATION_TOPICS;
        while (true) {
            //consumer.seekToEnd(Collections.singletonList(new TopicPartition(destinationTopic,0)));
            final ConsumerRecords<String, String> receivedPOEvent = consumer.poll(Duration.ofMillis(15000));
            //consumer.seek(new TopicPartition(destinationTopic,0),offset);
            if (receivedPOEvent.count() == 0) {
                pollTryCount++;
                if (pollTryCount > 5) {
                    System.out.println("Failing the testcase as there are no records polled from consumer");
                    assertEquals(false , receivedPOEvent.isEmpty());
                    break;
                }
                continue;
            }
            if (receivedPOEvent.count() > 0) {
                assertEquals(receivedPOEvent.isEmpty(), false);
                pollKafkaTopicAndAssertEventData(receivedPOEvent);
                consumer.commitAsync();
                break;
            }
        }
        consumer.close();
    }

    private void pollKafkaTopicAndAssertEventData(final ConsumerRecords<String, String> receivedPOEvent) throws InterruptedException, IOException {
        assertNotNull(receivedPOEvent.records(new TopicPartition(destinationTopic, 0)).get(0), "Product Event not sent");
        PurchaseOrderEvent poEventData = new ObjectMapper().readValue(receivedPOEvent.records(new TopicPartition(destinationTopic, 0)).get(0).value(), PurchaseOrderEvent.class);
        assertEventData(poEventData);
    }

    private void assertEventData(PurchaseOrderEvent poEventData) {
        assertEquals(msgID, poEventData.getData().getMessageId());
        assertNotNull(poEventData.getData());
        assertEquals(EXPECTED_ORDER_NO, poEventData.getData().getOrderNumber());
    }

    private void podStatusCheck() throws IOException, InterruptedException {
            KubeConfig kubeConfig =  KubeConfig.loadKubeConfig(new FileReader(System.getenv("DEV_KUBE_CONFIG_PATH")));
            ApiClient client = ClientBuilder.kubeconfig((kubeConfig)).build();
            Configuration.setDefaultApiClient(client);
            AppsV1Api appsApi = new AppsV1Api();
            deploymentNames.stream().forEach(deploymentName ->{
                try {
                    V1Deployment deployment = appsApi.readNamespacedDeployment(deploymentName, namespace, null);
                    V1DeploymentSpec spec = deployment.getSpec();
                    if (spec.getReplicas() == 0) {
                        logger.info("No pod is up for the deployment: " + deploymentName);
                        spec.setReplicas(1);
                        appsApi.replaceNamespacedDeployment(deploymentName, namespace, deployment, null, null, null, null);
                        logger.info("The pod is up for the deployment: " + deploymentName);
                        Thread.sleep(15000);
                    }
                } catch (ApiException | InterruptedException e) {
                    fail("The  given Deployment: "+deploymentName+" not found in the cluster");
                    e.printStackTrace();
                }
            });
            Thread.sleep(10000);
    }

    private void putMessageToKafka() throws ExecutionException, InterruptedException {
        try {
            ProducerRecord<String, String> producerRecord = new ProducerRecord<>(sourceTopic,0,null, jsonMessage);
            Future<SendResult<String, String>> record = kafkaTemplate.send(producerRecord);
            offset = record.get().getRecordMetadata().offset();
            kafkaTemplate.flush();
        } catch (Exception exception) {
            throw exception;
        }
    }

    private void expectFromFile(final String fileName) {
        expected = FileUtils.readFile(fileName);
    }

    private void useJsonFromFile(final String fileName) throws ParserConfigurationException, SAXException, IOException {
        jsonMessage = FileUtils.readFile(fileName);
    }

    private void pollRequests(final String path) throws InterruptedException, AuthenticationException, IOException {
        Instant start = getCurrentTime();
        Instant expired = start.plus(waitTime, ChronoUnit.SECONDS);

        System.out.println("Asleep");
        while (!isSuccessfulResponse() && expired.isAfter(getCurrentTime())) {
            sendRequest(path);
            Thread.sleep(POLLING_INTERVAL_MS);
        }
        System.out.println("Awake");
    }

    private Instant getCurrentTime() {
        return Instant.now();
    }

    private boolean isSuccessfulResponse() {
        return response != null && isResponseStatusSuccess();
    }


    private void sendRequest(final String path) throws AuthenticationException, IOException {
        response = httpUtils.sendRequest(baseApiPath + path);
    }

    private void assertExpectedNotInDatabase() {
        Optional<PurchaseOrder> optionalPurchaseOrder = purchaseOrderRepository.findById(expectedId);

        if (optionalPurchaseOrder.isPresent()) {
            System.out.println("WARNING: Location '" + optionalPurchaseOrder.get().getOrderNumber() + "' left in db, probably from previous failed test. This should not have happened, please investigate the reason... Deleting now ...");
            purchaseOrderRepository.deleteById(expectedId);
        }

        optionalPurchaseOrder = purchaseOrderRepository.findById(expectedId);
        assertThat(optionalPurchaseOrder).isEmpty();
    }


    private void assertResponseAsExpected() throws IOException, JSONException {
        assertResponseStatusIsSuccess();
        assertResponseFieldsAsExpected();
    }

    private void assertResponseStatusIsSuccess() {
        assertTrue(isResponseStatusSuccess());
    }

    private void assertResponseFieldsAsExpected() throws IOException, JSONException {
        final JsonNode json = getJsonFromHttpResponse(response);
        ArrayNode array = (ArrayNode) json;
        ObjectNode object = (ObjectNode) array.get(0);
        object.remove("offset");
        object.put("offset" , "1");
        //  No extra attributes, and non-strict array ordering
        JSONAssert.assertEquals(expected, object.toString(), JSONCompareMode.NON_EXTENSIBLE);
    }

    private boolean isResponseStatusSuccess() {
        return response.getStatusLine().getStatusCode() == HttpStatus.OK.value();
    }

    private  Consumer<String, String> createConsumer() {
        final Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServer);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "stackTest-consumer");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,"latest");
        props.put(ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG, 10000);
        props.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, 30000);
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG,"false");
        props.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG,"1");
        props.put(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG, "SASL_SSL");
        props.put(SaslConfigs.SASL_MECHANISM, "PLAIN");
        props.put(SaslConfigs.SASL_JAAS_CONFIG, jaasConfig );

        // Create the consumer using props.
        final Consumer<String, String> consumer = new KafkaConsumer<>(props);
        return consumer;
    }

}
