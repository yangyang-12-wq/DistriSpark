package com.flashsale.userservice.service;

import com.flashsale.userservice.dto.request.LoginRequest;
import com.flashsale.userservice.dto.request.RegisterRequest;
import com.flashsale.userservice.dto.response.LoginResponse;
import com.flashsale.userservice.dto.response.UserResponse;

public interface UserService {

    UserResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    UserResponse getById(Long id);
}
