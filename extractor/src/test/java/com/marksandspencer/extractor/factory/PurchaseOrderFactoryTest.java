package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.PurchaseOrder;
import org.json.JSONObject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.text.ParseException;

@ExtendWith(MockitoExtension.class)
@DisplayName("Test class for KafkaEventProcessor")
public class PurchaseOrderFactoryTest {

	@Test
	@DisplayName("Test case to verify kafka event processMessage for event message")
	public void generateJson() throws ParseException {
		PurchaseOrder po = PurchaseOrderFactory.createPurchaseOrderForId("48484848");
		JSONObject jsonObject = new JSONObject(po);
		System.out.print(jsonObject.toString());
	}
}
