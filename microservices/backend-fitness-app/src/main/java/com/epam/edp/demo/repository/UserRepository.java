package com.epam.edp.demo.repository;

import com.epam.edp.demo.model.UserProfile;

import java.util.List;

public interface UserRepository {
    void save(UserProfile newUser);
    List<UserProfile> getAllUsers();
    UserProfile getUserById(String userId);
    UserProfile getUserByEmail(String userEmail);
    void updateUser(UserProfile userProfile);
    List<UserProfile> getAllCoaches();
    void deleteUser(String userId);
}
