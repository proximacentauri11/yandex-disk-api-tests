package com.yandex.disk.config;

public class ProjectConfig {

    private static final String BASE_URL = "https://cloud-api.yandex.net";
    private static final String API_VERSION = "v1";

    private ProjectConfig() {
    }

    public static String getBaseUrl() {
        return BASE_URL;
    }

    public static String getApiVersion() {
        return API_VERSION;
    }
}
