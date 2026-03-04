package com.mymoney.expensive;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(basePackages = {"com.mymoney.common", "com.mymoney.expensive"})
public class ExpensiveServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ExpensiveServiceApplication.class, args);
	}

}