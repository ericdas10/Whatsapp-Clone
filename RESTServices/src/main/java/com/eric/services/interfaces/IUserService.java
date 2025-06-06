package com.eric.services.interfaces;

import com.eric.dto.UserDTO;
import java.util.List;
import java.util.Optional;

public interface IUserService {
    UserDTO createUser(UserDTO userDTO);
    Optional<UserDTO> getUserById(Long id);
    Optional<UserDTO> getUserByUsername(String username);
    Optional<UserDTO> getUserByEmail(String email);
    List<UserDTO> searchUsers(String query);
    List<UserDTO> getOnlineUsers();
    UserDTO updateUser(Long id, UserDTO userDTO);
    void deleteUser(Long id);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    void setUserOnlineStatus(Long userId, boolean isOnline);
}