package com.eric.repositories.hibernate;

import com.eric.repositories.interfaces.IChatGroupRepository;
import com.eric.ChatGroup;
import com.eric.User;
import org.hibernate.Session;
import org.hibernate.query.Query;

import java.util.List;
import java.util.Properties;

public class ChatGroupHibernateRepository extends AbstractHibernateRepository<Long, ChatGroup> implements IChatGroupRepository {

    public ChatGroupHibernateRepository(Properties props) {
        super(props, ChatGroup.class);
    }

    @Override
    public List<ChatGroup> findByCreatedBy(User creator) {
        try (Session session = sessionFactory.openSession()) {
            Query<ChatGroup> query = session.createQuery(
                    "from ChatGroup where createdBy = :creator and isActive = true order by createdAt desc",
                    ChatGroup.class
            );
            query.setParameter("creator", creator);
            return query.getResultList();
        }
    }

    @Override
    public List<ChatGroup> findByNameContaining(String name) {
        try (Session session = sessionFactory.openSession()) {
            Query<ChatGroup> query = session.createQuery(
                    "from ChatGroup where lower(name) like lower(:name) and isActive = true order by name asc",
                    ChatGroup.class
            );
            query.setParameter("name", "%" + name + "%");
            return query.getResultList();
        }
    }

    @Override
    public List<ChatGroup> findActiveGroups() {
        try (Session session = sessionFactory.openSession()) {
            Query<ChatGroup> query = session.createQuery(
                    "from ChatGroup where isActive = true order by createdAt desc",
                    ChatGroup.class
            );
            return query.getResultList();
        }
    }

    @Override
    public List<ChatGroup> findGroupsByMember(User member) {
        try (Session session = sessionFactory.openSession()) {
            Query<ChatGroup> query = session.createQuery(
                    "select distinct gm.group from GroupMember gm " +
                            "where gm.user = :member and gm.isActive = true and gm.group.isActive = true " +
                            "order by gm.group.name asc",
                    ChatGroup.class
            );
            query.setParameter("member", member);
            return query.getResultList();
        }
    }
}