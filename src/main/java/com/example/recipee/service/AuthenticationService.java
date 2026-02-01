package com.example.recipee.service;

import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;

import com.example.recipee.dto.response.UserDTO;
import com.example.recipee.entity.Token;
import com.example.recipee.entity.User;

public interface AuthenticationService {
    User registerUser(String name, String email, String password);
    UserDetails authenticate(String email, String password);
    String generateToken(UserDetails userDetails);
    UserDetails validateToken(String token);
    Token saveUserToken(UserDetails user, String token);
    void revokeAllUserTokens(UserDetails user);
    Optional<UserDTO> getCurrentUserByEmail(String email);
}
