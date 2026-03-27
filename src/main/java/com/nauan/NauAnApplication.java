package com.nauan;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class NauAnApplication {
    public static void main(String[] args) {
        SpringApplication.run(NauAnApplication.class, args);
        System.out.println("===========================================");
        System.out.println("  NấuĂn đang chạy tại: http://localhost:8080");
        System.out.println("  Admin: admin@nauan.com / admin123");
        System.out.println("===========================================");
    }
}
