package com.jasonpep.userprofile.service;

import com.jasonpep.userprofile.vo.UserProfileVO;

/**
 * Lookup service for user profiles.
 */
public interface UserProfileService {

    /**
     * Returns the profile of the given user.
     *
     * @param userId stable user identifier
     * @return the matching user profile
     * @throws IllegalArgumentException if no profile exists for the given userId
     */
    UserProfileVO getProfile(String userId);
}