package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;

public interface DataIntegrityProcessor {
    DataIntegrityResult getDataIntegrityResult(final I0882Message.MdInterface mdInterface);
}
