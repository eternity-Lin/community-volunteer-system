package com.community.volunteer.controller;

import com.community.volunteer.common.LoginInterceptor;
import com.community.volunteer.common.Result;
import com.community.volunteer.dto.LoginDTO;
import com.community.volunteer.dto.RegisterDTO;
import com.community.volunteer.entity.User;
import com.community.volunteer.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<User> login(@RequestBody LoginDTO loginDTO, HttpServletRequest request) {
        User user = userService.lambdaQuery()
                .eq(User::getUsername, loginDTO.getUsername())
                .one();
        if (user == null) {
            return Result.error("用户名或密码错误");
        }
        if (!user.getPassword().equals(md5(loginDTO.getPassword()))) {
            return Result.error("用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            return Result.error("账号已被禁用");
        }
        request.getSession().setAttribute(LoginInterceptor.USER_KEY, user);
        user.setPassword(null);
        return Result.success(user);
    }

    @PostMapping("/register")
    public Result<String> register(@RequestBody RegisterDTO registerDTO) {
        long count = userService.lambdaQuery()
                .eq(User::getUsername, registerDTO.getUsername())
                .count();
        if (count > 0) {
            return Result.error("用户名已存在");
        }
        User user = new User();
        BeanUtils.copyProperties(registerDTO, user);
        user.setPassword(md5(registerDTO.getPassword()));
        user.setRole(0);
        user.setTotalHours(0);
        user.setStatus(1);
        userService.save(user);
        return Result.success("注册成功");
    }

    @GetMapping("/logout")
    public Result<String> logout(HttpServletRequest request) {
        request.getSession().removeAttribute(LoginInterceptor.USER_KEY);
        return Result.success("退出成功");
    }

    @GetMapping("/info")
    public Result<User> info(HttpServletRequest request) {
        User user = (User) request.getSession().getAttribute(LoginInterceptor.USER_KEY);
        if (user == null) {
            return Result.error(401, "未登录");
        }
        User current = userService.getById(user.getId());
        current.setPassword(null);
        return Result.success(current);
    }

    private String md5(String str) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(str.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
