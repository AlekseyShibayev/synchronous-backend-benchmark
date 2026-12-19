package io.github.alekseyshibayev.synchronousbackendbenchmark.backend2;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.webmvc.autoconfigure.WebMvcObservationAutoConfiguration;

@SpringBootApplication(exclude = WebMvcObservationAutoConfiguration.class)
public class Backend2Application {

    public static void main(String[] args) {
        SpringApplication.run(Backend2Application.class, args);
    }
}
