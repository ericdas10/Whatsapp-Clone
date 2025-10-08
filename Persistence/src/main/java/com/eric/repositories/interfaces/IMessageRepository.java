package com.eric.repositories.interfaces;

import com.eric.Message;
import com.eric.User;
import com.eric.ChatGroup;
import com.eric.MessageType;
import java.time.LocalDateTime;
import java.util.List;


public interface IMessageRepository extends IRepository<Long, Message> {

    List<Message> findPrivateMessagesBetweenUsers(User user1, User user2);
    List<Message> findGroupMessages(ChatGroup group);
    List<Message> findUnreadMessages(User receiver);
    List<Message> findMessagesBySender(User sender);
    List<Message> findMessagesByType(MessageType type);
    List<Message> findMessagesAfterDate(LocalDateTime date);
    List<Message> findRecentPrivateMessages(User user1, User user2, int limit);
    List<Message> findRecentGroupMessages(ChatGroup group, int limit);
    long countUnreadMessages(User receiver);
    List<Message> findRecentPrivate(Long u1, Long u2, int limit);
    List<Message> findRecentGroup(Long gid, int limit);
    void markAsRead(Long messageId, Long userId);
    int markPrivateAsRead(Long messageId, Long receiverId);
    int markPrivateThreadAsRead(Long receiverId, Long otherUserId);
}