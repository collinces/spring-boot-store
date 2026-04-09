package com.codewithmosh.store.services;

import com.codewithmosh.store.users.User;
import com.codewithmosh.store.users.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AuthService {
    private final UserRepository userRepository;

    public User getCurrentUser() {
        var authentication = SecurityContextHolder.getContext().getAuthentication(); // get authentication object created
        var userId = (Long)authentication.getPrincipal(); // we used userId as principal in authentication obj

        return userRepository.findById(userId).orElse(null); // get user by its email
    }
}
