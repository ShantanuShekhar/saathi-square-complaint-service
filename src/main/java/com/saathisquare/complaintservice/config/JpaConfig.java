package com.saathisquare.complaintservice.config;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "com.saathisquare.complaintservice.repository")
@EntityScan(basePackages = "com.saathisquare.complaintservice.model")
public class JpaConfig {
}

