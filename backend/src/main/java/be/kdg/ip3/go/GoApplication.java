package be.kdg.ip3.go;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GoApplication {

    public static void main(String[] args) {
        SpringApplication.run(GoApplication.class, args);
    }

}
