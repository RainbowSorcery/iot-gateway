package com.lyra.edgegateway.adapter.transport;

import com.lyra.edgegateway.entity.DeviceInfo;
import com.lyra.edgegateway.entity.adapter.TransportSendResult;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@AllArgsConstructor
public class TcpTransportAdapter implements DeviceTransportAdapter  {


    @Override
    public String protocolType() {
        return "TCP";
    }

    @Override
    public boolean support(DeviceInfo device) {
        return Objects.equals(protocolType(), device.getProtocolType());
    }

    @Override
    public TransportSendResult send(DeviceInfo device, byte[] frame) {
        return null;
    }

    @Override
    public void close(DeviceInfo device, String reason) {

    }

    @Override
    public boolean isOnline(String deviceId) {
        return false;
    }
}
