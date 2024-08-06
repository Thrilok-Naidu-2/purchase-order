package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.domain.enums.BusinessUnit;
import com.marksandspencer.extractor.domain.enums.ChangeIndicator;
import com.marksandspencer.extractor.domain.enums.MsgType;
import com.marksandspencer.extractor.domain.enums.OrderType;
import com.marksandspencer.extractor.domain.enums.ReceivingLocationType;
import com.marksandspencer.extractor.domain.enums.SendingLocationType;
import com.marksandspencer.extractor.domain.event.LineItemEventData;
import com.marksandspencer.extractor.domain.event.PurchaseOrderEventData;
import com.marksandspencer.utils.datetime.InstantUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PurchaseOrderEventDataFactory {

    public static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private PurchaseOrderEventDataFactory() {
    }

    public static PurchaseOrderEventData createPurchaseOrderEventForIdTimestampAndMessageId(String purchaseOrderId, String timestamp, String messageId) {
        PurchaseOrderEventData po = createPurchaseOrderForIdAndTimestamp(purchaseOrderId, timestamp);
        po.setMessageId(messageId);
        return po;
    }

    public static PurchaseOrderEventData createPurchaseOrderForIdAndTimestamp(String purchaseOrderId, String timestamp) {
        PurchaseOrderEventData po = new PurchaseOrderEventData();

        po.setOrderNumber(purchaseOrderId);
        po.setBusinessUnit(BusinessUnit.C_AND_H);
        po.setMsgType(MsgType.CREATE);
        po.setSendingLocationType(SendingLocationType.NOT_DEFINED);
        po.setSendingLocationId("0000000000000");
        po.setPurchDept("department");
        po.setTimestamp(InstantUtils.fromIsoDateTime(timestamp));
        po.setInitialOrderRef("030");
        po.setInitialOrderDate(LocalDate.parse("2018-07-08", formatter));
        po.setReceivingLocationType(ReceivingLocationType.LOCATION);
        po.setRequestedDeliveryDate(LocalDate.parse("2018-09-15", formatter));
        po.setOrderType(OrderType.NOT_DEFINED);
        List<LineItemEventData> lineItems = new ArrayList<>();
        lineItems.add(createLineItem());
        po.setLineItems(lineItems);
        po.setMessageId("0000002231217780");
        po.setCreatedTimestamp(InstantUtils.fromIsoDateTime(timestamp));
        return po;
    }

    private static LineItemEventData createLineItem() {
        LineItemEventData lineItem = new LineItemEventData();
        lineItem.setChangeIndicator(ChangeIndicator.DELETE);
        lineItem.setProductId("000000021200085001");
        lineItem.setOrderUnit("000000021200085001DIS");
        lineItem.setQuantityPerOrderUnit("200");
        lineItem.setTotalQuantity("15");
        return lineItem;
    }

}


