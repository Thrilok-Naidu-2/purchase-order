package com.marksandspencer.extractor.repository;


import com.marksandspencer.extractor.domain.persistence.PurchaseOrderRecon;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PurchaseOrderReconRepository extends MongoRepository<PurchaseOrderRecon, String> {
}
