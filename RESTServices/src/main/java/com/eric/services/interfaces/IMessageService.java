package com.eric.services.interfaces;

import com.eric.dto.MessageDTO;
import com.eric.MessageType;
import java.util.List;
import java.util.Optional;

public interface IMessageService {
//    MessageDTO sendPrivateMessage(Long senderId, Long receiverId, String content);
    MessageDTO sendPrivateMessage(
            Long senderId,
            Long receiverId,
            String content,
            String fileUrl,
            String fileName,
            Long fileSize,
            MessageType messageType
    );
    MessageDTO sendGroupMessage(Long senderId, Long groupId, String content);
    MessageDTO sendFileMessage(Long senderId, Long receiverId, String fileUrl, String fileName, Long fileSize, MessageType messageType);
    List<MessageDTO> getPrivateMessages(Long userId1, Long userId2);
    List<MessageDTO> getGroupMessages(Long groupId);
    List<MessageDTO> getUnreadMessages(Long userId);
    Optional<MessageDTO> markMessageAsRead(Long messageId);
    void deleteMessage(Long messageId);
    long getUnreadMessageCount(Long userId);
    List<MessageDTO> getRecentPrivateMessages(Long userId1, Long userId2, int limit);
    List<MessageDTO> getRecentGroupMessages(Long groupId, int limit);
}