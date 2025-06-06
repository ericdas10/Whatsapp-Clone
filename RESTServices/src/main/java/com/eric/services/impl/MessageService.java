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
    public MessageDTO sendPrivateMessage(Long senderId, Long receiverId, String content) {
        Optional<User> sender = userRepository.findOne(senderId);
        Optional<User> receiver = userRepository.findOne(receiverId);

        if (sender.isEmpty() || receiver.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        Message message = new Message(sender.get(), receiver.get(), content);
        Optional<Message> savedMessage = messageRepository.save(message);

        if (savedMessage.isPresent()) {
            return convertToDTO(savedMessage.get());
        }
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
    public Optional<MessageDTO> markMessageAsRead(Long messageId) {
        Optional<Message> message = messageRepository.findOne(messageId);
        if (message.isPresent()) {
            Message m = message.get();
            m.setIsRead(true);
            Optional<Message> updatedMessage = messageRepository.update(messageId, m);
            return updatedMessage.map(this::convertToDTO);
        }
        return Optional.empty();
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

    @Override
    @Transactional(readOnly = true)
    public List<MessageDTO> getRecentPrivateMessages(Long userId1, Long userId2, int limit) {
        Optional<User> user1 = userRepository.findOne(userId1);
        Optional<User> user2 = userRepository.findOne(userId2);

        if (user1.isEmpty() || user2.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        return messageRepository.findRecentPrivateMessages(user1.get(), user2.get(), limit)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageDTO> getRecentGroupMessages(Long groupId, int limit) {
        Optional<ChatGroup> group = chatGroupRepository.findOne(groupId);
        if (group.isEmpty()) {
            throw new RuntimeException("Group not found");
        }

        return messageRepository.findRecentGroupMessages(group.get(), limit)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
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