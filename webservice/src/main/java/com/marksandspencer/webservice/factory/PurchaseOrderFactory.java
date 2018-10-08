package com.marksandspencer.webservice.factory;


import com.marksandspencer.webservice.domain.Header;
import com.marksandspencer.webservice.domain.LineItem;
import com.marksandspencer.webservice.domain.Payload;
import com.marksandspencer.webservice.domain.PurchaseOrder;
import com.marksandspencer.webservice.domain.enums.ChangeIndicator;
import com.marksandspencer.webservice.domain.enums.MsgType;
import com.marksandspencer.webservice.domain.enums.OrderType;
import com.marksandspencer.webservice.domain.enums.ReceivingSiteId;
import com.marksandspencer.webservice.domain.enums.SendingLocationType;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class PurchaseOrderFactory {

	public static PurchaseOrder createPurchaseOrderForId(String purchaseOrderId) {
		PurchaseOrder po = new PurchaseOrder();
		po.setHeader(createHeader());
		po.setPayload(createPayload(purchaseOrderId));
		return po;
	}

	private static Payload createPayload(final String purchaseOrderId) {
		Payload payload = new Payload();
		payload.setOrderNumber(purchaseOrderId);
		payload.setMsgType(MsgType.CREATE);
		payload.setSendingLocationType(SendingLocationType.NOT_DEFINED);
		payload.setSendingLocation("MARBLE ARCHIE");
		payload.setPurchDept("department");
		payload.setTimestamp(Instant.parse("2018-10-05T04:22:56Z"));
		payload.setInitialOrderRef("030");
		payload.setInitialOrderDate("2018-07-08");
		payload.setReceivingSiteId(ReceivingSiteId.LOCATION);
		payload.setReceivingSite("Oxford Street");
		payload.setRequestedDeliveryDate("2018-09-15");
		payload.setOrderingPartyId("ES");
		payload.setOrderType(OrderType.NOT_DEFINED);
		List<LineItem> lineItems = new ArrayList<>();
		lineItems.add(createLineItem());
		payload.setLineItems(lineItems);
		return payload;
	}

	private static LineItem createLineItem() {
		LineItem lineItem = new LineItem();
		lineItem.setLineItemId("7008848455669");
		lineItem.setChangeIndicator(ChangeIndicator.DELETE);
		lineItem.setProductId("000000021200085001");
		lineItem.setLineItemRefNumber("18484");
		lineItem.setCmQuantity("08");
		lineItem.setOrderUnit("000000021200085001DIS");
		lineItem.setQuantityPerOrderUnit("200");
		lineItem.setTotalQuantity("15");
		return lineItem;
	}

	private static Header createHeader() {
		Header header = new Header();
		header.setEnvelopeVersion(2.0);
		header.setMessageId("58C5FE66B1B62510E10080000A9020E8");
		header.setCorrelationId("0000000011600593");
		header.setCreatedTimestamp(Instant.parse("2018-10-05T04:22:56Z"));
		header.setBatchMessageCount(25.00);
		header.setPayloadVersion("1.0");
		header.setSequenceId("1");
		header.setSourceApplicationName("SAP");
		header.setInterfaceId("I0180");
		header.setInterfaceName("Purchase Order Distribution ");
		header.setSecurityClassification("Classified");
		header.setPayloadName("Purchase Order Save");
		header.setPayloadKey("productId");
		return header;
	}
}


