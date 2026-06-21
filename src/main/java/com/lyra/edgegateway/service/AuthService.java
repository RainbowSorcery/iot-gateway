package com.lyra.edgegateway.service;

import com.lyra.edgegateway.dto.LoginRequest;
import com.lyra.edgegateway.dto.LoginResponse;
import com.lyra.edgegateway.dto.UserInfoResponse;
import com.lyra.edgegateway.security.JwtTokenProvider;
import com.lyra.edgegateway.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    public LoginResponse login(LoginRequest request) {
        // 交给 Spring Security 认证管理器校验用户名和密码，避免手写密码比对逻辑。
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        // 认证通过后签发 JWT，后续请求不再依赖服务端 Session。
        String token = jwtTokenProvider.createToken(loginUser);
        return new LoginResponse(
                "Bearer",
                token,
                jwtTokenProvider.getExpiration(),
                loginUser.getId(),
                loginUser.getUsername(),
                loginUser.getRoleCodes()
        );
    }

    public UserInfoResponse currentUser(LoginUser loginUser) {
        return new UserInfoResponse(
                loginUser.getId(),
                loginUser.getUsername(),
                loginUser.getNickname(),
                loginUser.getRoleCodes()
        );
    }
}
