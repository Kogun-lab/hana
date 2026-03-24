package org.example.hanacloud.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients
@SpringBootApplication
public class HanaUserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(HanaUserServiceApplication.class, args);
    }
}
