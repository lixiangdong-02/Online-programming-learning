package com.lunwe.back.controller;

import com.lunwe.back.config.JwtUtil;
import com.lunwe.back.service.UserService;
import com.lunwe.back.shiti.User;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private JwtUtil jwtUtil;
    // 用户登录
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");

        // 1. 校验用户名和密码
        User user = userService.getByUsername(username);
        if (user == null || !user.getPassword().equals(password)) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "用户名或密码错误");
            return ResponseEntity.badRequest().body(response);
        }

        String token = jwtUtil.generateToken(user.getUsername());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("token", token);
        response.put("user", user); // 可选：返回用户信息
        return ResponseEntity.ok(response);
    }
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> registerRequest) {
        String username = registerRequest.get("username");
        String password = registerRequest.get("password");
        String email = registerRequest.get("email");

        // 1. 校验必填字段
        if (username == null || password == null ) {
            return ResponseEntity.badRequest().body(
                    errorResponse("用户名、密码不能为空")
            );
        }

        // 2. 校验用户名是否已存在
        if (userService.getByUsername(username) != null) {
            return ResponseEntity.badRequest().body(
                    errorResponse("用户名已存在")
            );
        }
        if(userService.getByEmail(email) != null){
            return ResponseEntity.badRequest().body(errorResponse("y邮箱已经存在"));
        }


        // 4. 创建新用户
        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(password); // 实际场景中应先加密密码！
        newUser.setEmail(email);
        try {
            userService.register(newUser);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    errorResponse("注册失败，请稍后重试")
            );
        }

        // 5. 生成 JWT Token
        String token = jwtUtil.generateToken(newUser.getUsername());

        // 6. 返回成功响应
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("token", token);
        response.put("user", newUser); // 可选：返回用户信息
        return ResponseEntity.ok(response);
    }

    // 封装错误响应
    private Map<String, Object> errorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return response;
    }
}
