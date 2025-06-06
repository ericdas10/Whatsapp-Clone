package com.eric.repositories.hibernate;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import com.eric.*;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class HibernateUtils {

    private static SessionFactory sessionFactory;
    private static final String HIBERNATE_PROPERTIES_FILE = "hibernate.properties";

    public static SessionFactory getSessionFactory(){
        if ((sessionFactory==null)||(sessionFactory.isClosed()))
            sessionFactory=createNewSessionFactory();
        return sessionFactory;
    }

    private static SessionFactory createNewSessionFactory(){
        try {
            Properties hibernateProperties = new Properties();

            // Load properties from classpath
            InputStream inputStream = HibernateUtils.class.getClassLoader()
                    .getResourceAsStream(HIBERNATE_PROPERTIES_FILE);

            if (inputStream == null) {
                throw new RuntimeException("Could not find " + HIBERNATE_PROPERTIES_FILE + " in classpath");
            }

            hibernateProperties.load(inputStream);
            inputStream.close();

            Configuration configuration = new Configuration();
            configuration.setProperties(hibernateProperties);

            // Add WhatsApp clone entities
            configuration.addAnnotatedClass(User.class)
                    .addAnnotatedClass(Friendship.class)
                    .addAnnotatedClass(ChatGroup.class)
                    .addAnnotatedClass(GroupMember.class)
                    .addAnnotatedClass(Message.class);

            sessionFactory = configuration.buildSessionFactory();

            System.out.println("✅ Hibernate SessionFactory created successfully!");
            return sessionFactory;

        } catch (IOException e) {
            System.err.println("❌ Error loading hibernate.properties: " + e.getMessage());
            throw new RuntimeException("Could not load hibernate.properties file", e);
        } catch (Exception e) {
            System.err.println("❌ Error creating SessionFactory: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Could not create SessionFactory", e);
        }
    }

    public static void closeSessionFactory(){
        if (sessionFactory!=null && !sessionFactory.isClosed()) {
            sessionFactory.close();
            System.out.println("✅ Hibernate SessionFactory closed successfully!");
        }
    }

    // Test method to check if SessionFactory is working
    public static boolean isSessionFactoryWorking() {
        try {
            SessionFactory sf = getSessionFactory();
            return sf != null && !sf.isClosed();
        } catch (Exception e) {
            System.err.println("❌ SessionFactory test failed: " + e.getMessage());
            return false;
        }
    }
}