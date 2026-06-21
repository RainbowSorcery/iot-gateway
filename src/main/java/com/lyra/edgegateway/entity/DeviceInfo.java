package com.lyra.edgegateway.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("device_info")
public class DeviceInfo {

    private Long id;

    private String deviceId;

    private String deviceName;

    private String deviceType;

    private String brand;

    private String model;

    private String location;

    private String description;

    private String protocolType;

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

    private Long commandCount;

    private Long successCommandCount;

    private Long failedCommandCount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
