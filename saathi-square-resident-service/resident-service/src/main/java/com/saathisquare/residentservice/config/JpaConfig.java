package com.saathisquare.residentservice.config;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "com.saathisquare.residentservice.repository")
@EntityScan(basePackages = "com.saathisquare.residentservice.model")
public class JpaConfig {
}

