package com.eric;

import com.eric.repositories.hibernate.HibernateUtils;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatabaseTestComponent implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {
        System.out.println("🔍 Testing database connection...");

        try {
            boolean isWorking = HibernateUtils.isSessionFactoryWorking();
            if (isWorking) {
                System.out.println("✅ Database connection successful!");
                System.out.println("🚀 WhatsApp Clone API is ready!");
            } else {
                System.err.println("❌ Database connection failed!");
            }
        } catch (Exception e) {
            System.err.println("❌ Database test error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}