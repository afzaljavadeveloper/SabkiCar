package com.example.SabkiCar.user.service;

import com.example.SabkiCar.user.model.User;
import com.example.SabkiCar.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;


    /* ===== FIND USER ===== */
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findByPhone(String phone) {
        return userRepository.findByPhone(phone);
    }

    /* ===== REGISTER / SAVE ===== */
    public User register(User user) {
        if (user.getId() == null) {
            return userRepository.save(user);
        }
        return userRepository.save(user);
    }
    public User update(User user) {
        return userRepository.save(user);  // JPA will update because ID exists
    }


    /* ===== UPDATE PASSWORD ===== */
    public void updatePassword(User user, String rawPassword) {
        user.setPassword(rawPassword);
        userRepository.save(user);
    }

    /* ===== LOGIN CHECK ===== */


    public Optional<User> login(String username, String rawPassword) {

        username = username.trim().toLowerCase();
        rawPassword = rawPassword.trim();

        User user = userRepository.findByEmail(username).orElse(null);

        if (user == null) {
            System.out.println("LOGIN FAIL: USER NOT FOUND");
            return Optional.empty();
        }


        if (!rawPassword.equals(user.getPassword())) {
            System.out.println("LOGIN FAIL: PASSWORD MISMATCH");
            return Optional.empty();
        }

        if (!Boolean.TRUE.equals(user.isEmailVerified())) {
            System.out.println("LOGIN FAIL: EMAIL NOT VERIFIED");
            return Optional.empty();
        }

        System.out.println("LOGIN SUCCESS");
        return Optional.of(user);
    }




    /* ===== ADMIN HELPERS ===== */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}
