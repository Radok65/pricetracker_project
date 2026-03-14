package dev.pavel.kursovaya;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.RestController;


@SpringBootApplication
@RestController
@EnableScheduling
public class KursovayaApplication {

    public static void main(String[] args) {
        SpringApplication.run(KursovayaApplication.class, args);
    }

}
