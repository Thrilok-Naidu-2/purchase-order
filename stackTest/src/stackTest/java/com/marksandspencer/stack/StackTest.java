package com.marksandspencer.stack;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ibm.mq.jms.MQQueueConnectionFactory;
import com.marksandspencer.stack.configuration.ApplicationConfig;
import com.marksandspencer.stack.configuration.MqPrimaryConfig;
import com.marksandspencer.stack.domain.PurchaseOrder;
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
import org.apache.http.ProtocolVersion;
import org.apache.http.StatusLine;
import org.apache.http.auth.AuthenticationException;
import org.apache.http.message.BasicHttpResponse;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.json.JSONException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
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
import org.springframework.jms.core.JmsTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import java.io.FileReader;
import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Future;
import java.util.logging.ErrorManager;

import static com.marksandspencer.stack.helper.JsonUtil.getJsonFromHttpResponse;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the MQ -> Webservice API connection.
 */
@ExtendWith(SpringExtension.class)
@DirtiesContext
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@SpringBootTest(classes = {ApplicationConfig.class,  MqPrimaryConfig.class})
public class StackTest {

    private static final String EXPECTED_RESULT_JSON_FILENAME = "expected_result.json";

    private static final String PO_JSON_FILENAME = "purchase-order-msg.json";

    private static final String PATH_BASE = "/api/purchaseorder/v1/";

    private static final String PATH_INITIAL_ORDER_REF = "details/";

    private static final String APPLICATION_NAME = "?applicationName=test";

    private static final int POLLING_INTERVAL_MS = 1000;

    @Value("${wait.time}")
    private int waitTime;

    @Value("${spring.kafka.topic}")
    private String topic;

    @Autowired
    private ApplicationConfig applicationConfig;

    @Autowired
    private JmsTemplate jmsTemplate;

    @Autowired
    private MQQueueConnectionFactory mqQueueConnectionFactory;

    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;

    @Autowired
    private HttpUtils httpUtils;

    private String baseApiPath;

    private String expected;

    private String expectedId = "2117208713";

    private String offset = "1";

    private String expectedInitialOrderRef = "Q117335754";

    private String jsonMessage;

    private HttpResponse response;


    private final KafkaTemplate<String, String> kafkaTemplate;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    public StackTest(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @BeforeAll
    public static void setUpEnvVars() {
        System.setProperty("com.ibm.mq.cfg.useIBMCipherMappings", "false");
    }

    @BeforeEach
    public void setup() {
        baseApiPath = applicationConfig.getEndpoint() + PATH_BASE;
    }

    public void tearDown() {
        purchaseOrderRepository.deleteById(expectedId);
    }

    @Test
    public void shouldGetLocationWhenMessageIsPushedToMq() throws Exception {
        useJsonFromFile(PO_JSON_FILENAME);
        expectFromFile(EXPECTED_RESULT_JSON_FILENAME);
        podStatusCheck();
        assertExpectedNotInDatabase();
        putMessageToKafka();
        //sendToPurchaseOrderMq();
        pollRequests(PATH_INITIAL_ORDER_REF + expectedInitialOrderRef + APPLICATION_NAME);

        assertResponseAsExpected();
    }

    private void podStatusCheck() throws IOException, InterruptedException {
            KubeConfig kubeConfig =  KubeConfig.loadKubeConfig(new FileReader(System.getenv("DEV_KUBE_CONFIG_PATH")));
            ApiClient client = ClientBuilder.kubeconfig((kubeConfig)).build();
            Configuration.setDefaultApiClient(client);
            AppsV1Api appsApi = new AppsV1Api();
            List<String> deploymentNames = Arrays.asList("purchase-order-service-extractor-n","purchase-order-service-webservice-n");
            String namespace = "esi-dev";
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
                    e.printStackTrace();
                }
            });
            Thread.sleep(10000);
    }

    private void putMessageToKafka() {
        try {
            ProducerRecord<String, String> producerRecord = new ProducerRecord<>(topic, jsonMessage);
            Future<SendResult<String, String>> record = kafkaTemplate.send(producerRecord);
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

    private void sendToPurchaseOrderMq() throws TransformerException {
        jmsTemplate.send(session -> session.createTextMessage(jsonMessage));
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

}
