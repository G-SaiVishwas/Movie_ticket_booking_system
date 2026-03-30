package com.moviebooking.service;

import com.moviebooking.dto.request.CreateUserRequest;
import com.moviebooking.dto.response.UserResponse;

public interface UserService {
    UserResponse registerUser(CreateUserRequest request);
}
