package com.eric.repositories.hibernate;

import com.eric.repositories.interfaces.IMessageRepository;
import com.eric.Message;
import com.eric.User;
import com.eric.ChatGroup;
import com.eric.MessageType;
import org.hibernate.Session;
import org.hibernate.query.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Properties;

public class MessageHibernateRepository extends AbstractHibernateRepository<Long, Message> implements IMessageRepository {

    public MessageHibernateRepository(Properties props) {
        super(props, Message.class);
    }

    @Override
    public List<Message> findPrivateMessagesBetweenUsers(User user1, User user2) {
        try (Session session = sessionFactory.openSession()) {
            Query<Message> query = session.createQuery(
                    "from Message where " +
                            "((sender = :user1 and receiver = :user2) or " +
                            "(sender = :user2 and receiver = :user1)) " +
                            "and isDeleted = false " +
                            "order by sentAt asc",
                    Message.class
            );
            query.setParameter("user1", user1);
            query.setParameter("user2", user2);
            return query.getResultList();
        }
    }

    @Override
    public List<Message> findGroupMessages(ChatGroup group) {
        try (Session session = sessionFactory.openSession()) {
            Query<Message> query = session.createQuery(
                    "from Message where group = :group and isDeleted = false order by sentAt asc",
                    Message.class
            );
            query.setParameter("group", group);
            return query.getResultList();
        }
    }

    @Override
    public List<Message> findUnreadMessages(User receiver) {
        try (Session session = sessionFactory.openSession()) {
            Query<Message> query = session.createQuery(
                    "from Message where receiver = :receiver and isRead = false and isDeleted = false order by sentAt asc",
                    Message.class
            );
            query.setParameter("receiver", receiver);
            return query.getResultList();
        }
    }

    @Override
    public List<Message> findMessagesBySender(User sender) {
        try (Session session = sessionFactory.openSession()) {
            Query<Message> query = session.createQuery(
                    "from Message where sender = :sender and isDeleted = false order by sentAt desc",
                    Message.class
            );
            query.setParameter("sender", sender);
            return query.getResultList();
        }
    }

    @Override
    public List<Message> findMessagesByType(MessageType type) {
        try (Session session = sessionFactory.openSession()) {
            Query<Message> query = session.createQuery(
                    "from Message where messageType = :type and isDeleted = false order by sentAt desc",
                    Message.class
            );
            query.setParameter("type", type);
            return query.getResultList();
        }
    }

    @Override
    public List<Message> findMessagesAfterDate(LocalDateTime date) {
        try (Session session = sessionFactory.openSession()) {
            Query<Message> query = session.createQuery(
                    "from Message where sentAt > :date and isDeleted = false order by sentAt asc",
                    Message.class
            );
            query.setParameter("date", date);
            return query.getResultList();
        }
    }

    @Override
    public List<Message> findRecentPrivateMessages(User user1, User user2, int limit) {
        try (Session session = sessionFactory.openSession()) {
            Query<Message> query = session.createQuery(
                    "from Message where " +
                            "((sender = :user1 and receiver = :user2) or " +
                            "(sender = :user2 and receiver = :user1)) " +
                            "and isDeleted = false " +
                            "order by sentAt desc",
                    Message.class
            );
            query.setParameter("user1", user1);
            query.setParameter("user2", user2);
            query.setMaxResults(limit);
            return query.getResultList();
        }
    }

    @Override
    public List<Message> findRecentGroupMessages(ChatGroup group, int limit) {
        try (Session session = sessionFactory.openSession()) {
            Query<Message> query = session.createQuery(
                    "from Message where group = :group and isDeleted = false order by sentAt desc",
                    Message.class
            );
            query.setParameter("group", group);
            query.setMaxResults(limit);
            return query.getResultList();
        }
    }

    @Override
    public long countUnreadMessages(User receiver) {
        try (Session session = sessionFactory.openSession()) {
            Query<Long> query = session.createQuery(
                    "select count(m) from Message m where m.receiver = :receiver and m.isRead = false and m.isDeleted = false",
                    Long.class
            );
            query.setParameter("receiver", receiver);
            Long count = query.uniqueResult();
            return count != null ? count : 0;
        }
    }
}