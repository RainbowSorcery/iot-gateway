package com.lyra.edgegateway.factory;

import com.lyra.edgegateway.adapter.protocol.DeviceProtocolAdapter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class DeviceProtocolAdapterFactory {
    /**
     * 设备适配器类
     */
    private ConcurrentHashMap<String, DeviceProtocolAdapter> deviceProtocolAdapterMap = new ConcurrentHashMap<>();


    public DeviceProtocolAdapterFactory(List<DeviceProtocolAdapter> deviceProtocolAdapters) {
        for (DeviceProtocolAdapter deviceProtocolAdapter : deviceProtocolAdapters) {
            deviceProtocolAdapterMap.put(deviceProtocolAdapter.protocolType(), deviceProtocolAdapter);
            log.info("DeviceProtocolAdapterFactory: Added DeviceProtocolAdapter {}", deviceProtocolAdapter.protocolType());
        }
    }

    public DeviceProtocolAdapter getDeviceProtocolAdapter(String protocolType) {
        return deviceProtocolAdapterMap.get(protocolType);
    }
}
