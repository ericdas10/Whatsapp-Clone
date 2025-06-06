package com.eric.services.impl;

import com.eric.services.interfaces.IFriendshipService;
import com.eric.dto.FriendshipDTO;
import com.eric.Friendship;
import com.eric.FriendshipStatus;
import com.eric.User;
import com.eric.repositories.interfaces.IFriendshipRepository;
import com.eric.repositories.interfaces.IUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class FriendshipService implements IFriendshipService {

    @Autowired
    private IFriendshipRepository friendshipRepository;

    @Autowired
    private IUserRepository userRepository;

    @Override
    public FriendshipDTO sendFriendRequest(Long senderId, Long receiverId) {
        if (senderId.equals(receiverId)) {
            throw new RuntimeException("Cannot send friend request to yourself");
        }

        Optional<User> sender = userRepository.findOne(senderId);
        Optional<User> receiver = userRepository.findOne(receiverId);

        if (sender.isEmpty() || receiver.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        // Check if friendship already exists
        Optional<Friendship> existingFriendship = friendshipRepository.findBySenderAndReceiver(sender.get(), receiver.get());
        if (existingFriendship.isPresent()) {
            throw new RuntimeException("Friend request already exists");
        }

        Friendship friendship = new Friendship(sender.get(), receiver.get());
        Optional<Friendship> savedFriendship = friendshipRepository.save(friendship);

        if (savedFriendship.isPresent()) {
            return convertToDTO(savedFriendship.get());
        }
        throw new RuntimeException("Failed to send friend request");
    }

    @Override
    public FriendshipDTO acceptFriendRequest(Long friendshipId) {
        Optional<Friendship> friendship = friendshipRepository.findOne(friendshipId);
        if (friendship.isEmpty()) {
            throw new RuntimeException("Friend request not found");
        }

        Friendship f = friendship.get();
        if (f.getStatus() != FriendshipStatus.PENDING) {
            throw new RuntimeException("Friend request is not pending");
        }

        f.setStatus(FriendshipStatus.ACCEPTED);
        Optional<Friendship> updatedFriendship = friendshipRepository.update(friendshipId, f);

        if (updatedFriendship.isPresent()) {
            return convertToDTO(updatedFriendship.get());
        }
        throw new RuntimeException("Failed to accept friend request");
    }

    @Override
    public FriendshipDTO declineFriendRequest(Long friendshipId) {
        Optional<Friendship> friendship = friendshipRepository.findOne(friendshipId);
        if (friendship.isEmpty()) {
            throw new RuntimeException("Friend request not found");
        }

        Friendship f = friendship.get();
        f.setStatus(FriendshipStatus.DECLINED);
        Optional<Friendship> updatedFriendship = friendshipRepository.update(friendshipId, f);

        if (updatedFriendship.isPresent()) {
            return convertToDTO(updatedFriendship.get());
        }
        throw new RuntimeException("Failed to decline friend request");
    }

    @Override
    public void blockUser(Long senderId, Long receiverId) {
        Optional<User> sender = userRepository.findOne(senderId);
        Optional<User> receiver = userRepository.findOne(receiverId);

        if (sender.isEmpty() || receiver.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        Optional<Friendship> existingFriendship = friendshipRepository.findBySenderAndReceiver(sender.get(), receiver.get());

        if (existingFriendship.isPresent()) {
            Friendship f = existingFriendship.get();
            f.setStatus(FriendshipStatus.BLOCKED);
            friendshipRepository.update(f.getId(), f);
        } else {
            Friendship friendship = new Friendship(sender.get(), receiver.get());
            friendship.setStatus(FriendshipStatus.BLOCKED);
            friendshipRepository.save(friendship);
        }
    }

    @Override
    public void unblockUser(Long senderId, Long receiverId) {
        Optional<User> sender = userRepository.findOne(senderId);
        Optional<User> receiver = userRepository.findOne(receiverId);

        if (sender.isEmpty() || receiver.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        Optional<Friendship> friendship = friendshipRepository.findBySenderAndReceiver(sender.get(), receiver.get());
        if (friendship.isPresent() && friendship.get().getStatus() == FriendshipStatus.BLOCKED) {
            friendshipRepository.delete(friendship.get().getId());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<FriendshipDTO> getFriends(Long userId) {
        Optional<User> user = userRepository.findOne(userId);
        if (user.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        return friendshipRepository.findAcceptedFriendships(user.get())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<FriendshipDTO> getPendingRequestsReceived(Long userId) {
        Optional<User> user = userRepository.findOne(userId);
        if (user.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        return friendshipRepository.findPendingRequestsReceived(user.get())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<FriendshipDTO> getPendingRequestsSent(Long userId) {
        Optional<User> user = userRepository.findOne(userId);
        if (user.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        return friendshipRepository.findPendingRequestsSent(user.get())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FriendshipDTO> getFriendship(Long senderId, Long receiverId) {
        Optional<User> sender = userRepository.findOne(senderId);
        Optional<User> receiver = userRepository.findOne(receiverId);

        if (sender.isEmpty() || receiver.isEmpty()) {
            return Optional.empty();
        }

        return friendshipRepository.findBySenderAndReceiver(sender.get(), receiver.get())
                .map(this::convertToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean areFriends(Long userId1, Long userId2) {
        Optional<User> user1 = userRepository.findOne(userId1);
        Optional<User> user2 = userRepository.findOne(userId2);

        if (user1.isEmpty() || user2.isEmpty()) {
            return false;
        }

        return friendshipRepository.areFriends(user1.get(), user2.get());
    }

    @Override
    public void removeFriendship(Long friendshipId) {
        friendshipRepository.delete(friendshipId);
    }

    private FriendshipDTO convertToDTO(Friendship friendship) {
        FriendshipDTO dto = new FriendshipDTO();
        dto.setId(friendship.getId());
        dto.setSenderId(friendship.getSender().getId());
        dto.setSenderUsername(friendship.getSender().getUsername());
        dto.setReceiverId(friendship.getReceiver().getId());
        dto.setReceiverUsername(friendship.getReceiver().getUsername());
        dto.setStatus(friendship.getStatus());
        dto.setCreatedAt(friendship.getCreatedAt());
        dto.setUpdatedAt(friendship.getUpdatedAt());
        return dto;
    }
}