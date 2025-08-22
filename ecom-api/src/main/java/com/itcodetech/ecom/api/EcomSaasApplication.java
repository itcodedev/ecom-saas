package com.itcodetech.ecom.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication(scanBasePackages = "com.itcodetech.ecom")
@EntityScan("com.itcodetech.ecom")
@EnableJpaRepositories("com.itcodetech.ecom")
public class EcomSaasApplication {
    public static void main(String[] args) {
        SpringApplication.run(EcomSaasApplication.class, args);
    }
}
