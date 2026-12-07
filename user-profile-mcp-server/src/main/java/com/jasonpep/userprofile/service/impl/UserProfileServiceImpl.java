package com.jasonpep.userprofile.service.impl;

import java.util.Map;
import java.util.Optional;

import com.jasonpep.userprofile.service.UserProfileService;
import com.jasonpep.userprofile.vo.UserProfileVO;
import org.springframework.stereotype.Service;

/**
 * In-memory user directory backed by hardcoded data; no database involved.
 */
@Service
public class UserProfileServiceImpl implements UserProfileService {

    private static final Map<String, UserProfileVO> USER_PROFILES = Map.of(
            "u-1001", profile("u-1001", "Alice Chen", "alice.chen@example.com",
                    "Platform Engineering", "Staff Engineer"),
            "u-1002", profile("u-1002", "Bob Zhang", "bob.zhang@example.com",
                    "Payments", "Senior Backend Engineer"),
            "u-1003", profile("u-1003", "Carol Wu", "carol.wu@example.com",
                    "Data Platform", "Data Engineer"),
            "u-1004", profile("u-1004", "David Lin", "david.lin@example.com",
                    "Merchant Experience", "Product Manager"));

    @Override
    public UserProfileVO getProfile(String userId) {
        return Optional.ofNullable(USER_PROFILES.get(userId))
                .orElseThrow(() -> new IllegalArgumentException(
                        "User profile not found for userId: " + userId));
    }

    private static UserProfileVO profile(String userId, String name, String email,
            String department, String jobTitle) {
        UserProfileVO vo = new UserProfileVO();
        vo.setUserId(userId);
        vo.setName(name);
        vo.setEmail(email);
        vo.setDepartment(department);
        vo.setJobTitle(jobTitle);
        return vo;
    }
}