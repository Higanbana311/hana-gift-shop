package com.hana.giftshop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class HanaGiftShopApplication {
    public static void main(String[] args) {
        SpringApplication.run(HanaGiftShopApplication.class, args);
    }
}
