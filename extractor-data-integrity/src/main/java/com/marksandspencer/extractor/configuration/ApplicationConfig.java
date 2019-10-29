package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import com.thoughtworks.xstream.XStream;
import org.springframework.beans.factory.annotation.Value;
import io.prometheus.client.CollectorRegistry;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;



@EnableWebMvc
@EnableCaching
@Configuration
@ComponentScan(value = {"com.marksandspencer.utils.middleware", "com.marksandspencer.extractor",
		"com.marksandspencer.utils.xstream"})
public class ApplicationConfig implements WebMvcConfigurer {


	@Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
	private int maxConnectionIdleTimeInMs;


	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;


	@Value("${spring.data.mongodb.dataIntegrityCollectionName}")
	private String dataIntegrityCollectionName;

	private static final String APP_NAME = "purchase-order-service-extractor-data-integrity";

	private static final String TEST_APP_NAME = "purchase-order-service-extractor-data-integrity-test";


	@Bean
	@Profile("!test")
	public MongoClientURI mongoClientUri(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
		return new MongoClientURI(databaseConfig.getUri(), MongoClientOptions.builder().sslEnabled(securityConfig.getAzureConn())
				.applicationName(APP_NAME).maxConnectionIdleTime(maxConnectionIdleTimeInMs));
	}

	@Bean
	@Profile("!test")
	public MongoClient mongoClient(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
		return new MongoClient(mongoClientUri(databaseConfig, securityConfig));
	}

	@Bean
	@Profile("test")
	public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
		return MongoClientOptions.builder().sslEnabled(securityConfig.getAzureConn()).applicationName(TEST_APP_NAME)
				.maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
	}


	@Bean
	public XStream i0882XStream() {
		return XStreamFactory.buildXStream(I0882Message.class);

	}

	@Bean
	public CollectorRegistry collectorRegistry() {
		return CollectorRegistry.defaultRegistry;
	}



	@Bean
	ValidationJsonUtils validationJsonUtils() {
		return new ValidationJsonUtils("resource:data-integrity.schema.json");
	}

	public String getCollectionName() {
		return collectionName;
	}

	public void setCollectionName(String collectionName) {
		this.collectionName = collectionName;
	}

	public String getDataIntegrityCollectionName() {
		return dataIntegrityCollectionName;
	}

	public void setDataIntegrityCollectionName(String dataIntegrityCollectionName) {
		this.dataIntegrityCollectionName = dataIntegrityCollectionName;
	}

}
