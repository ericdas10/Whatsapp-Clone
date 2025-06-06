package com.eric.repositories.hibernate;

import com.eric.repositories.interfaces.IUserRepository;
import com.eric.User;
import org.hibernate.Session;
import org.hibernate.query.Query;

import java.util.List;
import java.util.Optional;
import java.util.Properties;

public class UserHibernateRepository extends AbstractHibernateRepository<Long, User> implements IUserRepository {

    public UserHibernateRepository(Properties props) {
        super(props, User.class);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return executeSingleResultQuery(
                "from User where username = :username",
                "username", username
        );
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return executeSingleResultQuery(
                "from User where email = :email",
                "email", email
        );
    }

    @Override
    public List<User> findByUsernameContaining(String username) {
        try (Session session = sessionFactory.openSession()) {
            Query<User> query = session.createQuery(
                    "from User where lower(username) like lower(:username)",
                    User.class
            );
            query.setParameter("username", "%" + username + "%");
            return query.getResultList();
        }
    }

    @Override
    public List<User> findOnlineUsers() {
        try (Session session = sessionFactory.openSession()) {
            Query<User> query = session.createQuery(
                    "from User where isOnline = true",
                    User.class
            );
            return query.getResultList();
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        try (Session session = sessionFactory.openSession()) {
            Query<Long> query = session.createQuery(
                    "select count(u) from User u where u.username = :username",
                    Long.class
            );
            query.setParameter("username", username);
            Long count = query.uniqueResult();
            return count != null && count > 0;
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        try (Session session = sessionFactory.openSession()) {
            Query<Long> query = session.createQuery(
                    "select count(u) from User u where u.email = :email",
                    Long.class
            );
            query.setParameter("email", email);
            Long count = query.uniqueResult();
            return count != null && count > 0;
        }
    }
}