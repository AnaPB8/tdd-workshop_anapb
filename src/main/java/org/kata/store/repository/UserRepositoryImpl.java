package org.kata.store.repository;

import java.util.HashMap;
import java.util.Map;

import org.kata.store.domain.User;

public class UserRepositoryImpl implements UserRepository {

    private Map<Long, User> users = new HashMap<>();

    @Override
    public void save(User user) {
        users.put(user.getId(), user);
    }

    @Override
    public boolean existsById(Long userId) {
        return users.containsKey(userId);
    }

}
