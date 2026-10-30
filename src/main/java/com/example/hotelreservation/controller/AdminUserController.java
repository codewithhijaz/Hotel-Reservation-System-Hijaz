package com.example.hotelreservation.controller;

import com.example.hotelreservation.dto.AdminPasswordResetRequest;
import com.example.hotelreservation.dto.CreateUserRequest;
import com.example.hotelreservation.dto.UpdateRoleRequest;
import com.example.hotelreservation.dto.UserResponse;
import com.example.hotelreservation.model.Role;
import com.example.hotelreservation.service.AdminUserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping
    public List<UserResponse> listUsers(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) String search
    ) {
        return adminUserService.listUsers(role, search);
    }

    @GetMapping("/{id}")
    public UserResponse getUser(@PathVariable Long id) {
        return adminUserService.getUser(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@Valid @RequestBody CreateUserRequest request) {
        return adminUserService.createUser(request);
    }

    @PatchMapping("/{id}/role")
    public UserResponse updateRole(@PathVariable Long id, @Valid @RequestBody UpdateRoleRequest request) {
        return adminUserService.updateRole(id, request.role());
    }

    @PatchMapping("/{id}/enable")
    public UserResponse enableUser(@PathVariable Long id) {
        return adminUserService.enableUser(id);
    }

    @PatchMapping("/{id}/disable")
    public UserResponse disableUser(@PathVariable Long id) {
        return adminUserService.disableUser(id);
    }

    @PostMapping("/{id}/reset-password")
    public Map<String, Object> resetPassword(@PathVariable Long id, @Valid @RequestBody AdminPasswordResetRequest request) {
        return adminUserService.resetPassword(id, request.newPassword());
    }
}
