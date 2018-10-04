package com.marksandspencer.webservice.meta.configuration;

import ch.qos.logback.access.tomcat.LogbackValve;
import com.marksandspencer.webservice.logging.LoggingFilter;
import com.mongodb.MongoClientOptions;
import io.prometheus.client.CollectorRegistry;
import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.server.WebServerFactory;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

import java.util.List;

@Configuration
@EnableWebMvc
@EnableCaching
@EnableSpringDataWebSupport
@Order(0)
public class ApplicationConfig extends WebMvcConfigurerAdapter {

	@Value("${spring.data.mongodb.collectionName}")
	private String collectionName;

	@Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
	private String maxConnectionIdleTimeInMs;

	@Value("${security.azureConn}")
	String azureConn;

	public String getCollectionName() {
		return collectionName;
	}

	public void setCollectionName(final String collectionName) {
		this.collectionName = collectionName;
	}

    @Override
	public void addResourceHandlers(final ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/static/**").addResourceLocations("/static/").setCachePeriod(3600);
		registry.addResourceHandler("swagger-ui.html")
				.addResourceLocations("classpath:/META-INF/resources/");
		registry.addResourceHandler("/webjars/**")
				.addResourceLocations("classpath:/META-INF/resources/webjars/");
	}

	@Override
	public void addArgumentResolvers(final List<HandlerMethodArgumentResolver> argumentResolvers) {
		final PageableHandlerMethodArgumentResolver resolver = new PageableHandlerMethodArgumentResolver();
		resolver.setFallbackPageable(new PageRequest(0, 7));
		argumentResolvers.add(resolver);
	}

	@Bean
	public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
		if (BooleanUtils.toBoolean(azureConn)) {
			return MongoClientOptions.builder().sslEnabled(true).maxConnectionIdleTime(Integer.parseInt(maxConnectionIdleTimeInMs)).build();
		} else {
			return MongoClientOptions.builder().sslEnabled(false).maxConnectionIdleTime(Integer.parseInt(maxConnectionIdleTimeInMs)).build();
		}
	}

	@Bean
	public FilterRegistrationBean filterBean() {
		final FilterRegistrationBean filterRegBean = new FilterRegistrationBean();
		filterRegBean.setFilter(new LoggingFilter());
		filterRegBean.addUrlPatterns("/api/webservice/v1/*");
		filterRegBean.setEnabled(Boolean.TRUE);
		filterRegBean.setName("Requestloggingfilter");
		return filterRegBean;
	}

	@Bean
	public WebServerFactory servletContainer() {
		final TomcatServletWebServerFactory tomcat = new TomcatServletWebServerFactory();
		final LogbackValve logbackValve = new LogbackValve();
		logbackValve.setFilename("logback-access.xml");
		tomcat.addContextValves(logbackValve);
		return tomcat;
	}

	/*@Bean
	public ProductService productService(final ProductRepository repo) {
		return new ProductServiceImpl(repo);
	}*/

	@Bean
	public CollectorRegistry collectorRegistry() {
		return CollectorRegistry.defaultRegistry;
	}


	/**
	 * Servlet registration bean.
	 *
	 * @return the servlet registration bean
	 */
	@Bean
	ServletRegistrationBean servletRegistrationBean() {
		DefaultExports.initialize();
		return new ServletRegistrationBean(new MetricsServlet(), "/metrics");
	}
}
