package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.PurchaseOrder;
import com.marksandspencer.extractor.domain.persistence.kafka.PurchaseOrderMsg;
import com.marksandspencer.extractor.repository.PurchaseOrderRepository;
import org.dozer.DozerBeanMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class PurchaseOrderHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	PurchaseOrderRepository purchaseOrderRepository;

	@Autowired
	DozerBeanMapper dozerBeanMapper;

	public void processMessage(final PurchaseOrderMsg purchaseOrderMsg) throws IOException {
		PurchaseOrder purchaseOrder = new PurchaseOrder();
		dozerBeanMapper.map(purchaseOrderMsg, purchaseOrder);
		savePurchaseOrder(purchaseOrder);
	}

	private void savePurchaseOrder(final PurchaseOrder purchaseOrder) {
		try {
			purchaseOrderRepository.save(purchaseOrder);
			logger.info("PurchaseOrder saved successfully");
		} catch (Exception e) {
			logger.error("PurchaseOrder could not be saved", e);
		}
	}

}
