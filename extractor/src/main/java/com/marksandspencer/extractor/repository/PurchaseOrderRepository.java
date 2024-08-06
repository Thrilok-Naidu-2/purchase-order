package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.PurchaseOrder;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PurchaseOrderRepository extends MongoRepository<PurchaseOrder, String> {

    PurchaseOrder findByOrderNumber(String orderNumber);
}
