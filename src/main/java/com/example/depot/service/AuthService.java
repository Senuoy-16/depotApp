package com.example.depot.service;

import com.example.depot.dao.UserDao;
import com.example.depot.model.User;
import com.example.depot.util.PasswordHasher;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class AuthService {

    @Inject UserDao userDao;

    public void register(User u, String rawPassword) {
        if (userDao.emailExists(u.getEmail()))
            throw new IllegalArgumentException("Email already in use");
        u.setPassword(PasswordHasher.hash(rawPassword));
        userDao.save(u);
    }

    public User authenticate(String email, String rawPassword) {
        User user = userDao.findByEmail(email);
        if (user != null && PasswordHasher.verify(rawPassword, user.getPassword())) {
            return user;
        }
        return null;
    }
}