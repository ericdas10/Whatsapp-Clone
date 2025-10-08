package com.eric.controllers;

import com.eric.services.interfaces.IMessageService;
import com.eric.dto.MessageDTO;
import com.eric.MessageType;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;

@RestController
@RequestMapping("/messages")
@CrossOrigin(origins = "*")
public class MessageController {

    @Autowired
    private IMessageService messageService;

    @PostMapping("/private")
    public ResponseEntity<MessageDTO> sendPrivateMessage(@Valid @RequestBody MessageDTO messageDTO) {
        try {
            final boolean hasFile = messageDTO.getFileUrl() != null && !messageDTO.getFileUrl().isBlank();

            MessageDTO message = hasFile
                    ? messageService.sendFileMessage(
                    messageDTO.getSenderId(),
                    messageDTO.getReceiverId(),
                    messageDTO.getFileUrl(),
                    messageDTO.getFileName(),
                    messageDTO.getFileSize(),
                    messageDTO.getMessageType() != null ? messageDTO.getMessageType() : MessageType.FILE
            )
                    : messageService.sendPrivateMessage(
                    messageDTO.getSenderId(),
                    messageDTO.getReceiverId(),
                    messageDTO.getContent(),
                    messageDTO.getFileUrl(),
                    messageDTO.getFileName(),
                    messageDTO.getFileSize(),
                    messageDTO.getMessageType() != null ? messageDTO.getMessageType() : MessageType.FILE
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(message);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }


    @PostMapping("/group")
    public ResponseEntity<MessageDTO> sendGroupMessage(@Valid @RequestBody MessageDTO messageDTO) {
        try {
            MessageDTO message = messageService.sendGroupMessage(
                    messageDTO.getSenderId(),
                    messageDTO.getGroupId(),
                    messageDTO.getContent()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(message);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/file")
    public ResponseEntity<MessageDTO> sendFileMessage(@Valid @RequestBody MessageDTO messageDTO) {
        try {
            MessageDTO message = messageService.sendFileMessage(
                    messageDTO.getSenderId(),
                    messageDTO.getReceiverId(),
                    messageDTO.getFileUrl(),
                    messageDTO.getFileName(),
                    messageDTO.getFileSize(),
                    messageDTO.getMessageType()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(message);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/private")
    public ResponseEntity<List<MessageDTO>> getPrivateMessages(
            @RequestParam Long userId1,
            @RequestParam Long userId2) {
        List<MessageDTO> messages = messageService.getPrivateMessages(userId1, userId2);
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/group/{groupId}")
    public ResponseEntity<List<MessageDTO>> getGroupMessages(@PathVariable Long groupId) {
        List<MessageDTO> messages = messageService.getGroupMessages(groupId);
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/unread/{userId}")
    public ResponseEntity<List<MessageDTO>> getUnreadMessages(@PathVariable Long userId) {
        List<MessageDTO> messages = messageService.getUnreadMessages(userId);
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/unread/{userId}/count")
    public ResponseEntity<Long> getUnreadMessageCount(@PathVariable Long userId) {
        long count = messageService.getUnreadMessageCount(userId);
        return ResponseEntity.ok(count);
    }

    @PutMapping("/{messageId}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long messageId) {
        var result = messageService.markMessageAsRead(messageId);
        return result.isPresent()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{messageId}")
    public ResponseEntity<Void> deleteMessage(@PathVariable Long messageId) {
        messageService.deleteMessage(messageId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/private/recent")
    public ResponseEntity<List<MessageDTO>> getRecentPrivateMessages(
            @RequestParam Long userId1,
            @RequestParam Long userId2,
            @RequestParam(defaultValue = "50") int limit) {
        List<MessageDTO> messages = messageService.getRecentPrivateMessages(userId1, userId2, limit);
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/group/{groupId}/recent")
    public ResponseEntity<List<MessageDTO>> getRecentGroupMessages(
            @PathVariable Long groupId,
            @RequestParam(defaultValue = "50") int limit) {
        List<MessageDTO> messages = messageService.getRecentGroupMessages(groupId, limit);
        return ResponseEntity.ok(messages);
    }

    @PostMapping(path = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> upload(@RequestPart("file") MultipartFile file) {
        try {
            // 1) Make sure upload folder exists
            Path uploadDir = Paths.get("uploads");
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            // 2) Generate unique filename and save
            String original = Objects.requireNonNull(file.getOriginalFilename());
            String ext = original.contains(".") ? original.substring(original.lastIndexOf(".")) : "";
            String name = UUID.randomUUID() + ext;
            Path target = uploadDir.resolve(name);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            // 3) Build URL (you'll expose this folder below)
            String url = "/uploads/" + name;

            return Map.of(
                    "url", url,
                    "name", original,
                    "size", file.getSize(),
                    "contentType", file.getContentType()
            );
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file", e);
        }
    }

}