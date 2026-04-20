package com.ptit.clone.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic matchingDriverFound() {
        return TopicBuilder.name("matching.driver-found").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic driverRideRequest() {
        return TopicBuilder.name("driver.ride-request").partitions(3).replicas(1).build();
    }
}
