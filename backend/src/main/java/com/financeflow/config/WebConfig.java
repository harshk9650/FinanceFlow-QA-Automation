package com.financeflow.config;

import com.financeflow.model.User;
import com.financeflow.repo.UserRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:5173")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS");
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // seed two users so the tests have something to log in with
    @Bean
    CommandLineRunner seedUsers(UserRepo users, BCryptPasswordEncoder enc) {
        return args -> {
            seed(users, enc, "Test User", "test@financeflow.com", "Test@1234");
            seed(users, enc, "Other User", "other@financeflow.com", "Other@1234");
        };
    }

    private void seed(UserRepo users, BCryptPasswordEncoder enc, String name, String email, String pwd) {
        if (users.findByEmail(email).isPresent()) return;
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPasswordHash(enc.encode(pwd));
        users.save(u);
    }
}
