package com.eatwhat.controller;

import com.eatwhat.common.Result;
import com.eatwhat.entity.User;
import com.eatwhat.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<User> login(@RequestBody User user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.error("用户名和密码不能为空");
        }
        return userService.login(user.getUsername(), user.getPassword());
    }

    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.error("用户名和密码不能为空");
        }
        if (user.getUsername().length() < 2 || user.getUsername().length() > 20) {
            return Result.error("用户名长度应为2-20个字符");
        }
        if (user.getPassword().length() < 6) {
            return Result.error("密码长度不能少于6位");
        }
        return userService.register(user.getUsername(), user.getPassword());
    }

    @GetMapping("/list")
    public Result<List<User>> getAllUsers() {
        return userService.getAllUsers();
    }

    @PutMapping("/deactivate/{userId}")
    public Result<Boolean> deactivateUser(@PathVariable Long userId) {
        return userService.deactivateUser(userId);
    }
}
