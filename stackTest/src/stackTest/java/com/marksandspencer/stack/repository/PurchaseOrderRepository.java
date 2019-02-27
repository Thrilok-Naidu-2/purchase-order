package com.marksandspencer.stack.repository;


import com.marksandspencer.stack.domain.PurchaseOrder;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PurchaseOrderRepository extends MongoRepository<PurchaseOrder, String> {

	PurchaseOrder findByOrderNumber(String orderNumber);
}
