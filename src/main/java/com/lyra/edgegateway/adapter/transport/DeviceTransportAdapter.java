package com.lyra.edgegateway.adapter.transport;

import com.lyra.edgegateway.entity.DeviceInfo;
import com.lyra.edgegateway.entity.adapter.TransportSendResult;

/**
 * 只需要关注设备的报文通过设备协议发送出去，例如tcp、串口、upd等
 */
public interface DeviceTransportAdapter {
    /**
     * 获取协议类型
     * @return 协议类型
     */
    String protocolType();



    /**
     * 判断当前设备是否支持该通信方式
     */
    boolean support(DeviceInfo device);

    /**
     * 发送二进制报文到设备
     */
    TransportSendResult send(DeviceInfo device, byte[] frame);

    /**
     * 关闭设备连接
     */
    void close(DeviceInfo device, String reason);

    /**
     * 判断设备当前运行时连接是否在线
     */
    boolean isOnline(String deviceId);
}
