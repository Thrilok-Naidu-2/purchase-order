package com.marksandspencer.extractor.configuration;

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

import java.util.HashMap;
import java.util.Map;

@Configuration
public class DozerConfig {

    public static final String TIMESTAMP_CONVERTER = "timeStampConverter";

    public static final String LOCALDATE_CONVERTER = "localDateConverter";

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
                    .fields("payload.businessUnit", "businessUnit")
                    .fields("payload.purchaseOrderType", "purchaseOrderType")
                    .fields("payload.orderNumber", "orderNumber")
                    .fields("payload.msgType", "msgType")
                    .fields("header.messageId", "messageId")
                    .fields("header.correlationId", "correlationId")
                    .fields("header.createdTimestamp", "createdTimestamp", FieldsMappingOptions.customConverterId(TIMESTAMP_CONVERTER))
                    .fields("payload.sendingLocationType", "sendingLocationType")
                    .fields("payload.sendingLocationId", "sendingLocationId")
                    .fields("payload.sendSapCode", "sendSapCode")
                    .fields("payload.supplierFactoryId", "supplierFactoryId")
                    .fields("payload.purchDept", "purchDept")
                    .fields("payload.timestamp", "timestamp", FieldsMappingOptions.customConverterId(TIMESTAMP_CONVERTER))
                    .fields("payload.initialOrderRef", "initialOrderRef")
                    .fields("payload.initialOrderDate", "initialOrderDate", FieldsMappingOptions.customConverterId(LOCALDATE_CONVERTER))
                    .fields("payload.receivingLocationType", "receivingLocationType")
                    .fields("payload.receivingLocationId", "receivingLocationId")

                    .fields("payload.recSapCode", "recSapCode")
                    .fields("payload.requestedDeliveryDate", "requestedDeliveryDate", FieldsMappingOptions.customConverterId(LOCALDATE_CONVERTER))
                    .fields("payload.fobDate", "fobDate", FieldsMappingOptions.customConverterId(LOCALDATE_CONVERTER))
                    .fields("payload.forwardingAgentId", "forwardingAgentId")
                    .fields("payload.invoicingPartyId", "invoicingPartyId")
                    .fields("payload.orderingPartyId", "orderingPartyId")
                    .fields("payload.rtmPartyId", "rtmPartyId")
                    .fields("payload.reprocessorPartyId", "reprocessorPartyId")
                    .fields("payload.shippingMethod", "shippingMethod")
                    .fields("payload.lineItems", "lineItems", FieldsMappingOptions.copyByReference());
        }
    };

    @Bean
    public DozerBeanMapper dozerBeanMapper() {
        DozerBeanMapper mapper = new DozerBeanMapper();
        mapper.addMapping(beanMappingBuilder);
        final Map<String, CustomConverter> customConverterMap = new HashMap<>();
        customConverterMap.put(LOCALDATE_CONVERTER, new DozerLocalDateConverter());
        customConverterMap.put(TIMESTAMP_CONVERTER, new DozerTimestampConverter());
        mapper.setCustomConvertersWithId(customConverterMap);
        return mapper;
    }
}
