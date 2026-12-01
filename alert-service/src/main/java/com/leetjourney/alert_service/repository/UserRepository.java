package com.leetjourney.alert_service.repository;

import com.leetjourney.alert_service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {}