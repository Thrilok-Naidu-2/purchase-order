package com.marksandspencer.webservice.configuration;

//import com.mongodb.ConnectionString;
//import com.mongodb.MongoClientSettings;
//import com.mongodb.client.MongoClient;
//import com.mongodb.client.MongoClients;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//import static java.util.concurrent.TimeUnit.MILLISECONDS;
//
//@Configuration
public class MongoConfig {

//    @Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
//    private Long maxConnectionIdleTimeInMs;
//
//    @Value("${security.azureConn:false}")
//    private boolean azureConn;
//
//
//    @Bean
//    public MongoClientSettings mongoClientSettings(final DatabaseConfig databaseConfig) {
//        return MongoClientSettings
//                .builder().applyConnectionString(new ConnectionString(databaseConfig.getUri()))
//                .applyToSslSettings(builder -> builder.enabled(azureConn))
//                .applyToConnectionPoolSettings(builder -> builder.maxConnectionIdleTime(
//                        maxConnectionIdleTimeInMs , MILLISECONDS))
//                .build();
//    }
//
//    @Bean
//    public MongoClient mongoClient(final DatabaseConfig databaseConfig) {
//        return MongoClients.create(mongoClientSettings(databaseConfig));
//    }

}