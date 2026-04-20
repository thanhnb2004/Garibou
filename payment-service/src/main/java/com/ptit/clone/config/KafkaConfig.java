package com.ptit.clone.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean public NewTopic debitResultTopic()  { return TopicBuilder.name("payment.debit-result").partitions(3).replicas(1).build(); }
    @Bean public NewTopic creditResultTopic() { return TopicBuilder.name("payment.credit-result").partitions(3).replicas(1).build(); }
}
