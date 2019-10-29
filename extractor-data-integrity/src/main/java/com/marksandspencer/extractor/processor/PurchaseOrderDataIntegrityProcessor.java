package com.marksandspencer.extractor.processor;


import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.PurchaseOrderRecon;
import com.marksandspencer.extractor.repository.PurchaseOrderReconRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;

@Component
@Qualifier("PurchaseOrderDataIntegrityProcessor")
public class PurchaseOrderDataIntegrityProcessor implements DataIntegrityProcessor {


    @Autowired
    PurchaseOrderReconRepository purchaseOrderReconRepository;

    public PurchaseOrderDataIntegrityProcessor(PurchaseOrderReconRepository purchaseOrderReconRepository) {
        this.purchaseOrderReconRepository = purchaseOrderReconRepository;
    }

    @Override
    public DataIntegrityResult getDataIntegrityResult(final I0882Message.MdInterface mdInterface) {

        final Map<String, String> idocPOMapMeta = createIdocPOMap(mdInterface);

        final List<String> idocsInES = getReconciliationPOs(toList(idocPOMapMeta.keySet()));

        final Map<String, String> idocPOMissingES = getMissingIdocs(idocPOMapMeta, idocsInES);

        final DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
        dataIntegrityResult.setiDocCountInMongo(idocsInES.size());
        dataIntegrityResult.setiDocCountInSap(idocPOMapMeta.size());
        dataIntegrityResult.setMissingIdocsInES(toList(idocPOMissingES.keySet()));
        dataIntegrityResult.setMissingPOsInES(toList(idocPOMissingES.values()));
        dataIntegrityResult.setPurchaseOrderListInSap(toList(idocPOMapMeta.values()));

        return dataIntegrityResult;
    }

    private Map<String, String> getMissingIdocs(final Map<String, String> idocPOMapMeta, final List<String> idocsInES) {
        return idocPOMapMeta.entrySet().stream()
                .filter(entry -> !idocsInES.contains(entry.getKey()))
                .collect(toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    private List<String> getReconciliationPOs(List<String> idocs) {
        return purchaseOrderReconRepository.findByMessageIdIn(idocs)
                .stream().map(PurchaseOrderRecon::getMessageId).collect(Collectors.toList());
    }

    private Map<String, String> createIdocPOMap(I0882Message.MdInterface mdInterface) {
        return mdInterface.getMdInterfaceItems().stream()
                .collect(toMap(I0882Message.MdInterfaceItem::getiDocNum,
                        o -> o.getMdPoStoTyps().stream().map(I0882Message.MdPoStoTyp::getPoStoNumber).findFirst().get()));
    }

    private <E> List<E> toList(Collection<? extends E> c) {
        return new ArrayList<>(c);
    }


}
