package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.PurchaseOrder;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseOrderRepository extends MongoRepository<PurchaseOrder, String> {

    PurchaseOrder findByOrderNumber(String orderNumber);

    List<PurchaseOrder> findByMessageIdIn(List<String> messsagIds);
}
