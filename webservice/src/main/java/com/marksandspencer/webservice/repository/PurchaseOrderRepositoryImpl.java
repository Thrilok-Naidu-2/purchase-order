package com.marksandspencer.webservice.repository;


import com.marksandspencer.webservice.domain.LineItem;
import com.marksandspencer.webservice.domain.PurchaseOrder;
import com.marksandspencer.webservice.domain.wrappers.response.PurchaseOrderWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final MongoTemplate mongoTemplate;

	@Autowired
	public PurchaseOrderRepositoryImpl(final MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}

	@Override
	public Page<PurchaseOrderWrapper> listPurchaseOrdersByProductIdAndDates(String productId, LocalDate deliveryDateFrom, LocalDate deliveryDateTo, final Pageable pageable) {
		Criteria criteria = new Criteria();
		if (productId != null) {
			criteria = criteria.where("lineItems.productId").is(productId);
		}
		if (deliveryDateFrom != null && deliveryDateTo != null) {
			criteria = criteria.and(PURCHASE_ORDER_FIELD_DELIVERY_DATE).gte(deliveryDateFrom).lte(deliveryDateTo);
		} else if (deliveryDateFrom != null) {
			criteria = criteria.and(PURCHASE_ORDER_FIELD_DELIVERY_DATE).gte(deliveryDateFrom);
		} else if (deliveryDateTo != null) {
			criteria = criteria.and(PURCHASE_ORDER_FIELD_DELIVERY_DATE).lte(deliveryDateTo);
		}


		Query query = new Query().addCriteria(criteria)
				.with(pageable);
//		query.fields()
//				.include("orderNumber")
//				.include("orderType")
//				.include("sendingLocationType")
//				.include("sendingLocationId")
//				.include("purchDept")
//				.include("timestamp")
//				.include("initialOrderRef")
//				.include("initialOrderDate")
//				.include("receivingLocationType")
//				.include("receivingLocationId")
//				.include("supplierFactoryId")
//				.include("fobDate")
//				.include("requestedDeliveryDate")
//				.include("orderingPartyId")
//				.include("lineItems");
		long total = mongoTemplate.count(query, PurchaseOrder.class);

	//	List<LineItem> lineItem = mongoTemplate.find(query, LineItem.class);
		List<PurchaseOrderWrapper> purchaseOrders = mongoTemplate.find(query, PurchaseOrderWrapper.class);
		for (PurchaseOrderWrapper purchaseOrderWrapper : purchaseOrders) {

		}
		return new PageImpl<>(purchaseOrders, pageable, total);

	}

}
