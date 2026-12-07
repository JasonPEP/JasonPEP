package com.jasonpep.userprofile.vo;

import lombok.Data;

/**
 * User profile returned by the get_user_profile tool.
 */
@Data
public class UserProfileVO {

    /** Stable user identifier, e.g. u-1001. */
    private String userId;

    /** Full name of the user. */
    private String name;

    /** Corporate email address. */
    private String email;

    /** Department the user belongs to. */
    private String department;

    /** Job title within the department. */
    private String jobTitle;
}