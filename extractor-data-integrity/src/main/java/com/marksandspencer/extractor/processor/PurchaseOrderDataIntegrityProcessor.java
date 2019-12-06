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
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;

@Component
@Qualifier("PurchaseOrderDataIntegrityProcessor")
public class PurchaseOrderDataIntegrityProcessor implements DataIntegrityProcessor {

    private static final String C_AND_H_CATEGORY = "CH";

    private static final String FOODS_CATEGORY = "FOODS";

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
        dataIntegrityResult.setPurchaseOrderListInSap(toList(idocPOMapMeta.values()));

        categorizeMissingPOs(mdInterface, idocPOMissingES, dataIntegrityResult);

        return dataIntegrityResult;
    }

    private void categorizeMissingPOs(final I0882Message.MdInterface mdInterface, Map<String, String> idocPOMissingES, DataIntegrityResult dataIntegrityResult) {

        dataIntegrityResult.setMissingCnHPOsInES(Collections.EMPTY_LIST);
        dataIntegrityResult.setMissingFoodPOsInES(Collections.EMPTY_LIST);
        dataIntegrityResult.setMissingOtherPOsInES(Collections.EMPTY_LIST);

        final Map<String, String> poBusinessUnitMap = createPOBusinessUnitMap(mdInterface);

        Map<String, List<String>> missingCategorizedPOMap = idocPOMissingES.values().stream()
                .collect(Collectors.groupingBy(s -> poBusinessUnitMap.get(s), Collectors.toList()));

        missingCategorizedPOMap.entrySet().forEach(entry -> {
            if (C_AND_H_CATEGORY.equals(entry.getKey())) {
                dataIntegrityResult.setMissingCnHPOsInES(entry.getValue());
            } else if (FOODS_CATEGORY.equals(entry.getKey())) {
                dataIntegrityResult.setMissingFoodPOsInES(entry.getValue());
            } else {
                dataIntegrityResult.setMissingOtherPOsInES(entry.getValue());
            }
        });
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

    private Map<String, String> createPOBusinessUnitMap(I0882Message.MdInterface mdInterface) {
        return mdInterface.getMdInterfaceItems().stream()
                .collect(toMap(o -> o.getMdPoStoTyps().stream().map(I0882Message.MdPoStoTyp::getPoStoNumber).findFirst().get(),
                        o -> o.getMdPoStoTyps().stream().map(I0882Message.MdPoStoTyp::getCategory).findFirst().get(),
                        (o1, o2) -> o1 ));
    }

    private <E> List<E> toList(Collection<? extends E> c) {
        return new ArrayList<>(c);
    }


}