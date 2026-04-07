package com.flashsale.userservice.service.impl;

import com.flashsale.userservice.domain.User;
import com.flashsale.userservice.dto.request.LoginRequest;
import com.flashsale.userservice.dto.request.RegisterRequest;
import com.flashsale.userservice.dto.response.LoginResponse;
import com.flashsale.userservice.dto.response.UserResponse;
import com.flashsale.userservice.exception.BusinessException;
import com.flashsale.userservice.exception.ErrorCode;
import com.flashsale.userservice.mapper.UserMapper;
import com.flashsale.userservice.service.UserService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        String username = request.getUsername().trim();
        String nickname = request.getNickname().trim();

        if (userMapper.findByUsername(username) != null) {
            throw new BusinessException(ErrorCode.USER_ALREADY_EXISTS);
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(nickname);
        user.setCreatedAt(LocalDateTime.now());

        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException ex) {
            throw new BusinessException(ErrorCode.USER_ALREADY_EXISTS);
        }

        return UserResponse.from(user);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userMapper.findByUsername(request.getUsername().trim());
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.USERNAME_OR_PASSWORD_ERROR);
        }
        return LoginResponse.from(user);
    }

    @Override
    public UserResponse getById(Long id) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        return UserResponse.from(user);
    }
}
