package com.janseva;

import com.janseva.config.AdminProperties;
import com.janseva.config.MailProperties;
import com.janseva.config.OtpProperties;
import com.janseva.config.UploadProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableConfigurationProperties({
        AdminProperties.class,
        OtpProperties.class,
        UploadProperties.class,
        MailProperties.class
})
@EnableAsync
public class JansevaApplication {

    public static void main(String[] args) {
        SpringApplication.run(JansevaApplication.class, args);
    }
}
