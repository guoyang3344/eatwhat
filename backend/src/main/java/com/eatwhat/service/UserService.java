package com.eatwhat.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eatwhat.common.Result;
import com.eatwhat.entity.User;
import com.eatwhat.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserService extends ServiceImpl<UserMapper, User> {

    public Result<User> login(String username, String password) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        User user = this.getOne(queryWrapper);

        if (user == null) {
            return Result.error("用户不存在");
        }

        if (user.getStatus() == 0) {
            return Result.error("账号已被注销，无法登录");
        }

        String md5Password = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!md5Password.equals(user.getPassword())) {
            return Result.error("密码错误");
        }

        user.setPassword(null);
        return Result.success(user);
    }

    public Result<User> register(String username, String password) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        User existingUser = this.getOne(queryWrapper);

        if (existingUser != null) {
            return Result.error("用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(DigestUtils.md5DigestAsHex(password.getBytes()));
        user.setRole(1);
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        this.save(user);
        user.setPassword(null);
        return Result.success("注册成功", user);
    }

    public Result<List<User>> getAllUsers() {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getRole, 1);
        queryWrapper.orderByDesc(User::getCreateTime);
        List<User> users = this.list(queryWrapper);
        users.forEach(u -> u.setPassword(null));
        return Result.success(users);
    }

    public Result<Boolean> deactivateUser(Long userId) {
        User user = this.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        if (user.getRole() == 0) {
            return Result.error("不能注销管理员账号");
        }

        user.setStatus(0);
        user.setUpdateTime(LocalDateTime.now());
        this.updateById(user);
        return Result.success(true);
    }
}
