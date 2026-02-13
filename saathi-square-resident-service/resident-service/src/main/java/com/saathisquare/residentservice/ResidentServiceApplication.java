package com.saathisquare.residentservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = "com.saathisquare.residentservice")
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.saathisquare.residentservice.client")
public class ResidentServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ResidentServiceApplication.class, args);
	}
}

