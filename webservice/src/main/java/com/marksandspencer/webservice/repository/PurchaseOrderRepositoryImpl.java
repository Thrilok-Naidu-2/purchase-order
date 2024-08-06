package com.marksandspencer.webservice.repository;


import com.marksandspencer.webservice.domain.PurchaseOrder;
import com.marksandspencer.webservice.domain.enums.PurchaseOrderType;
import com.marksandspencer.webservice.domain.request.enums.OrderType;
import com.marksandspencer.webservice.domain.wrappers.response.PurchaseOrderWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class PurchaseOrderRepositoryImpl implements PurchaseOrderRepositorySearch {

    private static final String PURCHASE_ORDER_FIELD_DELIVERY_DATE = "requestedDeliveryDate";

    private final MongoTemplate mongoTemplate;

    @Autowired
    public PurchaseOrderRepositoryImpl(final MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public Page<PurchaseOrderWrapper> listPurchaseOrdersByProductIdOrderTypeAndDates(String productId, LocalDate deliveryDateFrom, LocalDate deliveryDateTo, OrderType orderType, Optional<PurchaseOrderType> purchaseOrderType, final Pageable pageable) {
        Criteria criteria = new Criteria();
        if (productId != null) {
            criteria = Criteria.where("lineItems.productId").is(productId);
        }
        if (deliveryDateFrom != null && deliveryDateTo != null) {
            criteria = criteria.and(PURCHASE_ORDER_FIELD_DELIVERY_DATE).gte(deliveryDateFrom).lte(deliveryDateTo);
        } else if (deliveryDateFrom != null) {
            criteria = criteria.and(PURCHASE_ORDER_FIELD_DELIVERY_DATE).gte(deliveryDateFrom);
        } else if (deliveryDateTo != null) {
            criteria = criteria.and(PURCHASE_ORDER_FIELD_DELIVERY_DATE).lte(deliveryDateTo);
        }

        if (null != orderType) {
            criteria = criteria.and("orderType").is(orderType.getOrderType());
        }

        if (purchaseOrderType.isPresent()) {
            criteria = criteria.and("purchaseOrderType").is(purchaseOrderType.get().name());
        }

        Query query = new Query().addCriteria(criteria)
                .with(pageable);

        long total = mongoTemplate.count(query, PurchaseOrder.class);

        List<PurchaseOrderWrapper> purchaseOrders = mongoTemplate.find(query, PurchaseOrderWrapper.class);

        return new PageImpl<>(purchaseOrders, pageable, total);

    }

}
