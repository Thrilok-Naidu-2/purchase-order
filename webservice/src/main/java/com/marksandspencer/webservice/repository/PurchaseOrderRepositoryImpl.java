package com.marksandspencer.webservice.repository;


import com.marksandspencer.webservice.domain.PurchaseOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.time.LocalDate;
import java.util.List;


public class PurchaseOrderRepositoryImpl implements PurchaseOrderRepositorySearch {


    private static final String PURCHASE_ORDER_FIELD_DELIVERY_DATE = "requestedDeliveryDate";

    private static final String LINEITEMS = "lineItems";


    private final MongoTemplate mongoTemplate;

    @Autowired
    public PurchaseOrderRepositoryImpl(final MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Page<PurchaseOrder> listPurchaseOrdersByProductIdAndDates(String productId, LocalDate deliveryDateFrom, LocalDate deliveryDateTo, final Pageable pageable) {
        Criteria criteria = new Criteria();
        if (productId != null) {
            criteria = criteria.where("lineItems.productId").regex(productId);
        }
        if (deliveryDateFrom != null && deliveryDateTo != null) {
            criteria = criteria.and(PURCHASE_ORDER_FIELD_DELIVERY_DATE).gte(deliveryDateFrom).lte(deliveryDateTo);
        } else if (deliveryDateFrom != null) {
            criteria = criteria.and(PURCHASE_ORDER_FIELD_DELIVERY_DATE).gte(deliveryDateFrom);
        } else if (deliveryDateTo != null) {
            criteria = criteria.and(PURCHASE_ORDER_FIELD_DELIVERY_DATE).lte(deliveryDateTo);
        }

        Query query = new Query().addCriteria(criteria).with(pageable);

        long total = mongoTemplate.count(query, PurchaseOrder.class);
        List<PurchaseOrder> purchaseOrders = mongoTemplate.find(query, PurchaseOrder.class);
        return new PageImpl<PurchaseOrder>(purchaseOrders, pageable, total);

    }

}
