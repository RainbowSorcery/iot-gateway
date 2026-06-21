package com.lyra.edgegateway.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lyra.edgegateway.common.PageResponse;
import com.lyra.edgegateway.dto.DeviceInfoListResponse;
import com.lyra.edgegateway.dto.DeviceInfoRequest;
import com.lyra.edgegateway.entity.DeviceInfo;
import com.lyra.edgegateway.mapper.DeviceInfoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DeviceInfoService {

    private final DeviceInfoMapper deviceInfoMapper;

    public PageResponse<DeviceInfoListResponse> page(long current, long size, String keyword) {
        Page<DeviceInfo> page = deviceInfoMapper.selectPage(
                Page.of(current, size),
                new LambdaQueryWrapper<DeviceInfo>()
                        .and(StringUtils.hasText(keyword), wrapper -> wrapper
                                .like(DeviceInfo::getDeviceId, keyword)
                                .or()
                                .like(DeviceInfo::getDeviceName, keyword))
                        .orderByDesc(DeviceInfo::getUpdateTime)
        );
        List<DeviceInfoListResponse> records = page.getRecords()
                .stream()
                .map(this::toListResponse)
                .toList();
        return new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getPages(), records);
    }

    public DeviceInfo getById(Long id) {
        DeviceInfo deviceInfo = deviceInfoMapper.selectById(id);
        if (deviceInfo == null) {
            throw new IllegalArgumentException("设备不存在");
        }
        return deviceInfo;
    }

    public Long create(DeviceInfoRequest request) {
        checkDeviceIdExists(request.getDeviceId(), null);
        DeviceInfo deviceInfo = toEntity(request);
        LocalDateTime now = LocalDateTime.now();
        deviceInfo.setStatus(StringUtils.hasText(deviceInfo.getStatus()) ? deviceInfo.getStatus() : "UNKNOWN");
        deviceInfo.setEnabled(deviceInfo.getEnabled() == null ? 1 : deviceInfo.getEnabled());
        deviceInfo.setCommandCount(0L);
        deviceInfo.setSuccessCommandCount(0L);
        deviceInfo.setFailedCommandCount(0L);
        deviceInfo.setCreateTime(now);
        deviceInfo.setUpdateTime(now);
        deviceInfo.setDeleted(0);
        deviceInfoMapper.insert(deviceInfo);
        return deviceInfo.getId();
    }

    public void update(Long id, DeviceInfoRequest request) {
        getById(id);
        checkDeviceIdExists(request.getDeviceId(), id);
        DeviceInfo deviceInfo = toEntity(request);
        deviceInfo.setId(id);
        deviceInfo.setUpdateTime(LocalDateTime.now());
        deviceInfoMapper.updateById(deviceInfo);
    }

    public void delete(Long id) {
        getById(id);
        deviceInfoMapper.deleteById(id);
    }

    private void checkDeviceIdExists(String deviceId, Long excludeId) {
        Long count = deviceInfoMapper.selectCount(new LambdaQueryWrapper<DeviceInfo>()
                .eq(DeviceInfo::getDeviceId, deviceId)
                .ne(excludeId != null, DeviceInfo::getId, excludeId));
        if (count > 0) {
            throw new IllegalArgumentException("设备编号已存在");
        }
    }

    private DeviceInfoListResponse toListResponse(DeviceInfo deviceInfo) {
        return new DeviceInfoListResponse(
                deviceInfo.getId(),
                deviceInfo.getDeviceId(),
                deviceInfo.getDeviceName(),
                deviceInfo.getDeviceType(),
                deviceInfo.getProtocolType(),
                deviceInfo.getTransportType(),
                formatIpPort(deviceInfo),
                deviceInfo.getStatus(),
                deviceInfo.getEnabled(),
                deviceInfo.getLastHeartbeatTime()
        );
    }

    private String formatIpPort(DeviceInfo deviceInfo) {
        if (!StringUtils.hasText(deviceInfo.getHost())) {
            return null;
        }
        return deviceInfo.getPort() == null ? deviceInfo.getHost() : deviceInfo.getHost() + ":" + deviceInfo.getPort();
    }

    private DeviceInfo toEntity(DeviceInfoRequest request) {
        DeviceInfo deviceInfo = new DeviceInfo();
        deviceInfo.setDeviceId(request.getDeviceId());
        deviceInfo.setDeviceName(request.getDeviceName());
        deviceInfo.setDeviceType(request.getDeviceType());
        deviceInfo.setBrand(request.getBrand());
        deviceInfo.setModel(request.getModel());
        deviceInfo.setLocation(request.getLocation());
        deviceInfo.setDescription(request.getDescription());
        deviceInfo.setProtocolType(request.getProtocolType());
        deviceInfo.setTransportType(request.getTransportType());
        deviceInfo.setHost(request.getHost());
        deviceInfo.setPort(request.getPort());
        deviceInfo.setSerialPort(request.getSerialPort());
        deviceInfo.setBaudRate(request.getBaudRate());
        deviceInfo.setDataBits(request.getDataBits());
        deviceInfo.setStopBits(request.getStopBits());
        deviceInfo.setParity(request.getParity());
        deviceInfo.setStatus(request.getStatus());
        deviceInfo.setEnabled(request.getEnabled());
        deviceInfo.setLastHeartbeatTime(request.getLastHeartbeatTime());
        deviceInfo.setLastOnlineTime(request.getLastOnlineTime());
        deviceInfo.setLastOfflineTime(request.getLastOfflineTime());
        deviceInfo.setLastErrorMessage(request.getLastErrorMessage());
        return deviceInfo;
    }
}
