package org.example.dingwan;

import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Configurable
public class DingwanApplication {

    public static void main(String[] args) {
        SpringApplication.run(DingwanApplication.class, args);
    }

}
