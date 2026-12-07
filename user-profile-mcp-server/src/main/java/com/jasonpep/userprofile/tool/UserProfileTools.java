package com.jasonpep.userprofile.tool;

import com.jasonpep.userprofile.service.UserProfileService;
import com.jasonpep.userprofile.vo.UserProfileVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

/**
 * MCP tools exposing user profile lookup over STDIO.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserProfileTools {

    private final UserProfileService userProfileService;

    @McpTool(name = "get_user_profile",
            description = "Look up a user profile by user id. Returns the user's name, email, department and job title.")
    public UserProfileVO getUserProfile(
            @McpToolParam(description = "Stable user identifier, e.g. u-1001", required = true) String userId) {
        log.info("UserProfile[{}] lookup requested.", userId);
        return userProfileService.getProfile(userId);
    }
}