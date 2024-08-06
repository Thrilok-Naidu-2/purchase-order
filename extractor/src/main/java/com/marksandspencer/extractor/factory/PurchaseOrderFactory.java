package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.domain.persistence.PurchaseOrder;
import com.marksandspencer.extractor.domain.persistence.PurchaseOrderRecon;
import com.marksandspencer.extractor.domain.persistence.enums.BusinessUnit;
import com.marksandspencer.extractor.domain.persistence.enums.ChangeIndicator;
import com.marksandspencer.extractor.domain.persistence.enums.MsgType;
import com.marksandspencer.extractor.domain.persistence.enums.OrderType;
import com.marksandspencer.extractor.domain.persistence.enums.ReceivingLocationType;
import com.marksandspencer.extractor.domain.persistence.enums.SendingLocationType;
import com.marksandspencer.extractor.domain.persistence.kafka.LineItem;
import com.marksandspencer.utils.datetime.InstantUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PurchaseOrderFactory {

    public static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private PurchaseOrderFactory() {
    }

    public static PurchaseOrder createPurchaseOrderForIdTimestampAndMessageId(String purchaseOrderId, String timestamp, String messageId) {
        PurchaseOrder po = createPurchaseOrderForIdAndTimestamp(purchaseOrderId, timestamp);
        po.setMessageId(messageId);
        return po;
    }

    public static PurchaseOrder createPurchaseOrderForIdAndTimestamp(String purchaseOrderId, String timestamp) {
        PurchaseOrder po = new PurchaseOrder();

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
        po.setReceivingLocationId("5012068059536");
        po.setRequestedDeliveryDate(LocalDate.parse("2018-09-15", formatter));
        po.setOrderingPartyId("ES");
        po.setOrderType(OrderType.NOT_DEFINED);
        List<LineItem> lineItems = new ArrayList<>();
        lineItems.add(createLineItem());
        po.setLineItems(lineItems);
        po.setMessageId("0000002231217780");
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
        lineItem.setOrderUnit("000000021200085001DIS");
        lineItem.setUltimateReceivingLocationId("0000000000000");
        lineItem.setQuantityPerOrderUnit("200");
        lineItem.setTotalQuantity("15");
        return lineItem;
    }

    public static PurchaseOrderRecon createPurchaseOrderRecon(String poMessageId, String timestamp) {
        PurchaseOrderRecon recon = new PurchaseOrderRecon();
        recon.setMessageId(poMessageId);
        recon.setCreatedTimestamp(timestampConverter(timestamp));
        recon.setMsgType(MsgType.CREATE);
        recon.setOrderNumber("4033565746");
        recon.setPurchDept("ZGM");
        return recon;
    }

    private static Instant timestampConverter(String timestamp) {
        return DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
                .parse(timestamp, LocalDateTime::from).toInstant(ZoneOffset.UTC);
    }
}


