package com.eric.services.impl;

import com.eric.services.interfaces.IUserService;
import com.eric.dto.UserDTO;
import com.eric.User;
import com.eric.repositories.interfaces.IUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService implements IUserService {

    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserDTO createUser(UserDTO userDTO) {
        if (existsByUsername(userDTO.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (existsByEmail(userDTO.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setUsername(userDTO.getUsername());
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        user.setEmail(userDTO.getEmail());
        user.setFirstName(userDTO.getFirstName());
        user.setLastName(userDTO.getLastName());
        user.setProfilePictureUrl(userDTO.getProfilePictureUrl());

        Optional<User> savedUser = userRepository.save(user);
        if (savedUser.isPresent()) {
            return convertToDTO(savedUser.get());
        }
        throw new RuntimeException("Failed to create user");
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserDTO> getUserById(Long id) {
        return userRepository.findOne(id).map(this::convertToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserDTO> getUserByUsername(String username) {
        return userRepository.findByUsername(username).map(this::convertToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserDTO> getUserByEmail(String email) {
        return userRepository.findByEmail(email).map(this::convertToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> searchUsers(String query) {
        return userRepository.findByUsernameContaining(query)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> getOnlineUsers() {
        return userRepository.findOnlineUsers()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

//    @Override
//    @Transactional
//    public UserDTO updateUser(Long id, UserDTO userDTO) {
//        Optional<User> existingUser = userRepository.findOne(id);
//        if (existingUser.isPresent()) {
//            User user = existingUser.get();
//            if (userDTO.getFirstName() != null) user.setFirstName(userDTO.getFirstName());
//            if (userDTO.getLastName() != null) user.setLastName(userDTO.getLastName());
//            if (userDTO.getProfilePictureUrl() != null) user.setProfilePictureUrl(userDTO.getProfilePictureUrl());
//            if (userDTO.getPassword() != null) user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
//
//            Optional<User> updatedUser = userRepository.update(id, user);
//            if (updatedUser.isPresent()) {
//                return convertToDTO(updatedUser.get());
//            }
//        }
//        throw new RuntimeException("User not found");
//    }
    @Override
    @Transactional   // <--- IMPORTANT: ensures dirty checking + flush
    public UserDTO updateUser(Long id, UserDTO changes) {
        var user = userRepository.findOne(id)
                .orElseThrow(() -> new IllegalArgumentException("User " + id + " not found"));

        if (hasText(changes.getUsername())) user.setUsername(changes.getUsername().trim());
        if (hasText(changes.getEmail())) user.setEmail(changes.getEmail().trim());
        if (hasText(changes.getFirstName())) user.setFirstName(changes.getFirstName().trim());
        if (hasText(changes.getLastName())) user.setLastName(changes.getLastName().trim());
        if (hasText(changes.getProfilePictureUrl())) user.setProfilePictureUrl(changes.getProfilePictureUrl().trim());
        // …any other mutable fields

        // For Spring Data JPA this is optional (dirty checking), but harmless:
        userRepository.update(id, user);
        return toDto(user);
    }

    private static boolean hasText(String s) { return s != null && !s.trim().isEmpty(); }

    private UserDTO toDto(User u) {
        var dto = new UserDTO();
        dto.setId(u.getId());
        dto.setUsername(u.getUsername());
        dto.setEmail(u.getEmail());
        dto.setFirstName(u.getFirstName());
        dto.setLastName(u.getLastName());
        dto.setProfilePictureUrl(u.getProfilePictureUrl());
        return dto;
    }

    @Override
    public void deleteUser(Long id) {
        userRepository.delete(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public void setUserOnlineStatus(Long userId, boolean isOnline) {
        Optional<User> user = userRepository.findOne(userId);
        if (user.isPresent()) {
            User u = user.get();
            u.setIsOnline(isOnline);
            if (!isOnline) {
                u.setLastSeen(LocalDateTime.now());
            }
            userRepository.update(userId, u);
        }
    }

    private UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setProfilePictureUrl(user.getProfilePictureUrl());
        dto.setIsOnline(user.getIsOnline());
        dto.setLastSeen(user.getLastSeen());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }
}