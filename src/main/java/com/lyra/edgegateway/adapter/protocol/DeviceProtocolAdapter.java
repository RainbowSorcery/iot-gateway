package com.lyra.edgegateway.adapter.protocol;

import com.lyra.edgegateway.entity.DeviceInfo;
import com.lyra.edgegateway.entity.adapter.DeviceCommand;
import com.lyra.edgegateway.entity.adapter.DeviceMessage;

/**
 * 只需要关注将设备发送过来的指令转换成二进制报文
 */
public interface DeviceProtocolAdapter {
    /**
     * 获取协议类型
     * @return 协议类型
     */
    String protocolType();

    /**
     * 是否支持某个指令
     * @param commandType 指令类型
     * @return true false
     */
    boolean supportCommand(String commandType);


    /**
     * 将消息对象转换成消息报文
     * @param deviceInfo 设备信息
     * @param deviceCommand 命令详情
     * @return 报文信息
     */
    byte[] encodeCommand(DeviceInfo deviceInfo, DeviceCommand deviceCommand);

    /**
     * 将响应报文转换成响应对象
     * @param deviceInfo 设备信息
     * @param payload 二进制报文
     * @return 响应结果
     */
    DeviceMessage decodeCommand(DeviceInfo deviceInfo, byte[] payload);
}
