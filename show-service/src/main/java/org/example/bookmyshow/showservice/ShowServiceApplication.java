package org.example.bookmyshow.showservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "org.example.bookmyshow.showservice.client")
public class ShowServiceApplication {

    public static void main(String[] args) {

        SpringApplication.run(ShowServiceApplication.class, args);

    }

}