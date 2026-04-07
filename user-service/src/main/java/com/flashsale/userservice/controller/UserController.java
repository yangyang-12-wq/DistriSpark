package com.flashsale.userservice.controller;

import com.flashsale.common.response.ApiResponse;
import com.flashsale.userservice.dto.request.LoginRequest;
import com.flashsale.userservice.dto.request.RegisterRequest;
import com.flashsale.userservice.dto.response.LoginResponse;
import com.flashsale.userservice.dto.response.UserResponse;
import com.flashsale.userservice.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ApiResponse<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success(userService.register(request));
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(userService.login(request));
    }

    @GetMapping("/{id}")
    public ApiResponse<UserResponse> getUserById(@PathVariable @Positive(message = "用户 ID 必须大于 0") Long id) {
        return ApiResponse.success(userService.getById(id));
    }
}
