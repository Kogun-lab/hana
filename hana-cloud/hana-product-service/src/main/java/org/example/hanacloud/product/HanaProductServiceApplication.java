package org.example.hanacloud.product;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients
@SpringBootApplication
public class HanaProductServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(HanaProductServiceApplication.class, args);
    }
}
