package com.marksandspencer.webservice.factory;


import com.marksandspencer.utils.datetime.InstantUtils;
import com.marksandspencer.webservice.domain.LineItem;
import com.marksandspencer.webservice.domain.PurchaseOrder;
import com.marksandspencer.webservice.domain.enums.ChangeIndicator;
import com.marksandspencer.webservice.domain.enums.MsgType;
import com.marksandspencer.webservice.domain.enums.OrderType;
import com.marksandspencer.webservice.domain.enums.ReceivingLocationType;
import com.marksandspencer.webservice.domain.enums.Season;
import com.marksandspencer.webservice.domain.enums.SendingLocationType;
import com.marksandspencer.webservice.domain.enums.ShippingMethod;
import com.marksandspencer.webservice.domain.response.PurchaseOrderList;
import com.marksandspencer.webservice.domain.wrappers.response.PurchaseOrderWrapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public class PurchaseOrderFactory {

	public static final String MARBLE_ARCHIE = "MARBLE ARCHIE";

	public static final String DEPARTMENT = "department";

	private static final String timeStamp = "2018-10-05T04:22:56.250Z";

	private static final String LOCAL_DATE1 = "2018-07-08";

	private static final String LOCAL_DATE2 = "2018-09-15";

	private static final String ES = "ES";

	private static final String thirty = "030";

	private static final String OXFORD_STREET = "Oxford Street";

	public static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

	public static PurchaseOrder createPurchaseOrderForIdAndTimestamp(String purchaseOrderId, String timestamp) {
		PurchaseOrder po = new PurchaseOrder();

		po.setOrderNumber(purchaseOrderId);
		po.setMsgType(MsgType.CREATE);
		po.setSendingLocationType(SendingLocationType.NOT_DEFINED);
		po.setSendingLocationId(MARBLE_ARCHIE);
		po.setPurchDept(DEPARTMENT);
		po.setTimestamp(InstantUtils.fromIsoDateTime(timestamp));
		po.setInitialOrderRef(thirty);
		po.setInitialOrderDate(LocalDate.parse(LOCAL_DATE1, formatter));
		po.setReceivingLocationType(ReceivingLocationType.LOCATION);
		po.setReceivingLocationId(OXFORD_STREET);
		po.setRequestedDeliveryDate(LocalDate.parse(LOCAL_DATE2, formatter));
		po.setOrderingPartyId(ES);
		po.setOrderType(OrderType.NOT_DEFINED);
		List<LineItem> lineItems = new ArrayList<>();
		lineItems.add(createLineItem());
		po.setLineItems(lineItems);
		return po;
	}

	public static PurchaseOrderWrapper createPurchaseOrderForId(String purchaseOrderId) {


		PurchaseOrderWrapper po = new PurchaseOrderWrapper();
		LocalDate date1 = LocalDate.parse(LOCAL_DATE1);
		po.setInitialOrderDate(date1);
		po.setInitialOrderRef(thirty);
		List<LineItem> lineItems = new ArrayList<>();
		lineItems.add(createLineItem());
		po.setLineItems(lineItems);
		po.setOrderingPartyId(ES);
		po.setOrderNumber(purchaseOrderId);
		po.setOrderType(OrderType.PURCHASE_ORDER);
		po.setPurchDept(DEPARTMENT);
		po.setReceivingLocationId(OXFORD_STREET);
		po.setReceivingLocationType(ReceivingLocationType.LOCATION);
		LocalDate date2 = LocalDate.parse(LOCAL_DATE2);
		po.setRequestedDeliveryDate(date2);
		po.setSendingLocationId(MARBLE_ARCHIE);
		po.setSendingLocationType(SendingLocationType.NOT_DEFINED);
		po.setTimestamp(Instant.parse(timeStamp));
		po.setShippingMethod(ShippingMethod.SEA);
		po.setSeason(Season.AUTUMN_WINTER);
		po.setYear("2018");
		return po;
	}

	public static LineItem createLineItem() {
		LineItem lineItem = new LineItem();
		lineItem.setLineItemId("7008848455669");
		lineItem.setChangeIndicator(ChangeIndicator.DELETE);
		lineItem.setProductId("000000021200085001");
		lineItem.setLineItemRefNumber("18484");
		lineItem.setOrderUnit("000000021200085001DIS");
		lineItem.setQuantityPerOrderUnit("200");
		lineItem.setUltimateReceivingLocationId("0000000000000");
		lineItem.setTotalQuantity("15");
		lineItem.setSeason(Season.AUTUMN_WINTER);
		return lineItem;
	}


	public static List<LineItem> createLineItemList() {
		List<LineItem> lineItemList = new ArrayList<LineItem>();
		LineItem lineItem = new LineItem();
		lineItem.setLineItemId("7008848455669");
		lineItem.setChangeIndicator(ChangeIndicator.DELETE);
		lineItem.setProductId("000000021200085001");
		lineItem.setLineItemRefNumber("18484");
		lineItem.setOrderUnit("000000021200085001DIS");
		lineItem.setQuantityPerOrderUnit("200");
		lineItem.setUltimateReceivingLocationId("0000000000000");
		lineItem.setTotalQuantity("15");
		lineItemList.add(lineItem);
		return lineItemList;
	}


	public static Page<PurchaseOrder> createPaginatedPurchaseOrderListForInitialOrderRef(String... initialOrderRefs) {
		Page<PurchaseOrder> purchaseOrderPageImpl = new PageImpl<PurchaseOrder>(createPurchaseOrderListForInitialOrderRef(initialOrderRefs));
		return purchaseOrderPageImpl;
	}


	public static List<PurchaseOrder> createPurchaseOrderListForInitialOrderRef(String... initialOrderRefs) {
		List<PurchaseOrder> poList = new ArrayList<PurchaseOrder>(initialOrderRefs.length);
		IntStream.range(0, initialOrderRefs.length).forEach((i) -> poList.add(createPurchaseOrderForInitialOrderRef(initialOrderRefs[i])));
		return poList;
	}

	private static PurchaseOrder createPurchaseOrderForInitialOrderRef(String initialOrderRef) {
		PurchaseOrder po = new PurchaseOrder();
		LocalDate date1 = LocalDate.parse(LOCAL_DATE1);
		po.setInitialOrderDate(date1);
		po.setInitialOrderRef(initialOrderRef);
		List<LineItem> lineItems = new ArrayList<>();
		lineItems.add(createLineItem());
		po.setLineItems(lineItems);
		po.setMsgType(MsgType.CREATE);
		po.setOrderingPartyId(ES);
		po.setOrderNumber("0000000011600593");
		po.setOrderType(OrderType.NOT_DEFINED);
		po.setPurchDept(DEPARTMENT);
		po.setReceivingLocationId(OXFORD_STREET);
		po.setReceivingLocationType(ReceivingLocationType.LOCATION);
		LocalDate date2 = LocalDate.parse(LOCAL_DATE2);
		po.setRequestedDeliveryDate(date2);
		po.setSendingLocationId(MARBLE_ARCHIE);
		po.setSendingLocationType(SendingLocationType.NOT_DEFINED);
		po.setTimestamp(Instant.parse(timeStamp));
		return po;
	}

	public static List<PurchaseOrderList> getPurchaseOrderListing() {

		List<LineItem> lineItemList = createLineItemList();
		PurchaseOrderList purchaseOrderList = new PurchaseOrderList("0000000011600593", OrderType.NOT_DEFINED, MsgType.CREATE, SendingLocationType.NOT_DEFINED, MARBLE_ARCHIE, DEPARTMENT, Instant.parse(timeStamp),
				thirty, LocalDate.parse(LOCAL_DATE1), ReceivingLocationType.LOCATION, OXFORD_STREET, LocalDate.parse(LOCAL_DATE2), ES, lineItemList);
		List<PurchaseOrderList> purchaseOrderLists = new ArrayList(1);
		purchaseOrderLists.add(purchaseOrderList);
		return purchaseOrderLists;
	}

	public static List<PurchaseOrderWrapper> getPurchaseOrderList() {

		List<PurchaseOrderWrapper> polist = new ArrayList<PurchaseOrderWrapper>();
		PurchaseOrderWrapper po = new PurchaseOrderWrapper();
		LocalDate date1 = LocalDate.parse(LOCAL_DATE1);
		po.setInitialOrderDate(date1);
		po.setInitialOrderRef(thirty);
		List<LineItem> lineItems = new ArrayList<>();
		lineItems.add(createLineItem());
		po.setLineItems(lineItems);
		po.setOrderingPartyId(ES);
		po.setOrderNumber("0000000011600593");
		po.setOrderType(OrderType.NOT_DEFINED);
		po.setPurchDept(DEPARTMENT);
		po.setReceivingLocationId(OXFORD_STREET);
		po.setReceivingLocationType(ReceivingLocationType.LOCATION);
		LocalDate date2 = LocalDate.parse(LOCAL_DATE2);
		po.setRequestedDeliveryDate(date2);
		po.setSendingLocationId(MARBLE_ARCHIE);
		po.setSendingLocationType(SendingLocationType.NOT_DEFINED);
		po.setTimestamp(Instant.parse(timeStamp));
		po.setFobDate(date2);
		po.setShippingMethod(ShippingMethod.SEA);
		po.setSeason(Season.AUTUMN_WINTER);
		po.setYear("2019");
		polist.add(po);
		return polist;
	}

	public static List<PurchaseOrder> getPurchaseOrderListOf2(List<String> orderIds) {
		List<PurchaseOrder> polist = new ArrayList<PurchaseOrder>();
		for (String id: orderIds) {
			polist.add(createPurchaseOrderFromId(id));
		}
		return polist;
	}

	private static PurchaseOrder createPurchaseOrderFromId(String orderId) {
		List<PurchaseOrder> polist = new ArrayList<PurchaseOrder>();
		PurchaseOrder po = new PurchaseOrder();
		LocalDate date1 = LocalDate.parse(LOCAL_DATE1);
		po.setInitialOrderDate(date1);
		po.setInitialOrderRef(thirty);
		List<LineItem> lineItems = new ArrayList<>();
		lineItems.add(createLineItem());
		po.setLineItems(lineItems);
		po.setOrderingPartyId(ES);
		po.setOrderNumber("0000000011600593");
		po.setOrderType(OrderType.NOT_DEFINED);
		po.setPurchDept(DEPARTMENT);
		po.setReceivingLocationId(OXFORD_STREET);
		po.setReceivingLocationType(ReceivingLocationType.LOCATION);
		LocalDate date2 = LocalDate.parse(LOCAL_DATE2);
		po.setRequestedDeliveryDate(date2);
		po.setSendingLocationId(MARBLE_ARCHIE);
		po.setSendingLocationType(SendingLocationType.NOT_DEFINED);
		po.setTimestamp(Instant.parse(timeStamp));
		po.setFobDate(date2);
		po.setShippingMethod(ShippingMethod.SEA);
		po.setMsgType(MsgType.CREATE);
		//po.setSeason(Season.AUTUMN_WINTER);
		//po.setYear("2019");
		//polist.add(po);
		return po;
	}
}


