package com.eric.services.impl;

import com.eric.services.interfaces.IMessageService;
import com.eric.dto.MessageDTO;
import com.eric.Message;
import com.eric.MessageType;
import com.eric.User;
import com.eric.ChatGroup;
import com.eric.repositories.interfaces.IMessageRepository;
import com.eric.repositories.interfaces.IUserRepository;
import com.eric.repositories.interfaces.IChatGroupRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class MessageService implements IMessageService {

    @Autowired
    private IMessageRepository messageRepository;

    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private IChatGroupRepository chatGroupRepository;

    @Override
    public MessageDTO sendPrivateMessage(
            Long senderId,
            Long receiverId,
            String content,
            String fileUrl,
            String fileName,
            Long fileSize,
            MessageType messageType
    ) {
        Optional<User> sender = userRepository.findOne(senderId);
        Optional<User> receiver = userRepository.findOne(receiverId);
        if (sender.isEmpty() || receiver.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        Message message = new Message(sender.get(), receiver.get(), content);
        message.setFileUrl(fileUrl);
        message.setFileName(fileName);
        message.setFileSize(fileSize);
        message.setMessageType(messageType != null ? messageType : MessageType.TEXT);

        Optional<Message> saved = messageRepository.save(message);
        if (saved.isPresent()) return convertToDTO(saved.get());
        throw new RuntimeException("Failed to send message");
    }



    @Override
    public MessageDTO sendGroupMessage(Long senderId, Long groupId, String content) {
        Optional<User> sender = userRepository.findOne(senderId);
        Optional<ChatGroup> group = chatGroupRepository.findOne(groupId);

        if (sender.isEmpty() || group.isEmpty()) {
            throw new RuntimeException("Sender or group not found");
        }

        Message message = new Message(sender.get(), group.get(), content);
        Optional<Message> savedMessage = messageRepository.save(message);

        if (savedMessage.isPresent()) {
            return convertToDTO(savedMessage.get());
        }
        throw new RuntimeException("Failed to send group message");
    }

    @Override
    public MessageDTO sendFileMessage(Long senderId, Long receiverId, String fileUrl, String fileName, Long fileSize, MessageType messageType) {
        Optional<User> sender = userRepository.findOne(senderId);
        Optional<User> receiver = userRepository.findOne(receiverId);

        if (sender.isEmpty() || receiver.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        Message message = new Message(sender.get(), receiver.get(), "");
        message.setMessageType(messageType);
        message.setFileUrl(fileUrl);
        message.setFileName(fileName);
        message.setFileSize(fileSize);

        Optional<Message> savedMessage = messageRepository.save(message);

        if (savedMessage.isPresent()) {
            return convertToDTO(savedMessage.get());
        }
        throw new RuntimeException("Failed to send file message");
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageDTO> getPrivateMessages(Long userId1, Long userId2) {
        Optional<User> user1 = userRepository.findOne(userId1);
        Optional<User> user2 = userRepository.findOne(userId2);

        if (user1.isEmpty() || user2.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        return messageRepository.findPrivateMessagesBetweenUsers(user1.get(), user2.get())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageDTO> getGroupMessages(Long groupId) {
        Optional<ChatGroup> group = chatGroupRepository.findOne(groupId);
        if (group.isEmpty()) {
            throw new RuntimeException("Group not found");
        }

        return messageRepository.findGroupMessages(group.get())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageDTO> getUnreadMessages(Long userId) {
        Optional<User> user = userRepository.findOne(userId);
        if (user.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        return messageRepository.findUnreadMessages(user.get())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Optional<MessageDTO> markMessageAsRead(Long messageId) {
        // 1) Find the message to learn who the receiver is
        var opt = messageRepository.findOne(messageId);
        if (opt.isEmpty()) return Optional.empty();

        var msg = opt.get();
        // Only private messages have a receiver; skip otherwise
        if (msg.getReceiver() == null) return Optional.empty();

        // 2) Update by ID (safe, single-row UPDATE)
        int updated = messageRepository.markPrivateAsRead(messageId, msg.getReceiver().getId());
        if (updated == 0) return Optional.empty();

        // 3) Return a tiny DTO WITHOUT touching lazy associations
        MessageDTO dto = new MessageDTO();
        dto.setId(messageId);
        dto.setIsRead(true);
        dto.setReadAt(java.time.LocalDateTime.now());
        return Optional.of(dto);
    }


    @Override
    public void deleteMessage(Long messageId) {
        Optional<Message> message = messageRepository.findOne(messageId);
        if (message.isPresent()) {
            Message m = message.get();
            m.setIsDeleted(true);
            messageRepository.update(messageId, m);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadMessageCount(Long userId) {
        Optional<User> user = userRepository.findOne(userId);
        if (user.isEmpty()) {
            return 0;
        }

        return messageRepository.countUnreadMessages(user.get());
    }

    @Transactional(readOnly = true)
    public List<MessageDTO> getRecentPrivateMessages(Long u1, Long u2, int limit) {
        return messageRepository.findRecentPrivate(u1, u2, limit).stream()
                .map(m -> new MessageDTO(
                        m.getId(),
                        m.getSender().getId(),
                        m.getSender().getUsername(),
                        m.getContent(),
                        m.getFileUrl(),
                        m.getFileName(),
                        m.getFileSize(),
                        m.getMessageType(),
                        m.getSentAt(),
                        m.getIsRead(),
                        m.getReadAt()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MessageDTO> getRecentGroupMessages(Long gid, int limit) {
        return messageRepository.findRecentGroup(gid, limit).stream()
                .map(m -> new MessageDTO(
                        m.getId(),
                        m.getSender().getId(),
                        m.getSender().getUsername(),
                        m.getContent(),
                        m.getFileUrl(),
                        m.getFileName(),
                        m.getFileSize(),
                        m.getMessageType(),
                        m.getSentAt(),
                        m.getIsRead(),
                        m.getReadAt()
                ))
                .toList();
    }



    private MessageDTO convertToDTO(Message message) {
        MessageDTO dto = new MessageDTO();
        dto.setId(message.getId());
        dto.setSenderId(message.getSender().getId());
        dto.setSenderUsername(message.getSender().getUsername());

        if (message.getReceiver() != null) {
            dto.setReceiverId(message.getReceiver().getId());
            dto.setReceiverUsername(message.getReceiver().getUsername());
        }

        if (message.getGroup() != null) {
            dto.setGroupId(message.getGroup().getId());
            dto.setGroupName(message.getGroup().getName());
        }

        dto.setContent(message.getContent());
        dto.setMessageType(message.getMessageType());
        dto.setFileUrl(message.getFileUrl());
        dto.setFileName(message.getFileName());
        dto.setFileSize(message.getFileSize());
        dto.setSentAt(message.getSentAt());
        dto.setIsRead(message.getIsRead());
        dto.setReadAt(message.getReadAt());
        return dto;
    }
}
