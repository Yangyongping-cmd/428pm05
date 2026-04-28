package com.gym.controller;

import com.gym.annotation.OperationLog;
import com.gym.common.Result;
import com.gym.dto.UserUpdateDTO;
import com.gym.entity.User;
import com.gym.entity.enums.UserRole;
import com.gym.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public Result<Page<User>> getAllUsers(
            @PageableDefault(size = 10, sort = "createTime", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<User> users = userService.getAllUsers(pageable);
        return Result.success(users);
    }

    @GetMapping("/search")
    public Result<Page<User>> searchUsers(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) Boolean isActive,
            @PageableDefault(size = 10, sort = "createTime", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<User> users = userService.searchUsers(username, realName, role, isActive, pageable);
        return Result.success(users);
    }

    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userService.getById(id);
        return Result.success(user);
    }

    @PutMapping("/{id}/status/toggle")
    @OperationLog(module = "用户模块", operationType = "修改状态", description = "切换用户启用/禁用状态")
    public Result<User> toggleUserStatus(@PathVariable Long id) {
        User user = userService.toggleUserStatus(id);
        String status = user.getIsActive() ? "已启用" : "已禁用";
        return Result.success("用户状态已" + status, user);
    }

    @PutMapping("/{id}/status")
    @OperationLog(module = "用户模块", operationType = "修改状态", description = "更新用户状态")
    public Result<User> updateUserStatus(@PathVariable Long id, @RequestParam Boolean isActive) {
        User user = userService.updateUserStatus(id, isActive);
        String status = isActive ? "已启用" : "已禁用";
        return Result.success("用户状态已" + status, user);
    }

    @PutMapping("/{id}/role")
    @OperationLog(module = "用户模块", operationType = "修改角色", description = "更新用户角色")
    public Result<User> updateUserRole(@PathVariable Long id, @RequestParam UserRole role) {
        User user = userService.updateUserRole(id, role);
        return Result.success("用户角色已更新为: " + role.name(), user);
    }

    @PutMapping("/{id}/reset-password")
    @OperationLog(module = "用户模块", operationType = "重置密码", description = "重置用户密码")
    public Result<User> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> passwordMap) {
        String newPassword = passwordMap.get("newPassword");
        if (newPassword == null || newPassword.trim().isEmpty()) {
            return Result.error(400, "新密码不能为空");
        }
        User user = userService.resetPassword(id, newPassword);
        return Result.success("密码已重置", user);
    }

    @PutMapping("/{id}")
    @OperationLog(module = "用户模块", operationType = "修改", description = "管理员更新用户信息")
    public Result<User> updateUser(@PathVariable Long id, @RequestBody UserUpdateDTO updateDTO) {
        User user = userService.adminUpdateUser(id, updateDTO);
        return Result.success("用户信息已更新", user);
    }

    @DeleteMapping("/{id}")
    @OperationLog(module = "用户模块", operationType = "删除", description = "删除用户")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("用户已删除");
    }
}
