package com.ptit.clone.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    // Booking lifecycle topics
    @Bean public NewTopic bookingRequested()    { return TopicBuilder.name("booking.requested").partitions(3).replicas(1).build(); }
    @Bean public NewTopic bookingMatched()      { return TopicBuilder.name("booking.matched").partitions(3).replicas(1).build(); }
}
