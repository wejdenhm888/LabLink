package com.sip.lablink;

import com.sip.lablink.entities.Role;
import com.sip.lablink.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class LablinkApplication {

    public static void main(String[] args) {
        SpringApplication.run(LablinkApplication.class, args);
    }

    
    @Bean
    public CommandLineRunner initRoles(RoleRepository roleRepository) {
        return args -> {
            if (roleRepository.findByLibelle("ADMIN").isEmpty()) {
                roleRepository.save(new Role("ADMIN"));
            }
            if (roleRepository.findByLibelle("COLLABORATEUR").isEmpty()) {
                roleRepository.save(new Role("COLLABORATEUR"));
            }
        };
    }
}