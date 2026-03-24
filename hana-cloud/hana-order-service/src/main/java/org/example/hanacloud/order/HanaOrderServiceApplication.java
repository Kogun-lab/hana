package org.example.hanacloud.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients
@SpringBootApplication
public class HanaOrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(HanaOrderServiceApplication.class, args);
    }
}
