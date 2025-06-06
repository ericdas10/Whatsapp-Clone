package com.eric.repositories.hibernate;

import com.eric.repositories.interfaces.IFriendshipRepository;
import com.eric.Friendship;
import com.eric.FriendshipStatus;
import com.eric.User;
import org.hibernate.Session;
import org.hibernate.query.Query;

import java.util.List;
import java.util.Optional;
import java.util.Properties;

public class FriendshipHibernateRepository extends AbstractHibernateRepository<Long, Friendship> implements IFriendshipRepository {

    public FriendshipHibernateRepository(Properties props) {
        super(props, Friendship.class);
    }

    @Override
    public Optional<Friendship> findBySenderAndReceiver(User sender, User receiver) {
        try (Session session = sessionFactory.openSession()) {
            Query<Friendship> query = session.createQuery(
                    "from Friendship f " +
                            "join fetch f.sender " +
                            "join fetch f.receiver " +
                            "where f.sender = :sender and f.receiver = :receiver",
                    Friendship.class
            );
            query.setParameter("sender", sender);
            query.setParameter("receiver", receiver);
            return Optional.ofNullable(query.uniqueResult());
        }
    }

    @Override
    public List<Friendship> findBySenderAndStatus(User sender, FriendshipStatus status) {
        try (Session session = sessionFactory.openSession()) {
            Query<Friendship> query = session.createQuery(
                    "from Friendship f " +
                            "join fetch f.sender " +
                            "join fetch f.receiver " +
                            "where f.sender = :sender and f.status = :status",
                    Friendship.class
            );
            query.setParameter("sender", sender);
            query.setParameter("status", status);
            return query.getResultList();
        }
    }

    @Override
    public List<Friendship> findByReceiverAndStatus(User receiver, FriendshipStatus status) {
        try (Session session = sessionFactory.openSession()) {
            Query<Friendship> query = session.createQuery(
                    "from Friendship f " +
                            "join fetch f.sender " +
                            "join fetch f.receiver " +
                            "where f.receiver = :receiver and f.status = :status",
                    Friendship.class
            );
            query.setParameter("receiver", receiver);
            query.setParameter("status", status);
            return query.getResultList();
        }
    }

    @Override
    public List<Friendship> findAcceptedFriendships(User user) {
        try (Session session = sessionFactory.openSession()) {
            Query<Friendship> query = session.createQuery(
                    "from Friendship f " +
                            "join fetch f.sender " +
                            "join fetch f.receiver " +
                            "where (f.sender = :user or f.receiver = :user) and f.status = :status",
                    Friendship.class
            );
            query.setParameter("user", user);
            query.setParameter("status", FriendshipStatus.ACCEPTED);
            return query.getResultList();
        }
    }

    @Override
    public List<Friendship> findPendingRequestsReceived(User user) {
        return findByReceiverAndStatus(user, FriendshipStatus.PENDING);
    }

    @Override
    public List<Friendship> findPendingRequestsSent(User user) {
        return findBySenderAndStatus(user, FriendshipStatus.PENDING);
    }

    @Override
    public boolean areFriends(User user1, User user2) {
        try (Session session = sessionFactory.openSession()) {
            Query<Long> query = session.createQuery(
                    "select count(f) from Friendship f where " +
                            "((f.sender = :user1 and f.receiver = :user2) or " +
                            "(f.sender = :user2 and f.receiver = :user1)) and f.status = :status",
                    Long.class
            );
            query.setParameter("user1", user1);
            query.setParameter("user2", user2);
            query.setParameter("status", FriendshipStatus.ACCEPTED);
            Long count = query.uniqueResult();
            return count != null && count > 0;
        }
    }
}