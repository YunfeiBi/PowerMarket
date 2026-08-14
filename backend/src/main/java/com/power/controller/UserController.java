package com.power.controller;

import com.power.entity.SysUser;
import com.power.service.UserService;
import com.power.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/user")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/list")
    public Result<?> getUserList(@RequestParam(defaultValue = "1") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  @RequestParam(required = false) String keyword) {
        return userService.getUserList(page, size, keyword);
    }

    @PutMapping("/update")
    public Result<?> updateUser(@RequestBody SysUser user) {
        return userService.updateUser(user);
    }

    @DeleteMapping("/delete/{id}")
    public Result<?> deleteUser(@PathVariable Long id) {
        return userService.deleteUser(id);
    }
}
