package com.marksandspencer.extractor.util;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.PurchaseOrderRecon;

import java.util.List;
import java.util.stream.Collectors;

public class POReconFactory {

    public static List<PurchaseOrderRecon> getReconList(I0882Message.MdInterface mdInterface) {
        return mdInterface.getMdInterfaceItems().stream().map(item -> {
            PurchaseOrderRecon recon = new PurchaseOrderRecon();
            recon.setMessageId(item.getiDocNum());
            recon.setOrderNumber(item.getMdPoStoTyps().stream().findFirst().get().getPoStoNumber());
            return recon;
        }).collect(Collectors.toList());
    }
}
