package com.flipkart.SuperCoins.service;

import com.flipkart.SuperCoins.exception.AuthException;
import com.flipkart.SuperCoins.exception.UserNotFoundException;
import com.flipkart.SuperCoins.model.Tier;
import com.flipkart.SuperCoins.model.User;
import com.flipkart.SuperCoins.repository.UserRepository;

import java.util.List;

public class AuthService {

    private final UserRepository userRepository;
    private User currentUser;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void preloadUsers(List<User> users) {
        for (User user : users) {
            userRepository.save(user);
        }
    }

    public void login(String userId) {
        if (currentUser != null) {
            throw new AuthException("Another user already logged in");
        }

        User user = userRepository.find(userId);

        if (user == null) {
            throw new UserNotFoundException("User not found");
        }

        currentUser = user;
    }

    public void logout() {
        if (currentUser == null) {
            throw new AuthException("No user logged in");
        }

        currentUser = null;
    }

    public User getCurrentUser() {
        if (currentUser == null) {
            throw new AuthException("No user logged in");
        }
        return currentUser;
    }
}