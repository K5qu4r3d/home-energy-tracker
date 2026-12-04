package com.leetjourney.user_service.test_support;

import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.mysql.MySQLContainer;

public abstract class MySqlTestContainersBase {
    @ServiceConnection
    @Container
    static MySQLContainer mysql = new MySQLContainer("mysql:latest")
            .withDatabaseName("home_energy_tracker")
            .withUsername("root")
            .withPassword("password");
}
