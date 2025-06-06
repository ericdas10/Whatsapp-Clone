package com.eric.repositories.interfaces;

import com.eric.User;
import java.util.List;
import java.util.Optional;

public interface IUserRepository extends IRepository<Long, User> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    List<User> findByUsernameContaining(String username);
    List<User> findOnlineUsers();
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}