package com.marksandspencer.extractor.processor;


import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.PurchaseOrder;
import com.marksandspencer.extractor.repository.PurchaseOrderRepository;
import com.marksandspencer.helper.DataReconciliationHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.Instant;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Comparator;
import java.util.stream.Collectors;
import java.util.LinkedHashMap;

@Component
@Qualifier("PurchaseOrderDataIntegrityProcessor")
public class PurchaseOrderDataIntegrityProcessor implements DataIntegrityProcessor {


    @Autowired
    PurchaseOrderRepository purchaseOrderRepository;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public PurchaseOrderDataIntegrityProcessor(PurchaseOrderRepository purchaseOrderRepository) {
        this.purchaseOrderRepository = purchaseOrderRepository;
    }

    @Override
    public DataIntegrityResult getDataIntegrityResult(I0882Message.MdInterface mdInterface, Instant startTime, Instant endTime) {
        DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
        reconcileIDocDetails(mdInterface, startTime, endTime, dataIntegrityResult);
        return dataIntegrityResult;
    }

    private void reconcileIDocDetails(final I0882Message.MdInterface mdInterface , Instant startTime, Instant endTime, DataIntegrityResult dataIntegrityResult) {
        List<String> idocsPresentInSapNotInMongo = new ArrayList<>();
        List<String> idocsPresentInMongoNotInSap = new ArrayList<>();
        List<String> idocsListFromMongo = new ArrayList<>();
        List<String> orderNumberListFromMongo = new ArrayList<>();
        List<String> orderNumberListFromSap = new ArrayList<>();

        List<String> idocsListFromSap = mdInterface.getMdInterfaceItems().stream().map(item -> item.getiDocNum()).distinct().collect(Collectors.toList());
        mdInterface.getMdInterfaceItems().stream().forEach(item -> getPoNumber(item, orderNumberListFromSap));

        idocsListFromSap.sort(null);
        List<PurchaseOrder> purchaseOrderResultSetList = new ArrayList<>();

        purchaseOrderResultSetList = purchaseOrderRepository.findByMessageIdIn(idocsListFromSap);

        if ( ! purchaseOrderResultSetList.isEmpty()) {
            idocsListFromMongo  = purchaseOrderResultSetList.stream().map(item -> item.getMessageId()).filter(value -> value != null).distinct().collect(Collectors.toList());
            orderNumberListFromMongo = purchaseOrderResultSetList.stream().map(item -> item.getOrderNumber()).distinct().collect(Collectors.toList());
            if ( idocsListFromMongo.size() != 0 ) {
                idocsListFromMongo.sort(null);
            }

        }
        DataReconciliationHelper.compareSortedLists(idocsListFromSap, idocsListFromMongo, idocsPresentInSapNotInMongo, idocsPresentInMongoNotInSap);
        dataIntegrityResult.setiDocCountInMongo(idocsListFromMongo.size());
        dataIntegrityResult.setiDocCountInSap(DataReconciliationHelper.getLongForString(mdInterface.getIdocCount()));
        dataIntegrityResult.setMissingIdocsInEs(idocsPresentInSapNotInMongo);
        dataIntegrityResult.setPurchaseOrderListInSap(orderNumberListFromSap);
        dataIntegrityResult.setPurchaseOrderListInES(orderNumberListFromMongo);

    }

    private void  getPoNumber(I0882Message.MdInterfaceItem item, List<String> orderNumberListFromSap) {
        item.getMdPoStoTyps().stream().forEach(mdPoStoTyp -> orderNumberListFromSap.add(mdPoStoTyp.getPoStoNumber()));
    }



    private Map<String, String> sortByValue(Map<String, String> unSortedMap) {
        Map<String, String> sortedMap = unSortedMap.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.naturalOrder()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (oldValue, newValue) -> oldValue, LinkedHashMap::new));
        return sortedMap;
    }


}
