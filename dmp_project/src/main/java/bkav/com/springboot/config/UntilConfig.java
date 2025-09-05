package bkav.com.springboot.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class UntilConfig {
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
