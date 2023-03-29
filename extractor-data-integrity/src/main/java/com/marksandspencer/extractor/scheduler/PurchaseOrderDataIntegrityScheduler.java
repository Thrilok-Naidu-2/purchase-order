package com.marksandspencer.extractor.scheduler;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

@Component
public class PurchaseOrderDataIntegrityScheduler {

    @Autowired
    DataIntegrityRepository dataIntegrityRepository;

    @Value("${scheduler.timezone}")
    private String timezone;

    @Value("${scheduler.retentionPeriod}")
    private long retentionPeriod;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Scheduled(cron = "00 30 10 * * ?")
    public void removeDataIntegrityDocument() {
        Instant purgeLimit = LocalDateTime.now(ZoneId.of(timezone)).minusDays(retentionPeriod).toInstant(ZoneOffset.UTC);

        List<DataIntegrityResult> dataIntegrityResults = dataIntegrityRepository.findByLastUpdatedSourceLessThan(purgeLimit);
        if (!CollectionUtils.isEmpty(dataIntegrityResults)) {
            dataIntegrityRepository.deleteAll(dataIntegrityResults);
            logger.debug("List of deleted data integrity document by scheduler :" + dataIntegrityResults);
        } else {
            logger.debug("There is no document to delete for scheduler");
        }
    }


}
