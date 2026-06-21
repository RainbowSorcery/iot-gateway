package com.lyra.edgegateway.entity.adapter;

import lombok.Data;

import java.util.Map;

/**
 * 设备名称
 */
@Data
public class DeviceCommand {
    /**
     * 设备编号
     */
    private String deviceCode;

    /**
     * 命令id
     */
    private String commandId;

    /**
     * 命令类型 例如读卡
     */
    private String commandType;

    /**
     * 设备参数
     */
    private Map<String, Object> parms;
}
