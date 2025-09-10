package com.epam.edp.demo.repository.impl;

import com.epam.edp.demo.enums.Role;
import com.epam.edp.demo.model.UserProfile;
import com.epam.edp.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;

import java.util.List;

@Repository
public class UserRepositoryImpl implements UserRepository {

    private final DynamoDbTable<UserProfile> userTable;

    @Autowired
    public UserRepositoryImpl(DynamoDbTable<UserProfile> userTable) {
        this.userTable = userTable;
    }


    public void save(UserProfile user) {
        userTable.putItem(user);
    }

    public UserProfile getUserById(String userId) {
        Key key = Key.builder().partitionValue(userId).build();
        return this.userTable.getItem(key);
    }

    public UserProfile getUserByEmail(String email) {
        return this.userTable.scan().items()
                .stream()
                .filter((user) -> user.getEmail().equalsIgnoreCase(email))
                .findFirst().orElse(null);
    }

    public List<UserProfile> getAllCoaches() {
        return this.userTable.scan().items()
                .stream()
                .filter((user) -> user.getRole().equals(Role.COACH))
                .toList();
    }

    public void deleteUser(String userId) {
        this.userTable.deleteItem(
                Key.builder()
                        .partitionValue(userId)
                        .build()
        );
    }

    public List<UserProfile> getAllUsers() {
        return this.userTable.scan().items()
                .stream()
                .filter((user) -> user.getRole().equals(Role.USER))
                .toList();
    }

    public void updateUser(UserProfile user) {
        this.userTable.updateItem(user);
    }
}