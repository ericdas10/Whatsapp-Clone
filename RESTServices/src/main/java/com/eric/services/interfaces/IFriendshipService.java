package com.eric.services.interfaces;

import com.eric.dto.FriendshipDTO;
import com.eric.FriendshipStatus;
import java.util.List;
import java.util.Optional;

public interface IFriendshipService {
    FriendshipDTO sendFriendRequest(Long senderId, Long receiverId);
    FriendshipDTO acceptFriendRequest(Long friendshipId);
    FriendshipDTO declineFriendRequest(Long friendshipId);
    void blockUser(Long senderId, Long receiverId);
    void unblockUser(Long senderId, Long receiverId);
    List<FriendshipDTO> getFriends(Long userId);
    List<FriendshipDTO> getPendingRequestsReceived(Long userId);
    List<FriendshipDTO> getPendingRequestsSent(Long userId);
    Optional<FriendshipDTO> getFriendship(Long senderId, Long receiverId);
    boolean areFriends(Long userId1, Long userId2);
    void removeFriendship(Long friendshipId);
}