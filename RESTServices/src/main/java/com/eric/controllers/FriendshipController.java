package com.eric.controllers;

import com.eric.services.interfaces.IFriendshipService;
import com.eric.dto.FriendshipDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/friendships")
public class FriendshipController {

    @Autowired
    private IFriendshipService friendshipService;

    @PostMapping("/request")
    public ResponseEntity<FriendshipDTO> sendFriendRequest(@Valid @RequestBody FriendshipDTO friendshipDTO) {
        System.out.println("🔵 [FriendshipController] Send friend request");
        System.out.println("🔵 Sender ID: " + friendshipDTO.getSenderId());
        System.out.println("🔵 Receiver ID: " + friendshipDTO.getReceiverId());

        try {
            FriendshipDTO friendship = friendshipService.sendFriendRequest(
                    friendshipDTO.getSenderId(),
                    friendshipDTO.getReceiverId()
            );
            System.out.println("✅ [FriendshipController] Friend request sent successfully");
            return ResponseEntity.status(HttpStatus.CREATED).body(friendship);
        } catch (RuntimeException e) {
            System.err.println("❌ [FriendshipController] Send friend request failed: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/accept")
    public ResponseEntity<FriendshipDTO> acceptFriendRequest(@PathVariable Long id) {
        System.out.println("🔵 [FriendshipController] Accept friend request: " + id);
        try {
            FriendshipDTO friendship = friendshipService.acceptFriendRequest(id);
            System.out.println("✅ [FriendshipController] Friend request accepted");
            return ResponseEntity.ok(friendship);
        } catch (RuntimeException e) {
            System.err.println("❌ [FriendshipController] Accept failed: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/decline")
    public ResponseEntity<FriendshipDTO> declineFriendRequest(@PathVariable Long id) {
        System.out.println("🔵 [FriendshipController] Decline friend request: " + id);
        try {
            FriendshipDTO friendship = friendshipService.declineFriendRequest(id);
            System.out.println("✅ [FriendshipController] Friend request declined");
            return ResponseEntity.ok(friendship);
        } catch (RuntimeException e) {
            System.err.println("❌ [FriendshipController] Decline failed: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/block")
    public ResponseEntity<Void> blockUser(@RequestParam Long senderId, @RequestParam Long receiverId) {
        System.out.println("🔵 [FriendshipController] Block user: " + senderId + " -> " + receiverId);
        try {
            friendshipService.blockUser(senderId, receiverId);
            System.out.println("✅ [FriendshipController] User blocked");
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            System.err.println("❌ [FriendshipController] Block failed: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/unblock")
    public ResponseEntity<Void> unblockUser(@RequestParam Long senderId, @RequestParam Long receiverId) {
        System.out.println("🔵 [FriendshipController] Unblock user: " + senderId + " -> " + receiverId);
        try {
            friendshipService.unblockUser(senderId, receiverId);
            System.out.println("✅ [FriendshipController] User unblocked");
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            System.err.println("❌ [FriendshipController] Unblock failed: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/user/{userId}/friends")
    public ResponseEntity<List<FriendshipDTO>> getFriends(@PathVariable Long userId) {
        System.out.println("🔵 [FriendshipController] Get friends for user: " + userId);
        try {
            List<FriendshipDTO> friends = friendshipService.getFriends(userId);
            System.out.println("✅ [FriendshipController] Found " + friends.size() + " friends");
            return ResponseEntity.ok(friends);
        } catch (RuntimeException e) {
            System.err.println("❌ [FriendshipController] Get friends failed: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/user/{userId}/requests/received")
    public ResponseEntity<List<FriendshipDTO>> getPendingRequestsReceived(@PathVariable Long userId) {
        System.out.println("🔵 [FriendshipController] Get pending requests received for user: " + userId);
        try {
            List<FriendshipDTO> requests = friendshipService.getPendingRequestsReceived(userId);
            System.out.println("✅ [FriendshipController] Found " + requests.size() + " pending requests received");
            return ResponseEntity.ok(requests);
        } catch (RuntimeException e) {
            System.err.println("❌ [FriendshipController] Get pending requests received failed: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/user/{userId}/requests/sent")
    public ResponseEntity<List<FriendshipDTO>> getPendingRequestsSent(@PathVariable Long userId) {
        System.out.println("🔵 [FriendshipController] Get pending requests sent for user: " + userId);
        try {
            List<FriendshipDTO> requests = friendshipService.getPendingRequestsSent(userId);
            System.out.println("✅ [FriendshipController] Found " + requests.size() + " pending requests sent");
            return ResponseEntity.ok(requests);
        } catch (RuntimeException e) {
            System.err.println("❌ [FriendshipController] Get pending requests sent failed: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/check")
    public ResponseEntity<Boolean> areFriends(@RequestParam Long userId1, @RequestParam Long userId2) {
        System.out.println("🔵 [FriendshipController] Check if users are friends: " + userId1 + " & " + userId2);
        try {
            boolean areFriends = friendshipService.areFriends(userId1, userId2);
            System.out.println("✅ [FriendshipController] Are friends: " + areFriends);
            return ResponseEntity.ok(areFriends);
        } catch (RuntimeException e) {
            System.err.println("❌ [FriendshipController] Check friends failed: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeFriendship(@PathVariable Long id) {
        System.out.println("🔵 [FriendshipController] Remove friendship: " + id);
        try {
            friendshipService.removeFriendship(id);
            System.out.println("✅ [FriendshipController] Friendship removed");
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            System.err.println("❌ [FriendshipController] Remove friendship failed: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Test endpoint pentru debugging
    @GetMapping("/test")
    public ResponseEntity<String> testEndpoint() {
        System.out.println("🟢 [FriendshipController] Test endpoint hit!");
        return ResponseEntity.ok("FriendshipController is working! 🚀");
    }
}