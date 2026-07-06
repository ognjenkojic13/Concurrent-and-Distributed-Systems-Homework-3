package app;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Ova klasa upravlja lokalnim follow/pending/visibility stanjima jednog čvora.
 */
public class FollowerState {

    private static final Set<Integer> following = Collections.synchronizedSet(new HashSet<>());

    private static final Set<Integer> pendingRequests = Collections.synchronizedSet(new HashSet<>());

    private static final Set<Integer> acceptedFollowers = Collections.synchronizedSet(new HashSet<>());

    private static boolean publicVisibility = false;

    public static void requestFollow(int targetPort) {
        following.add(targetPort);
    }

    public static Set<Integer> getFollowing() {
        return new HashSet<>(following);
    }

    public static void receiveFollowRequest(int requesterPort) {
        pendingRequests.add(requesterPort);
    }

    public static Set<Integer> getPendingRequests() {
        return new HashSet<>(pendingRequests);
    }

    public static void acceptRequest(int requesterPort) {
        if (pendingRequests.remove(requesterPort)) {
            acceptedFollowers.add(requesterPort);
        }
    }

    public static Set<Integer> getAcceptedFollowers() {
        return new HashSet<>(acceptedFollowers);
    }

    public static void setVisibility(boolean isPublic) {
        publicVisibility = isPublic;
    }

    public static boolean isPublic() {
        return publicVisibility;
    }

    public static boolean canAccess(int port) {
        return publicVisibility || acceptedFollowers.contains(port);
    }

    public static boolean isPending(int port) {
        return pendingRequests.contains(port);
    }

    public static boolean isAccepted(int port) {
        return acceptedFollowers.contains(port);
    }

    public static boolean isFollowing(int port) {
        return following.contains(port);
    }

    public static void removeFollowing(int port) {
        following.remove(port);
    }

    public static void removeAcceptedFollower(int port) {
        acceptedFollowers.remove(port);
    }

    public static void removePendingRequest(int port) {
        pendingRequests.remove(port);
    }

    public static void clearAll() {
        following.clear();
        pendingRequests.clear();
        acceptedFollowers.clear();
    }

    public static Set<Integer> getAllFollowers() {
        Set<Integer> all = new HashSet<>(pendingRequests);
        all.addAll(acceptedFollowers);
        return all;
    }
}