package com.marksandspencer.extractor.configuration;

import com.google.common.collect.Maps;
import com.marksandspencer.extractor.converter.DozerLocalDateConverter;
import com.marksandspencer.extractor.converter.DozerTimestampConverter;
import com.marksandspencer.extractor.domain.persistence.PurchaseOrder;
import com.marksandspencer.extractor.domain.persistence.kafka.Payload;
import org.dozer.CustomConverter;
import org.dozer.DozerBeanMapper;
import org.dozer.loader.api.BeanMappingBuilder;
import org.dozer.loader.api.FieldsMappingOptions;
import org.dozer.loader.api.TypeMappingOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class DozerConfig {
	//Bean mapping
	BeanMappingBuilder beanMappingBuilder = new BeanMappingBuilder() {
		@Override
		protected void configure() {

			String dateFormat = "yyyy-MM-dd";

			mapping(Payload.class,
					PurchaseOrder.class,
					TypeMappingOptions.wildcard(true),
					TypeMappingOptions.dateFormat(dateFormat))
					.fields("requestedDeliveryDate", "requestedDeliveryDate", FieldsMappingOptions.customConverterId("localDateConverter"))
					.fields("timestamp", "timestamp", FieldsMappingOptions.customConverterId("timeStampConverter"))
					.fields("initialOrderDate", "initialOrderDate", FieldsMappingOptions.customConverterId("localDateConverter"));
		}
	};

	@Bean
	public DozerBeanMapper dozerBeanMapper() throws Exception {
		DozerBeanMapper mapper = new DozerBeanMapper();
		mapper.addMapping(beanMappingBuilder);
		final Map<String, CustomConverter> customConverterMap = Maps.newHashMap();
		customConverterMap.put("localDateConverter", new DozerLocalDateConverter());
		customConverterMap.put("timeStampConverter", new DozerTimestampConverter());
		mapper.setCustomConvertersWithId(customConverterMap);
		return mapper;
	}
}
