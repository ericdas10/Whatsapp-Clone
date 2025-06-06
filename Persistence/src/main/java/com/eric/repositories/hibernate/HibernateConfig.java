package com.eric.repositories.hibernate;

import org.hibernate.SessionFactory;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class HibernateConfig {
    private static final String HIBERNATE_PROPERTIES_FILE = "hibernate.properties";
    private static Properties hibernateProperties;

    public static Properties getProperties() {
        if (hibernateProperties == null) {
            loadProperties();
        }
        return hibernateProperties;
    }

    public static SessionFactory getSessionFactory() {
        return HibernateUtils.getSessionFactory();
    }

    private static void loadProperties() {
        hibernateProperties = new Properties();
        try {
            // Try to load properties from classpath first
            InputStream resourceStream = HibernateConfig.class.getClassLoader().getResourceAsStream(HIBERNATE_PROPERTIES_FILE);

            if (resourceStream != null) {
                hibernateProperties.load(resourceStream);
            } else {
                // If not found in classpath, try to load as file
                try (FileInputStream fileInputStream = new FileInputStream(HIBERNATE_PROPERTIES_FILE)) {
                    hibernateProperties.load(fileInputStream);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not load hibernate.properties file", e);
        }
    }

    // Method to get database URL for dynamic configuration
    public static String getDatabaseUrl() {
        return getProperties().getProperty("hibernate.connection.url");
    }

    // Method to get database username
    public static String getDatabaseUsername() {
        return getProperties().getProperty("hibernate.connection.username");
    }

    // Method to get database password
    public static String getDatabasePassword() {
        return getProperties().getProperty("hibernate.connection.password");
    }

    // Method to check if we're in development mode
    public static boolean isDevelopmentMode() {
        String showSql = getProperties().getProperty("hibernate.show_sql");
        return "true".equalsIgnoreCase(showSql);
    }

    // Method to get dialect
    public static String getDialect() {
        return getProperties().getProperty("hibernate.dialect");
    }
}