package com.gym.controller;

import com.gym.annotation.OperationLog;
import com.gym.common.Result;
import com.gym.dto.UserLoginDTO;
import com.gym.dto.UserRegisterDTO;
import com.gym.dto.UserUpdateDTO;
import com.gym.entity.User;
import com.gym.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    @OperationLog(module = "用户模块", operationType = "登录", description = "用户登录")
    public Result<Map<String, Object>> login(@Validated @RequestBody UserLoginDTO loginDTO) {
        Map<String, Object> result = userService.login(loginDTO);
        return Result.success("登录成功", result);
    }

    @PostMapping("/register")
    @OperationLog(module = "用户模块", operationType = "注册", description = "用户注册")
    public Result<User> register(@Validated @RequestBody UserRegisterDTO registerDTO) {
        User user = userService.register(registerDTO);
        return Result.success("注册成功", user);
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> getUserInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User user = (User) authentication.getPrincipal();
            User currentUser = userService.getById(user.getId());
            return Result.success(buildUserInfo(currentUser));
        }
        return Result.error(401, "未登录");
    }

    @PutMapping("/info")
    @OperationLog(module = "用户模块", operationType = "修改", description = "修改用户信息")
    public Result<Map<String, Object>> updateUserInfo(@Validated @RequestBody UserUpdateDTO updateDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User user = (User) authentication.getPrincipal();
            User updatedUser = userService.updateUserInfo(user.getId(), updateDTO);
            return Result.success("修改成功", buildUserInfo(updatedUser));
        }
        return Result.error(401, "未登录");
    }

    @PostMapping("/admin/register")
    @PreAuthorize("hasRole('ADMIN')")
    @OperationLog(module = "用户模块", operationType = "创建", description = "管理员创建新用户")
    public Result<User> createAdmin(@Validated @RequestBody UserRegisterDTO registerDTO) {
        User user = userService.createAdmin(registerDTO);
        return Result.success("创建成功", user);
    }

    private Map<String, Object> buildUserInfo(User user) {
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("realName", user.getRealName());
        userInfo.put("phone", user.getPhone());
        userInfo.put("email", user.getEmail());
        userInfo.put("role", user.getRole());
        userInfo.put("isActive", user.getIsActive());
        userInfo.put("createTime", user.getCreateTime());
        return userInfo;
    }
}
