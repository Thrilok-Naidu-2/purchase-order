package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.PurchaseOrder;
import com.marksandspencer.extractor.domain.persistence.kafka.PurchaseOrderMsg;
import com.marksandspencer.extractor.exception.PurchaseOrderHandlerException;
import com.marksandspencer.extractor.repository.PurchaseOrderRepository;
import com.marksandspencer.utils.datetime.InstantUtils;
import org.dozer.DozerBeanMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PurchaseOrderHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	PurchaseOrderRepository purchaseOrderRepository;

	DozerBeanMapper dozerBeanMapper;

	@Autowired
	public PurchaseOrderHandler(final PurchaseOrderRepository purchaseOrderRepository, final DozerBeanMapper dozerBeanMapper) {
		this.purchaseOrderRepository = purchaseOrderRepository;
		this.dozerBeanMapper = dozerBeanMapper;
	}

	public void processMessage(final PurchaseOrderMsg purchaseOrderMsg) {
		PurchaseOrder purchaseOrder = new PurchaseOrder();
		purchaseOrder = generatePurchaseOrder(purchaseOrderMsg , purchaseOrder);
		savePurchaseOrder(purchaseOrder);
	}

	public PurchaseOrder generatePurchaseOrder(final PurchaseOrderMsg purchaseOrderMsg, final PurchaseOrder purchaseOrder) {
		try {
			logger.info("Dozer: Parsing POJO to Domain Object");
			dozerBeanMapper.map(purchaseOrderMsg.getPayload(), purchaseOrder);
			purchaseOrder.setCorrelationId(purchaseOrderMsg.getHeader().getCorrelationId());
			purchaseOrder.setMessageId(purchaseOrderMsg.getHeader().getMessageId());
			purchaseOrder.setCreatedTimestamp(InstantUtils.fromIsoDateTime(purchaseOrderMsg.getHeader().getCreatedTimestamp()));
			logger.info("Dozer: Parsing Successful");
			return purchaseOrder;
		} catch (Exception ex) {
			throw new PurchaseOrderHandlerException("Exception while Dozer Parsing POJO to Domain Object : ", ex);
		}
	}

	private void savePurchaseOrder(final PurchaseOrder purchaseOrder) {
		try {
			purchaseOrderRepository.save(purchaseOrder);
			logger.info("PurchaseOrder saved successfully");
		} catch (Exception e) {
			throw new PurchaseOrderHandlerException("Exception while Saving : ", e);
		}
	}

}
