package com.marksandspencer.extractor.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.kafka.PurchaseOrderMsg;
import com.marksandspencer.utils.files.FileUtils;

import java.io.IOException;

public class     PurchaseOrderMsgCreator {

    private static final String PO_SAMPLE_JSON = "purchase-order-msg.json";

    private static final String PO_INVALID_ENUM_MSG_TYPE = "purchase-order-msg-invalid-enum.json";

    private static final String PO_INVALID_DATE_FORMAT = "purchase-order-msg-invalid-dateformat.json";

    public static PurchaseOrderMsg createBareMinimumPurchaseOrderMsg() throws IOException {
        String json = FileUtils.readFile(PO_SAMPLE_JSON);
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(json, PurchaseOrderMsg.class);
    }

    public static PurchaseOrderMsg createPurchaseOrderMsgWithInvalidDateFormat() throws IOException {
        String json = FileUtils.readFile(PO_INVALID_DATE_FORMAT);
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(json, PurchaseOrderMsg.class);
    }

    public static String createBareMinimumPurchaseOrderMsgJson() throws IOException {
        return FileUtils.readFile(PO_SAMPLE_JSON);
    }


    public static String createPurchaseOrderMsgJsonWithInvalidMsgType() throws IOException {
        return FileUtils.readFile(PO_INVALID_ENUM_MSG_TYPE);
    }

}
