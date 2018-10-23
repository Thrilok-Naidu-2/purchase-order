package com.marksandspencer.extractor.converter;

import com.marksandspencer.utils.datetime.InstantUtils;
import org.dozer.CustomConverter;

import java.time.Instant;


public class DozerTimestampConverter implements CustomConverter {

	@Override
	public Object convert(Object destination, Object source, Class destClass, Class sourceClass) {

		if (source instanceof String) {
			String sourceTime = (String) source;
			return InstantUtils.fromIsoDateTime(sourceTime);
		} else if (source instanceof Instant) {
			Instant sourceTime = (Instant) source;
			return sourceTime.toString();
		}
		return null;
	}
}