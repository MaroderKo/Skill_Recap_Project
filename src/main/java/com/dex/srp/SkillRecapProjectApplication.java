package com.dex.srp;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

@Slf4j
@SpringBootApplication(
        exclude = UserDetailsServiceAutoConfiguration.class
)
public class SkillRecapProjectApplication {

    public static void main(String[] args) {
        log.info(">SkillRecapProject starting...");
        SpringApplication.run(SkillRecapProjectApplication.class, args);
    }

}
