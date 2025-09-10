package com.epam.edp.demo.service;

import com.epam.edp.demo.model.UserProfile;

import java.util.List;
import java.util.Optional;

public interface UserService {
    void saveUser(UserProfile user);
    Optional<UserProfile> getUserById(String userId);
    Optional<UserProfile> getUserByEmail(String email);
    List<UserProfile> getAllCoaches();
    void deleteUser(String userId);
    List<UserProfile> getAllUsers();
    void updateUser(UserProfile user);
}