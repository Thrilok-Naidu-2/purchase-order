package com.marksandspencer.stack.configuration;

import com.marksandspencer.stack.helper.HttpUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import nl.altindag.ssl.SSLFactory;

import javax.net.ssl.SSLContext;


@EnableAutoConfiguration
@EnableMongoRepositories(basePackages = "com.marksandspencer.stack.repository")
@EnableMongoAuditing
@Configuration
public class ApplicationConfig {

	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;

	@Value("${purchaseorder.x-api-key}")
	private String apiKey;

	@Value("${purchaseorder.endpoint}")
	private String endpoint;

	public String getApiKey() {
		return apiKey;
	}

	public String getEndpoint() {
		return endpoint;
	}

	public String getCollectionName() {
		return collectionName;
	}

	@Bean
	public HttpUtils httpUtils() {
		return new HttpUtils();
	}

	@Bean
	public SSLContext sslContext() throws Exception {
		var sslFactorBuilder = SSLFactory.builder();
		sslFactorBuilder.withDefaultTrustMaterial();
		sslFactorBuilder.withProtocols("TLSv1.2");
		return sslFactorBuilder.build().getSslContext();
	}



}
