package com.yandex.disk.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class TestConfig {

    private static final String TOKEN;

    static {
        String token = System.getenv("YANDEX_DISK_TOKEN");

        if (token == null || token.isBlank()) {
            token = loadTokenFromProperties();
        }

        if (token == null || token.isBlank()) {
            throw new IllegalStateException(
                    "YANDEX_DISK_TOKEN не найден. Установите переменную окружения\n" +
                            "или создайте файл src/test/resources/config.properties с содержимым:\n" +
                            "token=ваш_токен"
            );
        }

        TOKEN = token;
    }

    private static String loadTokenFromProperties() {
        Properties props = new Properties();
        try (InputStream input = TestConfig.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input != null) {
                props.load(input);
                return props.getProperty("YANDEX_DISK_TOKEN");
            }
        } catch (IOException ignored) {

        }
        return null;
    }

    public static String getToken() {
        return TOKEN;
    }
}
