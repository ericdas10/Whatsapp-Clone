package com.eric.repositories.hibernate;

import com.eric.Entity;
import com.eric.repositories.interfaces.IRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;
import java.util.Optional;
import java.util.Properties;

public abstract class AbstractHibernateRepository<ID, E extends Entity<ID>> implements IRepository<ID, E> {
    protected SessionFactory sessionFactory;
    private final Class<E> entityClass;

    public AbstractHibernateRepository(Properties props, Class<E> entityClass) {
        this.entityClass = entityClass;
        this.sessionFactory = HibernateUtils.getSessionFactory();
    }

    @Override
    public Optional<E> findOne(ID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID must not be null");
        }

        try (Session session = sessionFactory.openSession()) {
            E entity = session.get(entityClass, id);
            return Optional.ofNullable(entity);
        }
    }

    @Override
    public Iterable<E> findAll() {
        try (Session session = sessionFactory.openSession()) {
            Query<E> query = session.createQuery("from " + entityClass.getSimpleName(), entityClass);
            return query.getResultList();
        }
    }

    @Override
    public Optional<E> save(E entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity must not be null");
        }

        try (Session session = sessionFactory.openSession()) {
            Transaction tx = null;
            try {
                tx = session.beginTransaction();
                session.persist(entity);
                session.flush();
                tx.commit();
                return Optional.of(entity);
            } catch (Exception e) {
                if (tx != null) {
                    tx.rollback();
                }
                throw new RuntimeException("Error saving entity", e);
            }
        }
    }

    @Override
    public Optional<E> delete(ID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID must not be null");
        }

        try (Session session = sessionFactory.openSession()) {
            Transaction tx = null;
            try {
                tx = session.beginTransaction();
                E entity = session.get(entityClass, id);
                if (entity != null) {
                    session.remove(entity);
                    tx.commit();
                    return Optional.of(entity);
                }
                tx.commit();
                return Optional.empty();
            } catch (Exception e) {
                if (tx != null) {
                    tx.rollback();
                }
                throw new RuntimeException("Error deleting entity", e);
            }
        }
    }

    @Override
    public Optional<E> update(ID id, E entity) {
        if (entity == null || id == null) {
            throw new IllegalArgumentException("Entity and ID must not be null");
        }

        try (Session session = sessionFactory.openSession()) {
            Transaction tx = null;
            try {
                tx = session.beginTransaction();
                E existingEntity = session.get(entityClass, id);
                if (existingEntity != null) {
                    entity.setId(id);
                    E updatedEntity = session.merge(entity);
                    tx.commit();
                    return Optional.of(updatedEntity);
                }
                tx.commit();
                return Optional.empty();
            } catch (Exception e) {
                if (tx != null) {
                    tx.rollback();
                }
                throw new RuntimeException("Error updating entity", e);
            }
        }
    }

    // Helper method for executing queries
    protected List<E> executeQuery(String hql, Object... parameters) {
        try (Session session = sessionFactory.openSession()) {
            Query<E> query = session.createQuery(hql, entityClass);
            for (int i = 0; i < parameters.length; i += 2) {
                if (i + 1 < parameters.length) {
                    query.setParameter((String) parameters[i], parameters[i + 1]);
                }
            }
            return query.getResultList();
        }
    }

    // Helper method for executing single result queries
    protected Optional<E> executeSingleResultQuery(String hql, Object... parameters) {
        try (Session session = sessionFactory.openSession()) {
            Query<E> query = session.createQuery(hql, entityClass);
            for (int i = 0; i < parameters.length; i += 2) {
                if (i + 1 < parameters.length) {
                    query.setParameter((String) parameters[i], parameters[i + 1]);
                }
            }
            E result = query.uniqueResult();
            return Optional.ofNullable(result);
        }
    }
}