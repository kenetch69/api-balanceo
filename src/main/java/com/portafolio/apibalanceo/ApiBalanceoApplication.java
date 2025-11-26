package com.portafolio.apibalanceo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class ApiBalanceoApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiBalanceoApplication.class, args);
    }

}
