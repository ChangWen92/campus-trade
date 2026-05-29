package org.example.campustrade.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.jsonwebtoken.Claims;
import org.example.campustrade.common.Result;
import org.example.campustrade.entity.User;
import org.example.campustrade.service.UserService;
import org.example.campustrade.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

/**
 * ClassName: UserController
 *
 * @Author 高宇
 * @Create 2026/5/22 15:31
 * @Version 1.0
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public Result register(@RequestBody User user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.error("用户名或密码不能为空");
        }
        User exist = userService.getOne(new QueryWrapper<User>().eq("username", user.getUsername()));
        if (exist != null) {
            return Result.error("用户名已存在");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(1);
        userService.save(user);
        return Result.success("注册成功");
    }

    @PostMapping("/login")
    public Result login(@RequestBody User user) {
        User dbUser = userService.getOne(new QueryWrapper<User>().eq("username", user.getUsername()));
        if (dbUser == null || !passwordEncoder.matches(user.getPassword(), dbUser.getPassword())) {
            return Result.error("用户名或密码错误");
        }
        if (dbUser.getStatus() == 0) {
            return Result.error("账号已被禁用");
        }
        String token = JwtUtil.generateToken(dbUser.getId(), dbUser.getUsername());
        return Result.success(token);
    }

    @GetMapping("/info")
    public Result getCurrentUser(@RequestHeader("Authorization") String token) {
        try {
            String realToken = token.replace("Bearer ", "");
            Claims claims = JwtUtil.parseToken(realToken);
            String userId = claims.getSubject();
            User user = userService.getById(Long.valueOf(userId));
            if (user == null) {
                return Result.error("用户不存在");
            }
            user.setPassword(null);
            return Result.success(user);
        } catch (Exception e) {
            return Result.error("token无效");
        }
    }
}
