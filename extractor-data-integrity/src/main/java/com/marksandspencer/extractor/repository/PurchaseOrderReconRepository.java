package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.PurchaseOrderRecon;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseOrderReconRepository extends MongoRepository<PurchaseOrderRecon, String> {

    List<PurchaseOrderRecon> findByMessageIdIn(List<String> messsagIds);
}
