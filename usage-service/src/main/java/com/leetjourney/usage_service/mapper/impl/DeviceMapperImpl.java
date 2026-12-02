package com.leetjourney.usage_service.mapper.impl;

import com.leetjourney.usage_service.dto.DeviceDto;
import com.leetjourney.usage_service.mapper.DeviceMapper;
import com.leetjourney.usage_service.model.Device;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DeviceMapperImpl implements DeviceMapper {
    @Override
    public List<DeviceDto> mapToDto(List<Device> devices) {
        return devices.stream()
                .map(device -> DeviceDto.builder()
                        .id(device.getId())
                        .name(device.getName())
                        .type(device.getType())
                        .location(device.getLocation())
                        .userId(device.getUserId())
                        .energyConsumed(device.getEnergyConsumed())
                        .build())
                .toList();
    }

    @Override
    public List<Device> mapToEntity(List<DeviceDto> deviceDtos) {
        return deviceDtos.stream()
                .map(deviceDto -> Device.builder()
                        .id(deviceDto.id())
                        .name(deviceDto.name())
                        .type(deviceDto.type())
                        .location(deviceDto.location())
                        .userId(deviceDto.userId())
                        .energyConsumed(deviceDto.energyConsumed())
                        .build())
                .toList();
    }
}
