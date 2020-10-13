package com.marksandspencer.extractor.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@EnableWebMvc
@EnableCaching
@Configuration
@ComponentScan(basePackages = { "com.marksandspencer.extractor", "com.marksandspencer.kafkaeventhub" }, excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, value = com.marksandspencer.kafkaeventhub.service.FailedKafkaEventReprocessorService.class))
public class ApplicationConfig implements WebMvcConfigurer {

	@Value("${spring.data.mongodb.kafkaEventHistoryCollectionName}")
	private String kafkaEventHistoryCollectionName;

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry
				.addMapping("/**")
				.allowedOrigins("*")
				.allowedMethods("GET", "POST");
	}

	public String getKafkaEventHistoryCollectionName() {
		return kafkaEventHistoryCollectionName;
	}

	public void setKafkaEventHistoryCollectionName(String kafkaEventHistoryCollectionName) {
		this.kafkaEventHistoryCollectionName = kafkaEventHistoryCollectionName;
	}

}
