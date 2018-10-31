package com.marksandspencer.webservice.repository;

import com.marksandspencer.webservice.domain.PurchaseOrder;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseOrderRepository extends MongoRepository<PurchaseOrder, String> {

    List<PurchaseOrder> findByInitialOrderRef(final String initialOrderRef);
}
