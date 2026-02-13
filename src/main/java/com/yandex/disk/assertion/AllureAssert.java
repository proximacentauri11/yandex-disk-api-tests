package com.yandex.disk.assertion;

import io.qameta.allure.Step;
import io.restassured.response.Response;

public class AllureAssert {

    @Step("Проверка статус кода")
    public static void assertStatusCode(Response response, int expected) {
        assertEquals(expected, response.statusCode(),
                String.format("Ожидался статус %d, получен %d. Body: %s",
                        expected, response.statusCode(), response.asString()));
    }

    @Step("Проверка что объект не null: {message}")
    public static void assertNotNull(Object obj, String message) {
        org.junit.jupiter.api.Assertions.assertNotNull(obj, message);
    }

    @Step("Проверка равенства: {message}")
    public static void assertEquals(Object expected, Object actual, String message) {
        org.junit.jupiter.api.Assertions.assertEquals(expected, actual, message);
    }

    @Step("Проверка что значение поля {fieldName} равно {expected}")
    public static void assertFieldEquals(Response response, String fieldName, Object expected) {
        Object actual = response.jsonPath().get(fieldName);
        org.junit.jupiter.api.Assertions.assertEquals(expected, actual,
                String.format("Поле '%s' = %s, ожидалось %s", fieldName, actual, expected));
    }

    @Step("Проверка что условие true: {message}")
    public static void assertTrue(boolean condition, String message) {
        org.junit.jupiter.api.Assertions.assertTrue(condition, message);
    }

    @Step("Проверка что ресурс существует")
    public static void assertResourceExists(Response response, String path) {
        assertEquals(200, response.statusCode(),
                "Ресурс не существует: " + path);
    }

    @Step("Проверка что ресурс удален")
    public static void assertResourceDeleted(Response response, String path) {
        assertEquals(404, response.statusCode(),
                "Ресурс все еще существует: " + path);
    }

    @Step("Проверка типа ресурса")
    public static void assertResourceType(Response response, String expectedType) {
        String actualType = response.jsonPath().getString("type");
        assertEquals(expectedType, actualType,
                String.format("Ожидался тип %s, получен %s", expectedType, actualType));
    }

    @Step("Проверка что поле не null")
    public static void assertFieldNotNull(Response response, String fieldName) {
        Object value = response.jsonPath().get(fieldName);
        assertNotNull(value,
                String.format("Поле '%s' отсутствует. Body: %s",
                        fieldName, response.asString()));
    }

    @Step("Проверка что значение поля > {minValue}")
    public static void assertFieldGreaterThan(Response response, String fieldName, long minValue) {
        long actualValue = response.jsonPath().getLong(fieldName);
        assertTrue(actualValue > minValue,
                String.format("Поле '%s' = %d, ожидалось > %d",
                        fieldName, actualValue, minValue));
    }

    @Step("Проверка что значение поля >= {minValue}")
    public static void assertFieldGreaterThanOrEqual(Response response, String fieldName, long minValue) {
        long actualValue = response.jsonPath().getLong(fieldName);
        assertTrue(actualValue >= minValue,
                String.format("Поле '%s' = %d, ожидалось >= %d",
                        fieldName, actualValue, minValue));
    }
}
