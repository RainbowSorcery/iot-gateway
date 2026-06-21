package com.lyra.edgegateway.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DeviceInfoRequest {

    @NotBlank(message = "设备编号不能为空")
    private String deviceId;

    @NotBlank(message = "设备名称不能为空")
    private String deviceName;

    @NotBlank(message = "设备类型不能为空")
    private String deviceType;

    private String brand;

    private String model;

    private String location;

    private String description;

    @NotBlank(message = "协议类型不能为空")
    private String protocolType;

    @NotBlank(message = "通信方式不能为空")
    private String transportType;

    private String host;

    private Integer port;

    private String serialPort;

    private Integer baudRate;

    private Integer dataBits;

    private Integer stopBits;

    private String parity;

    private String status;

    private Integer enabled;

    private LocalDateTime lastHeartbeatTime;

    private LocalDateTime lastOnlineTime;

    private LocalDateTime lastOfflineTime;

    private String lastErrorMessage;
}
