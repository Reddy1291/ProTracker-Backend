package com.klef.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.klef.repository.UserRepository;
import com.klef.model.User;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository repo;

    public List<User> getAllUsers() {
        return repo.findAll();
    }

    public Optional<User> getUserById(Long id) {
        return repo.findById(id);
    }

    public Optional<User> getUserByEmail(String email) {
        return repo.findByEmail(email);
    }

    public User saveUser(User user) {
        return repo.save(user);
    }

    public boolean existsByEmail(String email) {
        return repo.existsByEmail(email);
    }

    public User login(String email, String password) {
        Optional<User> userOpt = repo.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }

    public User signup(User user) {
        if (repo.existsByEmail(user.getEmail())) {
            return null;
        }
        return repo.save(user);
    }

    public void deleteUser(Long id) {
        repo.deleteById(id);
    }

    public boolean resetPassword(String email, String newPassword) {
        Optional<User> userOpt = repo.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setPassword(newPassword);
            repo.save(user);
            return true;
        }
        return false;
    }

    public User updateUser(Long id, User updatedUser) {
        return repo.findById(id).map(user -> {
            if (updatedUser.getName() != null) user.setName(updatedUser.getName());
            if (updatedUser.getEmail() != null) user.setEmail(updatedUser.getEmail());
            if (updatedUser.getDepartment() != null) user.setDepartment(updatedUser.getDepartment());
            if (updatedUser.getYear() != null) user.setYear(updatedUser.getYear());
            if (updatedUser.getAvatarURL() != null) user.setAvatarURL(updatedUser.getAvatarURL());
            if (updatedUser.getBio() != null) user.setBio(updatedUser.getBio());
            if (updatedUser.getPublicProfile() != null) user.setPublicProfile(updatedUser.getPublicProfile());
            return repo.save(user);
        }).orElse(null);
    }
}