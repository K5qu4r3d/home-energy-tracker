package com.leetjourney.usage_service.mapper;

import com.leetjourney.usage_service.dto.DeviceDto;
import com.leetjourney.usage_service.model.Device;

import java.util.List;

public interface DeviceMapper {
    List<DeviceDto> mapToDto(List<Device> devices);
    List<Device> mapToEntity(List<DeviceDto> devices);
}
