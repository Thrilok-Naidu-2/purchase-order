package com.marksandspencer.stack;

import com.fasterxml.jackson.databind.JsonNode;
import com.marksandspencer.stack.configuration.ApplicationConfig;
import com.marksandspencer.stack.configuration.DatabaseConfig;
import com.marksandspencer.stack.configuration.MongoConfig;
import com.marksandspencer.stack.configuration.SecurityConfig;
import com.marksandspencer.stack.domain.PurchaseOrder;
import com.marksandspencer.stack.helper.HttpUtils;
import com.marksandspencer.stack.repository.PurchaseOrderRepository;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthenticationException;
import org.json.JSONException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static com.marksandspencer.stack.helper.FileUtils.getJsonFromFile;
import static com.marksandspencer.stack.helper.JsonUtil.getJsonFromHttpResponse;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertTrue;


/**
 * Tests for the MQ -> Webservice API connection.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = {ApplicationConfig.class, SecurityConfig.class, MongoConfig.class, DatabaseConfig.class})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class StackTest {

    private static final String EXPECTED_RESULT_JSON_FILENAME = "expected_result.json";

    private static final String PO_JSON_FILENAME = "purchase-order-msg.json";

    private static final String FIELD_ID = "orderNumber";

    private static final String PATH_BASE = "/api/purchaseorder/v1/";

    private static final String PATH_INITIAL_ORDER_REF = "details/";


    private static final int POLLING_INTERVAL_MS = 1000;

    @Value("${wait.time}")
    private int waitTime;

    @Autowired
    private ApplicationConfig applicationConfig;

    @Autowired
    private JmsTemplate jmsTemplate;


    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;

    @Autowired
    private HttpUtils httpUtils;

    private String baseApiPath;

    private JsonNode expected;

    private String expectedId = "11111111";

    private String expectedInitialOrderRef = "F111111TEST";

    private JsonNode jsonMessage;


    private HttpResponse response;

    @BeforeEach
    public void setup() {
        baseApiPath = applicationConfig.getEndpoint() + PATH_BASE;
    }

    @AfterAll
    public void tearDown() {
        purchaseOrderRepository.deleteById(expectedId);
    }

    @Test
    public void shouldGetLocationWhenMessageIsPushedToMq() throws Exception {
        useJsonFromFile(PO_JSON_FILENAME);
        expectFromFile(EXPECTED_RESULT_JSON_FILENAME);

        assertExpectedNotInDatabase();

        sendToPurchaseOrderMq();
        pollRequests(PATH_INITIAL_ORDER_REF + expectedInitialOrderRef);

        assertResponseAsExpected();
    }


    private void expectFromFile(final String fileName) {
        expected = getJsonFromFile(fileName);
        expectedId = getPurchaseOrderNumber();
        System.out.println("expected - " + expected);
        System.out.println("expectedId - " + expectedId);
    }

    private void useJsonFromFile(final String fileName) throws ParserConfigurationException, SAXException, IOException {
        jsonMessage = getJsonFromFile(fileName);
    }

    private void sendToPurchaseOrderMq() throws TransformerException {
        final String message = jsonMessage.asText();
        System.out.println("Message to MQ - " + message);
        jmsTemplate.send(session -> session.createTextMessage(message));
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

    private String getPurchaseOrderNumber() {
        return expected.get(0).get(FIELD_ID).asText();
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
        //  No extra attributes, and non-strict array ordering
        JSONAssert.assertEquals(expected.toString(), json.toString(), JSONCompareMode.NON_EXTENSIBLE);
    }

    private boolean isResponseStatusSuccess() {
        return response.getStatusLine().getStatusCode() == HttpStatus.OK.value();
    }

}
