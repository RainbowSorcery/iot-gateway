package com.lyra.edgegateway.dto;

import java.util.List;

public record UserInfoResponse(
        Long userId,
        String username,
        String nickname,
        List<String> roles
) {
}
