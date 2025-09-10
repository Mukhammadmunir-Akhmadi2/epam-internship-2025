package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.model.UserProfile;
import com.epam.edp.demo.repository.impl.UserRepositoryImpl;
import com.epam.edp.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepositoryImpl userRepository;

    @Autowired
    public UserServiceImpl(UserRepositoryImpl userRepository) {
        this.userRepository = userRepository;
    }

    public void saveUser(UserProfile user) {
        if (user.getUserId() == null || user.getUserId().isEmpty()) {
            user.setUserId(UUID.randomUUID().toString());
        }
        userRepository.save(user);
    }

    public Optional<UserProfile> getUserById(String userId) {
        return Optional.ofNullable(userRepository.getUserById(userId));
    }

    public Optional<UserProfile> getUserByEmail(String email) {
        return Optional.ofNullable(userRepository.getUserByEmail(email));
    }

    public List<UserProfile> getAllCoaches() {
        return userRepository.getAllCoaches();
    }

    public void deleteUser(String userId) {
        userRepository.deleteUser(userId);
    }

    public List<UserProfile> getAllUsers() {
        return userRepository.getAllUsers();
    }

    public void updateUser(UserProfile user) {
        userRepository.updateUser(user);
    }

}