package com.lyra.edgegateway.controller;

import com.lyra.edgegateway.common.ApiResponse;
import com.lyra.edgegateway.dto.LoginRequest;
import com.lyra.edgegateway.dto.LoginResponse;
import com.lyra.edgegateway.dto.UserInfoResponse;
import com.lyra.edgegateway.security.LoginUser;
import com.lyra.edgegateway.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "用户名密码登录")
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request));
    }

    @Operation(summary = "获取当前登录用户")
    @GetMapping("/me")
    public ApiResponse<UserInfoResponse> me(@AuthenticationPrincipal LoginUser loginUser) {
        return ApiResponse.success(authService.currentUser(loginUser));
    }
}
