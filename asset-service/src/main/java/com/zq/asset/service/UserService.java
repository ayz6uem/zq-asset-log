package com.zq.asset.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zq.asset.common.exception.BusinessException;
import com.zq.asset.common.exception.ErrorCode;
import com.zq.asset.entity.User;
import com.zq.asset.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public Optional<User> findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    public User getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        return user;
    }

    @Transactional
    public User createUser(User user) {
        if (findByUsername(user.getUsername()).isPresent()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "用户名已存在");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userMapper.insert(user);
        log.info("User created: {}", user.getUsername());
        return user;
    }

    @Transactional
    public User updateUser(Long id, User user) {
        User existing = userMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        existing.setRealName(user.getRealName());
        existing.setEmail(user.getEmail());
        existing.setPhone(user.getPhone());
        existing.setDepartmentId(user.getDepartmentId());
        existing.setRole(user.getRole());
        existing.setStatus(user.getStatus());
        existing.setUpdatedAt(LocalDateTime.now());

        userMapper.updateById(existing);
        return existing;
    }

    public boolean checkPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
}
