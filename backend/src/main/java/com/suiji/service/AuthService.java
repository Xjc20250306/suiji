package com.suiji.service;

import com.suiji.dto.AuthResponse;
import com.suiji.entity.User;
import com.suiji.repository.UserRepository;
import org.springframework.stereotype.Service;

/**
 * 用户注册/登录。课程项目简化：口令明文比较，token 即用户 id。
 * 生产环境应使用 BCrypt 加密 + JWT。
 */
@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public AuthResponse register(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("用户名和密码不能为空");
        }
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("用户名已存在");
        }
        User u = new User();
        u.setUsername(username);
        u.setNickname(username);            // 默认昵称 = 用户名
        u.setPassword(password);
        u = userRepository.save(u);
        return new AuthResponse(u.getId(), u.getUsername(), u.getNickname(), String.valueOf(u.getId()));
    }

    public AuthResponse login(String username, String password) {
        User u = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        if (!u.getPassword().equals(password)) {
            throw new IllegalArgumentException("密码错误");
        }
        String nick = u.getNickname() != null ? u.getNickname() : u.getUsername();
        return new AuthResponse(u.getId(), u.getUsername(), nick, String.valueOf(u.getId()));
    }
}
