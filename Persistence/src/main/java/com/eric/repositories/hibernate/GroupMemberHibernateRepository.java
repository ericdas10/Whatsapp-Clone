package com.eric.repositories.hibernate;

import com.eric.repositories.interfaces.IGroupMemberRepository;
import com.eric.GroupMember;
import com.eric.ChatGroup;
import com.eric.User;
import com.eric.GroupRole;
import org.hibernate.Session;
import org.hibernate.query.Query;

import java.util.List;
import java.util.Optional;
import java.util.Properties;

public class GroupMemberHibernateRepository extends AbstractHibernateRepository<Long, GroupMember> implements IGroupMemberRepository {

    public GroupMemberHibernateRepository(Properties props) {
        super(props, GroupMember.class);
    }

    @Override
    public Optional<GroupMember> findByGroupAndUser(ChatGroup group, User user) {
        try (Session session = sessionFactory.openSession()) {
            Query<GroupMember> query = session.createQuery(
                    "from GroupMember where group = :group and user = :user",
                    GroupMember.class
            );
            query.setParameter("group", group);
            query.setParameter("user", user);
            GroupMember result = query.uniqueResult();
            return Optional.ofNullable(result);
        }
    }

    @Override
    public List<GroupMember> findByGroup(ChatGroup group) {
        try (Session session = sessionFactory.openSession()) {
            Query<GroupMember> query = session.createQuery(
                    "from GroupMember where group = :group order by joinedAt asc",
                    GroupMember.class
            );
            query.setParameter("group", group);
            return query.getResultList();
        }
    }

    @Override
    public List<GroupMember> findByUser(User user) {
        try (Session session = sessionFactory.openSession()) {
            Query<GroupMember> query = session.createQuery(
                    "from GroupMember where user = :user and isActive = true order by joinedAt desc",
                    GroupMember.class
            );
            query.setParameter("user", user);
            return query.getResultList();
        }
    }

    @Override
    public List<GroupMember> findByGroupAndRole(ChatGroup group, GroupRole role) {
        try (Session session = sessionFactory.openSession()) {
            Query<GroupMember> query = session.createQuery(
                    "from GroupMember where group = :group and role = :role and isActive = true order by joinedAt asc",
                    GroupMember.class
            );
            query.setParameter("group", group);
            query.setParameter("role", role);
            return query.getResultList();
        }
    }

    @Override
    public List<GroupMember> findActiveByGroup(ChatGroup group) {
        try (Session session = sessionFactory.openSession()) {
            Query<GroupMember> query = session.createQuery(
                    "from GroupMember where group = :group and isActive = true order by joinedAt asc",
                    GroupMember.class
            );
            query.setParameter("group", group);
            return query.getResultList();
        }
    }

    @Override
    public boolean isUserInGroup(User user, ChatGroup group) {
        try (Session session = sessionFactory.openSession()) {
            Query<Long> query = session.createQuery(
                    "select count(gm) from GroupMember gm where gm.user = :user and gm.group = :group and gm.isActive = true",
                    Long.class
            );
            query.setParameter("user", user);
            query.setParameter("group", group);
            Long count = query.uniqueResult();
            return count != null && count > 0;
        }
    }

    @Override
    public int countActiveMembers(ChatGroup group) {
        try (Session session = sessionFactory.openSession()) {
            Query<Long> query = session.createQuery(
                    "select count(gm) from GroupMember gm where gm.group = :group and gm.isActive = true",
                    Long.class
            );
            query.setParameter("group", group);
            Long count = query.uniqueResult();
            return count != null ? count.intValue() : 0;
        }
    }
}