package com.fitness.service;

import com.fitness.exception.FitnessException;
import com.fitness.model.User;
import com.fitness.model.UserTier;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.UUID;

public class UserService {
    private final Map<String, User> users = new ConcurrentHashMap<>();
    private final Map<String, User> usersByEmail = new ConcurrentHashMap<>();
    
    public User register(String email, String password, String name, UserTier tier) throws FitnessException {
        if (usersByEmail.containsKey(email)) {
            throw new FitnessException("User with email " + email + " already exists");
        }
        
        String userId = generateUserId();
        User user = new User(userId, email, password, name, tier);
        
        users.put(userId, user);
        usersByEmail.put(email, user);
        
        return user;
    }
    
    public User login(String email, String password) throws FitnessException {
        User user = usersByEmail.get(email);
        if (user == null) {
            throw new FitnessException("User not found");
        }
        
        if (!user.getPassword().equals(password)) {
            throw new FitnessException("Invalid password");
        }
        
        return user;
    }
    
    public User getUserById(String userId) throws FitnessException {
        User user = users.get(userId);
        if (user == null) {
            throw new FitnessException("User not found");
        }
        return user;
    }
    
    public User getUserByEmail(String email) throws FitnessException {
        User user = usersByEmail.get(email);
        if (user == null) {
            throw new FitnessException("User not found");
        }
        return user;
    }
    
    public boolean userExists(String userId) {
        return users.containsKey(userId);
    }
    
    public boolean emailExists(String email) {
        return usersByEmail.containsKey(email);
    }
    
    private String generateUserId() {
        return "USER_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}