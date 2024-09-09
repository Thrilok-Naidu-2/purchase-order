package com.marksandspencer.webservice.configuration;

import ch.qos.logback.access.tomcat.LogbackValve;
import com.marksandspencer.utils.interceptor.AppNameLoggerInterceptor;
import com.marksandspencer.utils.logging.LoggingFilter;
import jakarta.servlet.Filter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
@EnableWebMvc
@EnableCaching
@EnableSpringDataWebSupport
@Order(0)
public class ApplicationConfig implements WebMvcConfigurer {

    @Value("${spring.data.mongodb.collectionName}")
    private String collectionName;

    @Value("${uuid.key:x-transaction-id}")
    private String appUuidKey;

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
        resolver.setFallbackPageable(PageRequest.of(0, 7));
        argumentResolvers.add(resolver);
    }

    @Bean
    public FilterRegistrationBean<Filter> filterBean() {
        final FilterRegistrationBean<Filter> filterRegBean = new FilterRegistrationBean<>();
        filterRegBean.setFilter(new LoggingFilter(appUuidKey, false));
        filterRegBean.addUrlPatterns("/api/purchaseorder/v1/*");
        filterRegBean.setEnabled(Boolean.TRUE);
        filterRegBean.setName("Requestloggingfilter");
        return filterRegBean;
    }

    @Bean
    public AppNameLoggerInterceptor appNameLoggerInterceptor() {
        return new AppNameLoggerInterceptor();
    }

    @Bean
    public TomcatServletWebServerFactory  servletContainer() {
        final TomcatServletWebServerFactory tomcat = new TomcatServletWebServerFactory();
        final LogbackValve logbackValve = new LogbackValve();
        logbackValve.setFilename("logback-access.xml");
        tomcat.addContextValves(logbackValve);
        return tomcat;
    }

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.setUseTrailingSlashMatch(true);
    }

}
