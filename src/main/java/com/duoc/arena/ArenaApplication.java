package com.duoc.arena;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

// Se excluye el usuario por defecto de Spring Security: los usuarios estan en la base de datos
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class ArenaApplication {

    public static void main(String[] args) {
        SpringApplication.run(ArenaApplication.class, args);
    }
}
