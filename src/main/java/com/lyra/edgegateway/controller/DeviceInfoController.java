package com.lyra.edgegateway.controller;

import com.lyra.edgegateway.common.ApiResponse;
import com.lyra.edgegateway.common.PageResponse;
import com.lyra.edgegateway.dto.DeviceInfoListResponse;
import com.lyra.edgegateway.dto.DeviceInfoRequest;
import com.lyra.edgegateway.entity.DeviceInfo;
import com.lyra.edgegateway.service.DeviceInfoService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/devices")
@RequiredArgsConstructor
public class DeviceInfoController {

    private final DeviceInfoService deviceInfoService;

    @Operation(summary = "分页查询设备列表")
    @GetMapping("/page")
    public ApiResponse<PageResponse<DeviceInfoListResponse>> page(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String keyword
    ) {
        return ApiResponse.success(deviceInfoService.page(current, size, keyword));
    }

    @Operation(summary = "查询设备详情")
    @GetMapping("/{id}")
    public ApiResponse<DeviceInfo> detail(@PathVariable Long id) {
        return ApiResponse.success(deviceInfoService.getById(id));
    }

    @Operation(summary = "新增设备")
    @PostMapping
    public ApiResponse<Long> create(@Valid @RequestBody DeviceInfoRequest request) {
        return ApiResponse.success(deviceInfoService.create(request));
    }

    @Operation(summary = "修改设备")
    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody DeviceInfoRequest request) {
        deviceInfoService.update(id, request);
        return ApiResponse.success();
    }

    @Operation(summary = "删除设备")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        deviceInfoService.delete(id);
        return ApiResponse.success();
    }
}
