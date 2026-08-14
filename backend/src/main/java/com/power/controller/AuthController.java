package com.power.controller;

import com.power.entity.SysUser;
import com.power.service.UserService;
import com.power.vo.LoginVO;
import com.power.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/auth/login")
    public Result<?> login(@RequestBody LoginVO loginVO) {
        return userService.login(loginVO.getUsername(), loginVO.getPassword());
    }

    @PostMapping("/auth/register")
    public Result<?> register(@RequestBody SysUser user) {
        return userService.register(user);
    }

    @GetMapping("/auth/info")
    public Result<?> getUserInfo() {
        String username = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return Result.ok(Map.of("username", username));
    }

    @PostMapping("/user/change-password")
    public Result<?> changePassword(@RequestBody Map<String, String> params) {
        String username = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userService.changePassword(username, params.get("oldPassword"), params.get("newPassword"));
    }
}
