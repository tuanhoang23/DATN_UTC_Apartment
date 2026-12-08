package com.utc.smartapartment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(excludeName = {
        "org.springframework.ai.autoconfigure.openai.OpenAiAutoConfiguration"
})
@EnableScheduling
@EnableAsync
public class SmartApartmentApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartApartmentApplication.class, args);
    }

}
