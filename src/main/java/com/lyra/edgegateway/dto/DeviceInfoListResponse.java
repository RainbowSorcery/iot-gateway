package com.lyra.edgegateway.dto;

import java.time.LocalDateTime;

public record DeviceInfoListResponse(
        Long id,
        String deviceId,
        String deviceName,
        String deviceType,
        String protocolType,
        String transportType,
        String ipPort,
        String status,
        Integer enabled,
        LocalDateTime lastHeartbeatTime
) {
}
