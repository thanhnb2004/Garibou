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
    @Bean public NewTopic bookingDriverArrived(){ return TopicBuilder.name("booking.driver-arrived").partitions(3).replicas(1).build(); }
    @Bean public NewTopic bookingPickup()       { return TopicBuilder.name("booking.pickup").partitions(3).replicas(1).build(); }
    @Bean public NewTopic bookingOngoing()      { return TopicBuilder.name("booking.ongoing").partitions(3).replicas(1).build(); }
    @Bean public NewTopic bookingCompleted()    { return TopicBuilder.name("booking.completed").partitions(3).replicas(1).build(); }
    @Bean public NewTopic bookingCancelled()    { return TopicBuilder.name("booking.cancelled").partitions(3).replicas(1).build(); }

    // Saga command topics
    @Bean public NewTopic sagaCalculateFare()   { return TopicBuilder.name("saga.calculate-fare").partitions(3).replicas(1).build(); }
    @Bean public NewTopic sagaDebitPassenger()  { return TopicBuilder.name("saga.debit-passenger").partitions(3).replicas(1).build(); }
    @Bean public NewTopic sagaCreditDriver()    { return TopicBuilder.name("saga.credit-driver").partitions(3).replicas(1).build(); }
}
