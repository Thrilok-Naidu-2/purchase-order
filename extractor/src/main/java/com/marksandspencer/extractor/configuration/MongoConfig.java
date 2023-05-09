package com.marksandspencer.extractor.configuration;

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
//    @Bean
//    @Profile("!test")
//    public MongoClientURI mongoClientURI(final DatabaseConfig databaseConfig) {
//        return new MongoClientURI(databaseConfig.getUri(),
//                MongoClientOptions
//                        .builder()
//                        .sslEnabled(azureConn)
//                        .maxConnectionIdleTime(Integer.parseInt(maxConnectionIdleTimeInMs)));
//    }
//
//    @Bean
//    @Profile("!test")
//    public MongoClient mongoClient(final DatabaseConfig databaseConfig) {
//        return new MongoClient(mongoClientURI(databaseConfig));
//    }
//
//    @Bean
//    @Profile("test")
//    public MongoClientOptions mongoClientOptions() {
//        return MongoClientOptions
//                .builder()
//                .sslEnabled(azureConn)
//                .maxConnectionIdleTime(Integer.parseInt(maxConnectionIdleTimeInMs))
//                .build();
//    }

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