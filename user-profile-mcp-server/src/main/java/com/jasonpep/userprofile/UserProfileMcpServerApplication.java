package com.jasonpep.userprofile;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the user profile MCP server (STDIO transport).
 */
@SpringBootApplication
public class UserProfileMcpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserProfileMcpServerApplication.class, args);
    }
}