package com.lyra.edgegateway.entity.adapter;

import lombok.Data;

import java.util.Map;

/**
 * 设备响应对象
 */
@Data
public class DeviceMessage {
    /**
     * 设备编号
     */
    private String deviceCode;

    /**
     * 命令id
     */
    private String commandId;

    /**
     * 响应类型
     */
    private String messageType;


    /**
     * 响应是否成功
     */
    private boolean result;

    /**
     * 响应结果
     */
    private Map<String, Object> payload;

    /**
     * 原始报文
     */
    private byte[] rawHex;
}
