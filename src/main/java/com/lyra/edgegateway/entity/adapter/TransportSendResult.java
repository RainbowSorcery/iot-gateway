package com.lyra.edgegateway.entity.adapter;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 请求是否发送成功
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransportSendResult {
    /**
     * 是否成功
     */
    private Boolean success;


    /**
     * 失败原因，例如设备未连接、Channel已关闭、TCP发送异常
     */
    private String message;


    /**
     * 发送时间
     */
    private LocalDateTime sendTime;

    public static TransportSendResult success() {
        return new TransportSendResult(true, "发送成功", LocalDateTime.now());
    }

    public static TransportSendResult fail(String message) {
        return new TransportSendResult(false, message, LocalDateTime.now());
    }

}
