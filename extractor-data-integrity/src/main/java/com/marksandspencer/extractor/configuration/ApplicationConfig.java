package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.NoTypePermission;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;



@EnableWebMvc
@EnableCaching
@Configuration
@ComponentScan(value = {"com.marksandspencer.utils.middleware", "com.marksandspencer.extractor",
		"com.marksandspencer.utils.xstream"})
public class ApplicationConfig implements WebMvcConfigurer {

	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;


	@Value("${spring.data.mongodb.dataIntegrityCollectionName}")
	private String dataIntegrityCollectionName;

	private static final String APP_NAME = "purchase-order-service-extractor-data-integrity";

	private static final String TEST_APP_NAME = "purchase-order-service-extractor-data-integrity-test";


	@Bean
	public XStream i0882XStream() {
		XStream xStream = XStreamFactory.buildXStream(I0882Message.class);
		xStream.addPermission(NoTypePermission.NONE); //forbid everything
		xStream.allowTypes(new Class[] {I0882Message.class});
		return xStream;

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
