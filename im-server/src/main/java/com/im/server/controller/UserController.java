package com.im.server.controller;

import com.im.server.entity.User;
import com.im.server.service.UserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户控制器
 * 提供 RESTful API 接口
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            User user = userService.register(request.getUsername(), request.getPassword(), request.getNickname());
            result.put("success", true);
            result.put("data", toUserVO(user));
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            User user = userService.login(request.getUsername(), request.getPassword());
            result.put("success", true);
            result.put("data", toUserVO(user));
            // 简化的 token 生成，实际应使用 JWT
            result.put("token", "token_" + user.getId() + "_" + System.currentTimeMillis());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/{userId}")
    public ResponseEntity<Map<String, Object>> getUser(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        userService.findById(userId).ifPresentOrElse(
                user -> {
                    result.put("success", true);
                    result.put("data", toUserVO(user));
                },
                () -> {
                    result.put("success", false);
                    result.put("message", "用户不存在");
                });
        return ResponseEntity.ok(result);
    }

    /**
     * 获取所有用户
     */
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> listUsers() {
        Map<String, Object> result = new HashMap<>();
        List<User> users = userService.findAll();
        result.put("success", true);
        result.put("data", users.stream().map(this::toUserVO).toList());
        return ResponseEntity.ok(result);
    }

    /**
     * 转换为 VO (隐藏密码)
     */
    private Map<String, Object> toUserVO(User user) {
        Map<String, Object> vo = new HashMap<>();
        vo.put("id", user.getId());
        vo.put("username", user.getUsername());
        vo.put("nickname", user.getNickname());
        vo.put("avatar", user.getAvatar());
        vo.put("status", user.getStatus());
        vo.put("createdAt", user.getCreatedAt());
        return vo;
    }

    @Data
    public static class RegisterRequest {
        private String username;
        private String password;
        private String nickname;
    }

    @Data
    public static class LoginRequest {
        private String username;
        private String password;
    }
}
