package com.marksandspencer.extractor.domain.event;

public enum PurchaseOrderCloudEventType {

    PURCHASE_ORDER_EVENT("purchaseorder", "es.purchaseorder");

    private final String eventName;

    private final String type;

    PurchaseOrderCloudEventType(String eventName, String type) {
        this.eventName = eventName;
        this.type = type;
    }

    public String getEventName() {
        return eventName;
    }

    public String getType() {
        return type;
    }

    public static PurchaseOrderCloudEventType getEventForEventName(String eventName) {
        for (PurchaseOrderCloudEventType enumConstant : PurchaseOrderCloudEventType.values()) {
            if (enumConstant.getEventName().equals(eventName)) {
                return enumConstant;
            }
        }
        throw new IllegalArgumentException("No PurchaseOrderCloudEventType defined for event name " + eventName);
    }
}
