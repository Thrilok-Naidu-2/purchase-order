package com.marksandspencer.extractor.handler;


import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.marksandspencer.extractor.domain.kafka.PurchaseOrderMsg;
import com.marksandspencer.extractor.exception.PurchaseOrderEventHandlerException;
import com.marksandspencer.extractor.handler.event.PurchaseOrderEventHandler;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.util.PurchaseOrderMsgCreator;
import com.marksandspencer.extractor.util.ReportResponseGenerator;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class KafkaMessageHandlerTest {

    private ValidationJsonUtils validationJsonUtils = new ValidationJsonUtils("resource:/contract/raml/responses/purchase-order-msg.schema.json");

    private static final String ORDER_NUMBER = "4033565746";

    private static final String TIMESTAMP_NEW = "2018-12-17T01:32:07Z";

    private static final String MESSAGE_TIMESTAMP = "2018-12-17T00:32:07Z";

    @InjectMocks
    private KafkaMessageHandler kafkaMessageHandler;

    @Mock
    private KafkaMessageParser kafkaMessageParser;

    @Mock
    private PurchaseOrderEventHandler purchaseOrderEventHandler;

    public static ConsumerRecord<String, String> consumerRecord;

    @BeforeAll
    public static void createConsumerRecord() throws IOException {
        consumerRecord = new ConsumerRecord<String, String>("test_topic",
                0, 0L, "mykey", PurchaseOrderMsgCreator.createBareMinimumPurchaseOrderMsgJson());

    }


    @Test
    @DisplayName("Test case to verify kafkaMessageHandler.process is working as expected")
    public void testProcess() throws IOException, ProcessingException {
        final PurchaseOrderMsg purchaseOrderMsg = PurchaseOrderMsgCreator.createBareMinimumPurchaseOrderMsg();
        when(kafkaMessageParser.unmarshal(consumerRecord)).thenReturn(purchaseOrderMsg);

        kafkaMessageHandler.process(consumerRecord);

        verify(kafkaMessageParser, times(1)).unmarshal(consumerRecord);
        verify(purchaseOrderEventHandler, times(1)).process(purchaseOrderMsg);

        final ProcessingReport result = validationJsonUtils.getJsonValidationReport(purchaseOrderMsg);

        assertTrue(result.isSuccess(), ReportResponseGenerator.getReportResponse(result));
    }

    @Test
    @DisplayName("Test case to verify kafkaMessageHandler.process catches Kafka exception")
    public void testProcessForKafkaException() throws IOException {
        when(kafkaMessageParser.unmarshal(consumerRecord)).thenThrow(new PurchaseOrderEventHandlerException("Message unsuccessfully read from Kafka due to invalid JSON."));

        kafkaMessageHandler.process(consumerRecord);

        verify(kafkaMessageParser, times(1)).unmarshal(consumerRecord);
        verify(purchaseOrderEventHandler, times(0)).process(any(PurchaseOrderMsg.class));
    }

    @Test
    @DisplayName("Test case to verify kafkaMessageHandler.process catches purchaseOrderEventHandler exception")
    public void testProcessForPurchaseOrderHandlerException() throws IOException {
        final PurchaseOrderMsg purchaseOrderMsg = PurchaseOrderMsgCreator.createBareMinimumPurchaseOrderMsg();
        when(kafkaMessageParser.unmarshal(consumerRecord)).thenReturn(purchaseOrderMsg);
        doThrow(new PurchaseOrderEventHandlerException("")).when(purchaseOrderEventHandler).process(purchaseOrderMsg);

        kafkaMessageHandler.process(consumerRecord);

        verify(kafkaMessageParser, times(1)).unmarshal(consumerRecord);
        verify(purchaseOrderEventHandler, times(1)).process(any(PurchaseOrderMsg.class));
    }


}
