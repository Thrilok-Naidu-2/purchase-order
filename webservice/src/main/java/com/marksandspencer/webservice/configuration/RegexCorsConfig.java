package com.marksandspencer.webservice.configuration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.cors.CorsConfiguration;

import java.util.List;

import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class RegexCorsConfig extends CorsConfiguration {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegexCorsConfig.class);

    @Value("#{'${allowedOrigins}'.split(',')}")
    private List<Pattern> allowedOriginsRegex;

    RegexCorsConfig(CorsConfiguration other) {
        setAllowCredentials(other.getAllowCredentials());
        setAllowedOrigins(other.getAllowedOrigins());
        setAllowedHeaders(other.getAllowedHeaders());
        setAllowedMethods(other.getAllowedMethods());
        setExposedHeaders(other.getExposedHeaders());
        setMaxAge(other.getMaxAge());
    }

    @Override
    public void addAllowedOrigin(String origin) {
        super.addAllowedOrigin(origin);
        try {
            allowedOriginsRegex.add(Pattern.compile(origin));
        } catch (PatternSyntaxException e) {
            LOGGER.warn("Wrong syntax for the origin" + origin + "as a regular expression", e);
        }
    }

    @Override
    public String checkOrigin(String requestOrigin) {
        String result = super.checkOrigin(requestOrigin);
        return result != null ? result : checkOriginWithRegularExpression(requestOrigin);
    }

    private String checkOriginWithRegularExpression(String requestOrigin) {
        boolean match = allowedOriginsRegex.stream().anyMatch(pattern -> pattern.matcher(requestOrigin).matches());
        return match ? requestOrigin : null;
    }

}