package com.marksandspencer.webservice.repository;

import com.marksandspencer.webservice.domain.PurchaseOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;



@Repository
public interface PurchaseOrderRepository extends MongoRepository<PurchaseOrder, String> , PurchaseOrderRepositorySearch {

    List<PurchaseOrder> findByInitialOrderRef(final String initialOrderRef);

    @Query(value = "{'lineItems.productId' : {$eq : ?0}}")
    Page<PurchaseOrder> findByProductId(final Pageable pageable, final String productId);

    Page<PurchaseOrder> findByInitialOrderRefIn(final Pageable pageable, final List<String> initialOrderRefs);

    Page<PurchaseOrder> findByOrderNumberIn(final Pageable pageable, final List<String> orderNumbers);


}
