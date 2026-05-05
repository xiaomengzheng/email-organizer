package io.github.xiaomengzheng.emailorganizer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EmailorganizerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmailorganizerApplication.class, args);
    }
}
