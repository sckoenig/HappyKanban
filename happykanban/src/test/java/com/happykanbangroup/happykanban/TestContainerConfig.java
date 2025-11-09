package com.happykanbangroup.happykanban;

import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;

import java.time.Duration;

public class TestContainerConfig {

    @Container
    public static final MySQLContainer<?> MY_SQL_CONTAINER =
            new MySQLContainer<>("mysql:8.0.34")
                    .withDatabaseName("test")
                    .withUsername("test")
                    .withPassword("test")
                    .withReuse(true)
                    .withStartupTimeout(Duration.ofMinutes(5));

    static {
        MY_SQL_CONTAINER.start();
    }

}