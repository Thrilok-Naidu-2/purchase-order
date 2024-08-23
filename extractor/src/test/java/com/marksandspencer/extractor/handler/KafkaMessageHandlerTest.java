package com.marksandspencer.extractor.handler;


import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.marksandspencer.extractor.domain.persistence.PurchaseOrder;
import com.marksandspencer.extractor.domain.persistence.kafka.PurchaseOrderMsg;
import com.marksandspencer.extractor.exception.PurchaseOrderHandlerException;
import com.marksandspencer.extractor.factory.PurchaseOrderFactory;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.PurchaseOrderRepository;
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
    private PurchaseOrderHandler purchaseOrderHandler;

    @Mock
    private PurchaseOrderReconHandler purchaseOrderReconHandler;

    @Mock
    private PurchaseOrderRepository purchaseOrderRepository;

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
        verify(purchaseOrderRepository, times(1)).findByOrderNumber(purchaseOrderMsg.getPayload().getOrderNumber());
        verify(purchaseOrderHandler, times(1)).processMessage(purchaseOrderMsg);
        verify(purchaseOrderReconHandler, times(1)).process(purchaseOrderMsg);

        final ProcessingReport result = validationJsonUtils.getJsonValidationReport(purchaseOrderMsg);

        assertTrue(result.isSuccess(), ReportResponseGenerator.getReportResponse(result));
    }

    @Test
    @DisplayName("Test case to verify kafkaMessageHandler.process catches Kafka exception")
    public void testProcessForKafkaException() throws IOException {
        when(kafkaMessageParser.unmarshal(consumerRecord)).thenThrow(new PurchaseOrderHandlerException("Message unsuccessfully read from Kafka due to invalid JSON."));

        kafkaMessageHandler.process(consumerRecord);

        verify(kafkaMessageParser, times(1)).unmarshal(consumerRecord);
        verify(purchaseOrderRepository, times(0)).findByOrderNumber(any(String.class));
        verify(purchaseOrderHandler, times(0)).processMessage(any(PurchaseOrderMsg.class));
    }

    @Test
    @DisplayName("Test case to verify kafkaMessageHandler.process catches purchaseOrderHandler exception")
    public void testProcessForPurchaseOrderHandlerException() throws IOException {
        final PurchaseOrderMsg purchaseOrderMsg = PurchaseOrderMsgCreator.createBareMinimumPurchaseOrderMsg();
        when(kafkaMessageParser.unmarshal(consumerRecord)).thenReturn(purchaseOrderMsg);
        doThrow(new PurchaseOrderHandlerException("")).when(purchaseOrderHandler).processMessage(purchaseOrderMsg);

        kafkaMessageHandler.process(consumerRecord);

        verify(kafkaMessageParser, times(1)).unmarshal(consumerRecord);
        verify(purchaseOrderRepository, times(1)).findByOrderNumber(any(String.class));
        verify(purchaseOrderHandler, times(1)).processMessage(any(PurchaseOrderMsg.class));
    }

    @Test
    @DisplayName("Test case to verify kafkaMessageHandler.process Ignores Out of Sequence messages")
    public void testProcessForOutOfSequenceMsg() throws IOException {
        final PurchaseOrderMsg outOfSequencePurchaseOrderMsg = PurchaseOrderMsgCreator.createBareMinimumPurchaseOrderMsg();
        final PurchaseOrder purchaseOrderFromDB = PurchaseOrderFactory.createPurchaseOrderForIdTimestampAndMessageId(ORDER_NUMBER, TIMESTAMP_NEW, "0000002231217780");
        when(kafkaMessageParser.unmarshal(consumerRecord)).thenReturn(outOfSequencePurchaseOrderMsg);
        when(purchaseOrderRepository.findByOrderNumber(ORDER_NUMBER)).thenReturn(purchaseOrderFromDB);

        kafkaMessageHandler.process(consumerRecord);

        verify(kafkaMessageParser, times(1)).unmarshal(consumerRecord);
        verify(purchaseOrderRepository, times(1)).findByOrderNumber(any(String.class));
        verify(purchaseOrderHandler, times(0)).processMessage(any(PurchaseOrderMsg.class));
        verify(purchaseOrderReconHandler, times(1)).process(outOfSequencePurchaseOrderMsg);
    }

    @Test
    @DisplayName("Test case to verify kafkaMessageHandler.process Ignores Out of Sequence messages based on messageId")
    public void testProcessForOutOfSequenceMsgBasedOnMessageId() throws IOException {
        final PurchaseOrderMsg outOfSequencePurchaseOrderMsg = PurchaseOrderMsgCreator.createBareMinimumPurchaseOrderMsg();
        final PurchaseOrder purchaseOrderFromDB = PurchaseOrderFactory.createPurchaseOrderForIdTimestampAndMessageId(ORDER_NUMBER, TIMESTAMP_NEW, "0000002231217781");
        when(kafkaMessageParser.unmarshal(consumerRecord)).thenReturn(outOfSequencePurchaseOrderMsg);
        when(purchaseOrderRepository.findByOrderNumber(ORDER_NUMBER)).thenReturn(purchaseOrderFromDB);

        kafkaMessageHandler.process(consumerRecord);

        verify(kafkaMessageParser, times(1)).unmarshal(consumerRecord);
        verify(purchaseOrderRepository, times(1)).findByOrderNumber(any(String.class));
        verify(purchaseOrderHandler, times(0)).processMessage(any(PurchaseOrderMsg.class));
    }

    @Test
    @DisplayName("Test case to verify kafkaMessageHandler.process messages based on messageId for same timestamp")
    public void testProcessForOlderTimestampBasedOnIdocNumber() throws IOException, ProcessingException {
        final PurchaseOrderMsg purchaseOrderMsg = PurchaseOrderMsgCreator.createBareMinimumPurchaseOrderMsg();
        final PurchaseOrder purchaseOrderFromDB = PurchaseOrderFactory.createPurchaseOrderForIdTimestampAndMessageId(ORDER_NUMBER, MESSAGE_TIMESTAMP, "0000002231217779");
        when(kafkaMessageParser.unmarshal(consumerRecord)).thenReturn(purchaseOrderMsg);
        when(purchaseOrderRepository.findByOrderNumber(ORDER_NUMBER)).thenReturn(purchaseOrderFromDB);

        kafkaMessageHandler.process(consumerRecord);

        verify(kafkaMessageParser, times(1)).unmarshal(consumerRecord);
        verify(purchaseOrderRepository, times(1)).findByOrderNumber(purchaseOrderMsg.getPayload().getOrderNumber());
        verify(purchaseOrderHandler, times(1)).processMessage(purchaseOrderMsg);

        final ProcessingReport result = validationJsonUtils.getJsonValidationReport(purchaseOrderMsg);

        assertTrue(result.isSuccess(), ReportResponseGenerator.getReportResponse(result));
    }

}
