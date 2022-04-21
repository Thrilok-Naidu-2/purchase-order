package com.marksandspencer.webservice.configuration;


import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration("WebSecurityConfig")
@EnableConfigurationProperties
public class WebSecurityConfig implements WebMvcConfigurer {

    public static final String ALLOWED_ORIGINS = "*";

    public void addCorsMappings(final CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(ALLOWED_ORIGINS)
                .allowedMethods("HEAD", "GET", "POST");
    }

    @Bean
    public RegexCorsConfig getRegexCorsConfiguration(CorsConfiguration cors) {
        return new RegexCorsConfig(cors);
    }


}

