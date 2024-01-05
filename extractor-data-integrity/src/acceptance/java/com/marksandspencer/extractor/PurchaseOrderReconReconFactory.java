package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.PurchaseOrderRecon;

import java.util.ArrayList;
import java.util.List;

public class PurchaseOrderReconReconFactory {

    private PurchaseOrderReconReconFactory() {
        throw new IllegalStateException("PurchaseOrderReconReconFactory class");
    }

    public static List<PurchaseOrderRecon> getReconList() {
        List<PurchaseOrderRecon> reconList = new ArrayList<>(3);
        reconList.add(createPurchaseOrderRecon("0000001971898249", "4700544891"));
        reconList.add(createPurchaseOrderRecon("0000001971988850", "2011351633"));
        reconList.add(createPurchaseOrderRecon("0000001972004033", "4031707074"));
        return reconList;
    }

    public static PurchaseOrderRecon createPurchaseOrderRecon(String iDoc, String po) {
        PurchaseOrderRecon purchaseOrderRecon = new PurchaseOrderRecon();
        purchaseOrderRecon.setMessageId(iDoc);
        purchaseOrderRecon.setOrderNumber(po);
        return purchaseOrderRecon;
    }
}
