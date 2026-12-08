package com.cliniccare.common.constant;

public final class AppConstants {

    private AppConstants() {
    }

    public static final String API_V1_PREFIX = "/api/v1";
    public static final String AUTH_BASE_PATH = API_V1_PREFIX + "/auth";
    public static final String AI_BASE_PATH = API_V1_PREFIX + "/ai";

    public static final String UTC_TIMEZONE = "UTC";
    public static final String CLINIC_TIMEZONE = "Asia/Ho_Chi_Minh";

    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";

    public static final int DEFAULT_PAGE_NUMBER = 0;
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;
}
