package com.marksandspencer.webservice.factory;


import com.marksandspencer.utils.datetime.InstantUtils;
import com.marksandspencer.webservice.domain.LineItem;
import com.marksandspencer.webservice.domain.PurchaseOrder;
import com.marksandspencer.webservice.domain.enums.ChangeIndicator;
import com.marksandspencer.webservice.domain.enums.MsgType;
import com.marksandspencer.webservice.domain.enums.OrderType;
import com.marksandspencer.webservice.domain.enums.ReceivingSiteId;
import com.marksandspencer.webservice.domain.enums.SendingLocationType;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PurchaseOrderFactory {

	public static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

	public static PurchaseOrder createPurchaseOrderForIdAndTimestamp(String purchaseOrderId, String timestamp) {
		PurchaseOrder po = new PurchaseOrder();

		po.setOrderNumber(purchaseOrderId);
		po.setMsgType(MsgType.CREATE);
		po.setSendingLocationType(SendingLocationType.NOT_DEFINED);
		po.setSendingLocation("MARBLE ARCHIE");
		po.setPurchDept("department");
		po.setTimestamp(InstantUtils.fromIsoDateTime(timestamp));
		po.setInitialOrderRef("030");
		po.setInitialOrderDate(LocalDate.parse("2018-07-08", formatter));
		po.setReceivingSiteId(ReceivingSiteId.LOCATION);
		po.setReceivingSite("Oxford Street");
		po.setRequestedDeliveryDate(LocalDate.parse("2018-09-15", formatter));
		po.setOrderingPartyId("ES");
		po.setOrderType(OrderType.NOT_DEFINED);
		List<LineItem> lineItems = new ArrayList<>();
		lineItems.add(createLineItem());
		po.setLineItems(lineItems);
		po.setMessageId("58C5FE66B1B62510E10080000A9020E8");
		po.setCorrelationId("0000000011600593");
		po.setCreatedTimestamp(InstantUtils.fromIsoDateTime(timestamp));
		return po;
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
}


