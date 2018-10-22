package com.marksandspencer.extractor.configuration;

import com.google.common.collect.Maps;
import com.marksandspencer.extractor.converter.DozerLocalDateConverter;
import com.marksandspencer.extractor.converter.DozerTimestampConverter;
import com.marksandspencer.extractor.domain.persistence.PurchaseOrder;
import com.marksandspencer.extractor.domain.persistence.kafka.PurchaseOrderMsg;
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

			mapping(PurchaseOrderMsg.class,
					PurchaseOrder.class,
					TypeMappingOptions.wildcard(true),
					TypeMappingOptions.dateFormat(dateFormat))
					.fields("payload.orderType", "orderType")
					.fields("payload.orderNumber", "orderNumber")
					.fields("payload.msgType", "msgType")
					.fields("header.messageId", "messageId")
					.fields("payload.receivingSite", "receivingSite")
					.fields("payload.sendingLocationType", "sendingLocationType")
					.fields("payload.lineItems", "lineItems")
					.fields("payload.receivingSiteId", "receivingSiteId")
					.fields("payload.orderingPartyId", "orderingPartyId")
					.fields("payload.requestedDeliveryDate", "requestedDeliveryDate", FieldsMappingOptions.customConverterId("localDateConverter"))
					.fields("header.correlationId", "correlationId")
					.fields("header.createdTimestamp", "createdTimestamp", FieldsMappingOptions.customConverterId("timeStampConverter"))
					.fields("payload.timestamp", "timestamp", FieldsMappingOptions.customConverterId("timeStampConverter"))
					.fields("payload.purchDept", "purchDept")
					.fields("payload.initialOrderRef", "initialOrderRef")
					.fields("payload.initialOrderDate", "initialOrderDate", FieldsMappingOptions.customConverterId("localDateConverter"))
					.fields("payload.sendingLocation", "sendingLocation");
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
