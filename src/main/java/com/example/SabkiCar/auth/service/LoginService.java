package com.example.SabkiCar.auth.service;

import com.example.SabkiCar.user.model.User;
import com.example.SabkiCar.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    @Autowired
    private UserRepository userRepo;



    public User login(String email, String password) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 🔐 Email verification check
        if (!user.isEnabled()) {
            throw new RuntimeException("Please verify your email first");
        }



        return user;
    }
}
