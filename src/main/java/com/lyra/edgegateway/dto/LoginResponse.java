package com.lyra.edgegateway.dto;

import java.util.List;

public record LoginResponse(
        String tokenType,
        String accessToken,
        long expiresIn,
        Long userId,
        String username,
        List<String> roles
) {
}
