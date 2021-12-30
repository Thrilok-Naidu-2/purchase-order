package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.PurchaseOrderRecon;
import com.marksandspencer.extractor.domain.persistence.kafka.PurchaseOrderMsg;
import com.marksandspencer.extractor.exception.PurchaseOrderReconHandlerException;
import com.marksandspencer.extractor.repository.PurchaseOrderReconRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;


@Component
public class PurchaseOrderReconHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final PurchaseOrderReconRepository purchaseOrderReconRepository;


    @Autowired
    public PurchaseOrderReconHandler(final PurchaseOrderReconRepository purchaseOrderReconRepository) {
        this.purchaseOrderReconRepository = purchaseOrderReconRepository;
    }

    public void process(final PurchaseOrderMsg purchaseOrderMsg) {
        try {
            PurchaseOrderRecon purchaseOrderRecon = createPurchaseOrderRecon(purchaseOrderMsg);
            savePurchaseOrderRecon(purchaseOrderRecon);
            logger.info("Reconciliation data with messageId: {} and correlationId: {} saved successfully", purchaseOrderMsg.getHeader().getMessageId(), purchaseOrderMsg.getHeader().getCorrelationId());
        } catch (Exception e) {
            logger.warn("Saving reconciliation data failed, messageId: {}" , purchaseOrderMsg.getHeader().getMessageId(), e);
        }
    }

    private PurchaseOrderRecon createPurchaseOrderRecon(PurchaseOrderMsg purchaseOrderMsg) {
        PurchaseOrderRecon recon = new PurchaseOrderRecon();
        try {
            recon.setMessageId(purchaseOrderMsg.getHeader().getMessageId());
            recon.setCreatedTimestamp(timestampConverter(purchaseOrderMsg.getHeader().getCreatedTimestamp()));
            recon.setMsgType(purchaseOrderMsg.getPayload().getMsgType());
            recon.setOrderNumber(purchaseOrderMsg.getPayload().getOrderNumber());
            recon.setPurchDept(purchaseOrderMsg.getPayload().getPurchDept());
            recon.setOffset(MDC.get("offset"));
        } catch (Exception e) {
            throw new PurchaseOrderReconHandlerException("Failed to create reconciliation data: ", e);
        }
        return recon;
    }

    private void savePurchaseOrderRecon(PurchaseOrderRecon purchaseOrderRecon) {
        try {
            if (! purchaseOrderReconRepository.existsById(purchaseOrderRecon.getMessageId())) {
                purchaseOrderReconRepository.save(purchaseOrderRecon);
            } else {
                logger.warn(" messageId: {} already exists in PurchaseOrder_Reconciliation ", purchaseOrderRecon.getMessageId());
            }
        } catch (Exception e) {
            throw new PurchaseOrderReconHandlerException("Failed to save reconciliation data: ", e);
        }

    }

    private Instant timestampConverter(String timestamp) {
        return DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
                .parse(timestamp, LocalDateTime::from).toInstant(ZoneOffset.UTC);
    }

}
