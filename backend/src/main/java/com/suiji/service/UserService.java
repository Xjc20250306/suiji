package com.suiji.service;

import com.suiji.entity.User;
import com.suiji.repository.UserRepository;
import org.springframework.stereotype.Service;

/**
 * 用户资料管理：改昵称、改密码、查资料。
 */
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private User require(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
    }

    public User getMe(Long userId) {
        return require(userId);
    }

    public User updateNickname(Long userId, String nickname) {
        if (nickname == null || nickname.isBlank()) {
            throw new IllegalArgumentException("昵称不能为空");
        }
        User u = require(userId);
        u.setNickname(nickname.trim());
        return userRepository.save(u);
    }

    public void changePassword(Long userId, String oldPwd, String newPwd) {
        if (newPwd == null || newPwd.isBlank()) {
            throw new IllegalArgumentException("新密码不能为空");
        }
        User u = require(userId);
        if (!u.getPassword().equals(oldPwd)) {
            throw new IllegalArgumentException("原密码错误");
        }
        u.setPassword(newPwd);
        userRepository.save(u);
    }
}
