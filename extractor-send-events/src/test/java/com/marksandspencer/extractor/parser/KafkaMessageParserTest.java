package com.marksandspencer.extractor.parser;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.kafka.PurchaseOrderMsg;
import com.marksandspencer.extractor.exception.PurchaseOrderEventHandlerException;
import com.marksandspencer.extractor.util.PurchaseOrderMsgCreator;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.MDC;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class KafkaMessageParserTest {

    @Mock
    ObjectMapper objectMapper;

    @InjectMocks
    private KafkaMessageParser kafkaMessageParser;

    @Test
    @DisplayName("Test case to verify kafkaMessageParser is correct and mapping is fine")
    public void testUnmarshallWithValidFields() throws Exception {
        String json = PurchaseOrderMsgCreator.createBareMinimumPurchaseOrderMsgJson();
        PurchaseOrderMsg purchaseOrderMsg = PurchaseOrderMsgCreator.createBareMinimumPurchaseOrderMsg();
        when(objectMapper.readValue(json, PurchaseOrderMsg.class)).thenReturn(purchaseOrderMsg);

        PurchaseOrderMsg expectedPurchaseOrderMsg = kafkaMessageParser.unmarshal(new ConsumerRecord<String, String>("test_topic",
                0, 0L, "mykey", json));

        verify(objectMapper, times(1)).readValue(json, PurchaseOrderMsg.class);

        assertAll("Testing Purchase Order message is same as expected",
                () -> assertTrue(EqualsBuilder.reflectionEquals(purchaseOrderMsg, expectedPurchaseOrderMsg)),
                () -> assertEquals("0", MDC.get("offset")));
    }

    @Test
    @DisplayName("Test case to verify kafkaMessageParser is correct and mapping is fine")
    public void testUnmarshallWithInvalidJson() throws Exception {
        String json = PurchaseOrderMsgCreator.createPurchaseOrderMsgJsonWithInvalidMsgType();
        when(objectMapper.readValue(json, PurchaseOrderMsg.class)).thenThrow(new PurchaseOrderEventHandlerException("Invalid JSON"));

        assertThrows(PurchaseOrderEventHandlerException.class,
                () -> kafkaMessageParser.unmarshal(new ConsumerRecord<String, String>("test_topic",
                        0, 0L, "mykey", json)));
        verify(objectMapper, times(1)).readValue(json, PurchaseOrderMsg.class);
    }


}
