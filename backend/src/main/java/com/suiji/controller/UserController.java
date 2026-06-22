package com.suiji.controller;

import com.suiji.entity.User;
import com.suiji.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户资料接口：查资料 / 改昵称 / 改密码。
 * 身份通过请求头 X-User-Id 传递（课程项目简化鉴权）。
 */
@RestController
@RequestMapping("/api/user")
@CrossOrigin
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** 查询当前用户资料 */
    @GetMapping("/me")
    public Map<String, Object> me(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId) {
        User u = userService.getMe(userId);
        return Map.of(
                "id", u.getId(),
                "username", u.getUsername(),
                "nickname", u.getNickname() != null ? u.getNickname() : u.getUsername()
        );
    }

    /** 修改昵称 body: {"nickname": "..."} */
    @PutMapping("/nickname")
    public Map<String, Object> updateNickname(
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId,
            @RequestBody Map<String, String> body) {
        User u = userService.updateNickname(userId, body.get("nickname"));
        return Map.of("id", u.getId(), "nickname", u.getNickname());
    }

    /** 修改密码 body: {"oldPassword": "...", "newPassword": "..."} */
    @PutMapping("/password")
    public Map<String, String> changePassword(
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId,
            @RequestBody Map<String, String> body) {
        userService.changePassword(userId, body.get("oldPassword"), body.get("newPassword"));
        return Map.of("message", "密码修改成功");
    }
}
