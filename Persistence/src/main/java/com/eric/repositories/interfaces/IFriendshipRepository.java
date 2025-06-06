package com.eric.repositories.interfaces;

import com.eric.Friendship;
import com.eric.FriendshipStatus;
import com.eric.User;
import java.util.List;
import java.util.Optional;

public interface IFriendshipRepository extends IRepository<Long, Friendship> {
    Optional<Friendship> findBySenderAndReceiver(User sender, User receiver);
    List<Friendship> findBySenderAndStatus(User sender, FriendshipStatus status);
    List<Friendship> findByReceiverAndStatus(User receiver, FriendshipStatus status);
    List<Friendship> findAcceptedFriendships(User user);
    List<Friendship> findPendingRequestsReceived(User user);
    List<Friendship> findPendingRequestsSent(User user);
    boolean areFriends(User user1, User user2);
}