package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.PurchaseOrder;
import com.marksandspencer.extractor.domain.persistence.PurchaseOrderRecon;
import com.marksandspencer.extractor.domain.persistence.kafka.PurchaseOrderMsg;
import com.marksandspencer.extractor.exception.PurchaseOrderHandlerException;
import com.marksandspencer.extractor.repository.PurchaseOrderReconRepository;
import com.marksandspencer.extractor.repository.PurchaseOrderRepository;
import org.dozer.DozerBeanMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PurchaseOrderHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	PurchaseOrderRepository purchaseOrderRepository;

	PurchaseOrderReconRepository purchaseOrderReconRepository;

	DozerBeanMapper dozerBeanMapper;

	@Autowired
	public PurchaseOrderHandler(final PurchaseOrderRepository purchaseOrderRepository, final DozerBeanMapper dozerBeanMapper, final PurchaseOrderReconRepository purchaseOrderReconRepository) {
		this.purchaseOrderRepository = purchaseOrderRepository;
		this.purchaseOrderReconRepository = purchaseOrderReconRepository;
		this.dozerBeanMapper = dozerBeanMapper;
	}

	public void processMessage(final PurchaseOrderMsg purchaseOrderMsg) {
		PurchaseOrder purchaseOrder = new PurchaseOrder();
		PurchaseOrderRecon purchaseOrderRecon = new PurchaseOrderRecon();
		purchaseOrder = generatePurchaseOrder(purchaseOrderMsg , purchaseOrder);
		purchaseOrder.setOffset(MDC.get("offset"));
		purchaseOrderRecon = generatePurchaseOrderRecon(purchaseOrder, purchaseOrderRecon);
		savePurchaseOrder(purchaseOrder);
		savePurchaseOrderRecon(purchaseOrderRecon);
	}



	public PurchaseOrder generatePurchaseOrder(final PurchaseOrderMsg purchaseOrderMsg, final PurchaseOrder purchaseOrder) {
		try {
			logger.info("Dozer: Parsing POJO to Domain Object");
			dozerBeanMapper.map(purchaseOrderMsg, purchaseOrder);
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

	private void savePurchaseOrderRecon(PurchaseOrderRecon purchaseOrderRecon) {
		try {
			purchaseOrderReconRepository.save(purchaseOrderRecon);
			logger.info("PurchaseOrder reconciliation data saved successfully");
		} catch (Exception e) {
			throw new PurchaseOrderHandlerException("Exception while Saving reconciliation data: ", e);
		}

	}

	private PurchaseOrderRecon generatePurchaseOrderRecon(PurchaseOrder purchaseOrder, PurchaseOrderRecon purchaseOrderRecon) {
		purchaseOrderRecon.setMessageId(purchaseOrder.getMessageId());
		purchaseOrderRecon.setCreatedTimestamp(purchaseOrder.getCreatedTimestamp());
		purchaseOrderRecon.setMsgType(purchaseOrder.getMsgType());
		purchaseOrderRecon.setOffset(purchaseOrder.getOffset());
		purchaseOrderRecon.setOrderNumber(purchaseOrder.getOrderNumber());
		purchaseOrderRecon.setPurchDept(purchaseOrder.getPurchDept());
		return purchaseOrderRecon;
	}

}
