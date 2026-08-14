package com.power.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.power.entity.SysUser;
import com.power.mapper.SysUserMapper;
import com.power.util.JwtUtil;
import com.power.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {

    @Autowired
    private SysUserMapper userMapper;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtUtil jwtUtil;

    public Result<?> login(String username, String password) {
        SysUser user = userMapper.selectOne(new QueryWrapper<SysUser>().eq("username", username));
        if (user == null) {
            return Result.fail("用户不存在");
        }
        if (user.getStatus() == 0) {
            return Result.fail("账号已被禁用");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            return Result.fail("密码错误");
        }
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("role", user.getRole());
        return Result.ok(data);
    }

    public Result<?> register(SysUser user) {
        SysUser exist = userMapper.selectOne(new QueryWrapper<SysUser>().eq("username", user.getUsername()));
        if (exist != null) {
            return Result.fail("用户名已存在");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(1);
        if (user.getRole() == null) {
            user.setRole("USER");
        }
        userMapper.insert(user);
        return Result.ok("注册成功");
    }

    public Result<?> getUserList(int page, int size, String keyword) {
        Page<SysUser> pageParam = new Page<>(page, size);
        QueryWrapper<SysUser> wrapper = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like("username", keyword).or().like("real_name", keyword);
        }
        Page<SysUser> result = userMapper.selectPage(pageParam, wrapper);
        result.getRecords().forEach(u -> u.setPassword(null));
        return Result.ok(result.getRecords(), result.getTotal());
    }

    public Result<?> updateUser(SysUser user) {
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            user.setPassword(null);
        }
        userMapper.updateById(user);
        return Result.ok("更新成功");
    }

    public Result<?> deleteUser(Long id) {
        userMapper.deleteById(id);
        return Result.ok("删除成功");
    }

    public Result<?> changePassword(String username, String oldPwd, String newPwd) {
        SysUser user = userMapper.selectOne(new QueryWrapper<SysUser>().eq("username", username));
        if (user == null) {
            return Result.fail("用户不存在");
        }
        if (!passwordEncoder.matches(oldPwd, user.getPassword())) {
            return Result.fail("原密码错误");
        }
        user.setPassword(passwordEncoder.encode(newPwd));
        userMapper.updateById(user);
        return Result.ok("密码修改成功");
    }
}
