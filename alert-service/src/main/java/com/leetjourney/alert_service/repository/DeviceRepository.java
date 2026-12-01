package com.leetjourney.alert_service.repository;

import com.leetjourney.alert_service.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DeviceRepository extends JpaRepository<Device, Long> {
    @Query("SELECT name FROM Device WHERE userId = :userId")
    List<String> findDeviceNamesByUserId(@Param("userId") Long userId);
}