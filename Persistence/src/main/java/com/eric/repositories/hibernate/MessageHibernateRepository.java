package com.eric.repositories.hibernate;

import com.eric.repositories.interfaces.IMessageRepository;
import com.eric.Message;
import com.eric.User;
import com.eric.ChatGroup;
import com.eric.MessageType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.Session;
import org.hibernate.query.Query;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Properties;

public class MessageHibernateRepository extends AbstractHibernateRepository<Long, Message> implements IMessageRepository {

    public MessageHibernateRepository(Properties props) {
        super(props, Message.class);
    }

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<Message> findRecentPrivate(Long u1, Long u2, int limit) {
        var q = """
        select m from Message m
          join fetch m.sender s
          join fetch m.receiver r
        where (s.id = :u1 and r.id = :u2)
           or (s.id = :u2 and r.id = :u1)
        order by m.sentAt asc
    """;
        return em.createQuery(q, Message.class)
                .setParameter("u1", u1)
                .setParameter("u2", u2)
                .setMaxResults(limit)
                .getResultList();
    }

    @Override
    public List<Message> findRecentGroup(Long gid, int limit) {
        var q = """
        select m from Message m
          join fetch m.sender s
        where m.group.id = :gid
        order by m.sentAt asc
    """;
        return em.createQuery(q, Message.class)
                .setParameter("gid", gid)
                .setMaxResults(limit)
                .getResultList();
    }

    @Override
    @Transactional
    public void markAsRead(Long messageId, Long userId) {
        // Only allow the receiver to mark as read
        String jpql = """
        update Message m
        set m.isRead = true, m.readAt = CURRENT_TIMESTAMP
        where m.id = :mid
          and m.receiver.id = :uid
          and m.isRead = false
    """;
        em.createQuery(jpql)
                .setParameter("mid", messageId)
                .setParameter("uid", userId)
                .executeUpdate();
    }

    @Override
    @Transactional // IMPORTANT: this method must run in a transaction
    public int markPrivateAsRead(Long messageId, Long receiverId) {
        String jpql = """
            update Message m
            set m.isRead = true, m.readAt = CURRENT_TIMESTAMP
            where m.id = :mid
              and m.receiver.id = :rid
              and m.isRead = false
        """;
        int updated = em.createQuery(jpql)
                .setParameter("mid", messageId)
                .setParameter("rid", receiverId)
                .executeUpdate();

        // optional: ensure changes are flushed before returning
        em.flush();
        return updated;
    }

    @Override
    @Transactional
    public int markPrivateThreadAsRead(Long receiverId, Long otherUserId) {
        String jpql = """
            update Message m
            set m.isRead = true, m.readAt = CURRENT_TIMESTAMP
            where m.receiver.id = :rid
              and m.sender.id   = :oid
              and m.isRead = false
        """;
        int updated = em.createQuery(jpql)
                .setParameter("rid", receiverId)
                .setParameter("oid", otherUserId)
                .executeUpdate();
        em.flush();
        return updated;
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