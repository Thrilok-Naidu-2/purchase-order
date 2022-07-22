package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.exception.IDocsMissingException;
import com.marksandspencer.extractor.parser.I0882Parser;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Component
public class DataIntegrityHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    private DataIntegrityRepository dataIntegrityRepository;


    private I0882Parser i0882Parser;

    @Autowired
    public DataIntegrityHandler(final DataIntegrityRepository dataIntegrityRepository, final I0882Parser i0882Parser) {
        this.dataIntegrityRepository = dataIntegrityRepository;
        this.i0882Parser = i0882Parser;
    }

    public void processMessage(final I0882Message message) {
        final List<DataIntegrityResult> results = getDataIntegrityResultsFromMessage(message);
        results.stream().filter(Objects::nonNull).forEach(this::processDataIntegrityResult);
    }

    public List<DataIntegrityResult> getDataIntegrityResultsFromMessage(final I0882Message message) {
        List<DataIntegrityResult> dataIntegrityResults = Collections.emptyList();
        try {
            dataIntegrityResults = i0882Parser.parseMessageToDataIntegrityResult(message);
            logger.info("Successfully parsed record for saving");
        } catch (Exception e) {
            logger.error("Unsuccessfully parsed record for saving", e);
        }
        return dataIntegrityResults;
    }

    private void processDataIntegrityResult(final DataIntegrityResult result) {
        saveDataIntegrityResult(result);
        logErrorIfAnyIdocsMissing(result);
    }

    private void logErrorIfAnyIdocsMissing(DataIntegrityResult result) {
        if (!CollectionUtils.isEmpty(result.getMissingIdocsInES())) {
            logger.error("IDocs missing: {} ", result.getMissingIdocsInES(), new IDocsMissingException(result.toString()));
        }
    }

    private void saveDataIntegrityResult(DataIntegrityResult result) {
        try {
            dataIntegrityRepository.save(result);
            logger.info("Successfully saved record");
        } catch (Exception e) {
            logger.error("Save Failed", e);
        }
    }

}

