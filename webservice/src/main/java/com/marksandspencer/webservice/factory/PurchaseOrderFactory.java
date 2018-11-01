package com.marksandspencer.webservice.factory;


import com.marksandspencer.utils.datetime.InstantUtils;
import com.marksandspencer.webservice.domain.LineItem;
import com.marksandspencer.webservice.domain.PurchaseOrder;
import com.marksandspencer.webservice.domain.enums.ChangeIndicator;
import com.marksandspencer.webservice.domain.enums.MsgType;
import com.marksandspencer.webservice.domain.enums.OrderType;
import com.marksandspencer.webservice.domain.enums.ReceivingSiteId;
import com.marksandspencer.webservice.domain.enums.SendingLocationType;
import com.marksandspencer.webservice.domain.response.PurchaseOrderList;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PurchaseOrderFactory {

	private static final String timeStamp = "2018-10-05T04:22:56Z";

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

	public static PurchaseOrder createPurchaseOrderForId(String purchaseOrderId) {


		PurchaseOrder po = new PurchaseOrder();
		po.setCorrelationId("0000000011600593");
		po.setCreatedTimestamp(Instant.parse(timeStamp));
		LocalDate date1 = LocalDate.parse("2018-07-08");
		po.setInitialOrderDate(date1);
		po.setInitialOrderRef("030");
		List<LineItem> lineItems = new ArrayList<>();
		lineItems.add(createLineItem());
		po.setLineItems(lineItems);
		po.setMessageId("58C5FE66B1B62510E10080000A9020E8");
		po.setMsgType(MsgType.CREATE);
		po.setOrderingPartyId("ES");
		po.setOrderNumber(purchaseOrderId);
		po.setOrderType(OrderType.NOT_DEFINED);
		po.setPurchDept("department");
		po.setReceivingSite("Oxford Street");
		po.setReceivingSiteId(ReceivingSiteId.LOCATION);
		LocalDate date2 = LocalDate.parse("2018-09-15");
		po.setRequestedDeliveryDate(date2);
		po.setSendingLocation("MARBLE ARCHIE");
		po.setSendingLocationType(SendingLocationType.NOT_DEFINED);
		po.setTimestamp(Instant.parse(timeStamp));
		return po;
	}

	public static LineItem createLineItem() {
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


	public static List<LineItem> createLineItemList() {
		List<LineItem> lineItemList = new ArrayList<LineItem>();
		LineItem lineItem = new LineItem();
		lineItem.setLineItemId("7008848455669");
		lineItem.setChangeIndicator(ChangeIndicator.DELETE);
		lineItem.setProductId("000000021200085001");
		lineItem.setLineItemRefNumber("18484");
		lineItem.setCmQuantity("08");
		lineItem.setOrderUnit("000000021200085001DIS");
		lineItem.setQuantityPerOrderUnit("200");
		lineItem.setTotalQuantity("15");
		lineItemList.add(lineItem);
		return lineItemList;
	}


	public static List<PurchaseOrder> createPurchaseOrderListForInitialOrderRef(String initialOrderRef) {

		List<PurchaseOrder> polist = new ArrayList<PurchaseOrder>();
		PurchaseOrder po = new PurchaseOrder();
		po.setCorrelationId("0000000011600593");
		po.setCreatedTimestamp(Instant.parse(timeStamp));
		LocalDate date1 = LocalDate.parse("2018-07-08");
		po.setInitialOrderDate(date1);
		po.setInitialOrderRef(initialOrderRef);
		List<LineItem> lineItems = new ArrayList<>();
		lineItems.add(createLineItem());
		po.setLineItems(lineItems);
		po.setMessageId("58C5FE66B1B62510E10080000A9020E8");
		po.setMsgType(MsgType.CREATE);
		po.setOrderingPartyId("ES");
		po.setOrderNumber("48484848");
		po.setOrderType(OrderType.NOT_DEFINED);
		po.setPurchDept("department");
		po.setReceivingSite("Oxford Street");
		po.setReceivingSiteId(ReceivingSiteId.LOCATION);
		LocalDate date2 = LocalDate.parse("2018-09-15");
		po.setRequestedDeliveryDate(date2);
		po.setSendingLocation("MARBLE ARCHIE");
		po.setSendingLocationType(SendingLocationType.NOT_DEFINED);
		po.setTimestamp(Instant.parse(timeStamp));

		polist.add(po);
		return polist;

	}

	public static List<PurchaseOrderList> getPurchaseOrderListing() {

		List<LineItem> lineItemList = createLineItemList();
		PurchaseOrderList purchaseOrderList = new PurchaseOrderList("0000000011600593", OrderType.NOT_DEFINED, MsgType.CREATE, SendingLocationType.NOT_DEFINED, "MARBLE ARCHIE", "department", Instant.parse(timeStamp),
				"030", LocalDate.parse("2018-07-08"), ReceivingSiteId.LOCATION, "Oxford Street", LocalDate.parse("2018-09-15"), "ES", lineItemList);
		List<PurchaseOrderList> purchaseOrderLists = new ArrayList(1);
		purchaseOrderLists.add(purchaseOrderList);
		return purchaseOrderLists;
	}



}


