package com.example.recipee.service;

import com.example.recipee.entity.User;

public interface UserService {
    boolean existsByEmail(String email);
    User findByEmail(String email);
}
