package com.moviebooking.service;

import com.moviebooking.dto.request.CreateUserRequest;
import com.moviebooking.dto.response.UserResponse;
import com.moviebooking.model.User;
import com.moviebooking.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public UserResponse registerUser(CreateUserRequest request) {
        User user = userRepository.findByEmail(request.email()).orElseGet(() -> {
            User newUser = new User();
            newUser.setEmail(request.email());
            newUser.setName(request.name());
            newUser.setPhoneNumber(request.phoneNumber());
            return userRepository.save(newUser);
        });

        if (!user.getName().equals(request.name()) || !user.getPhoneNumber().equals(request.phoneNumber())) {
            user.setName(request.name());
            user.setPhoneNumber(request.phoneNumber());
            user = userRepository.save(user);
        }

        return new UserResponse(user.getId(), user.getEmail(), user.getName(), user.getPhoneNumber());
    }
}
