package com.yandex.disk.tests;

import com.yandex.disk.client.DiskApiClient;
import com.yandex.disk.assertion.AllureAssert;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@Epic("Яндекс.Диск API")
@Feature("Информация о диске")
@DisplayName("Тесты GET /v1/disk")
public class DiskInfoTest {

    private final DiskApiClient client = new DiskApiClient();

    @Test
    @Story("Базовые проверки")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Успешное получение информации о диске")
    @Description("Проверяем что GET /v1/disk возвращает 200 и тело ответа не пустое")
    public void testGetDiskInfoSuccess() {
        Allure.step("Отправляем запрос GET /disk", () -> {
            Response response = client.getDiskInfo();

            AllureAssert.assertStatusCode(response, 200);
            Allure.step("Проверяем что тело ответа не пустое", () -> {
                assertNotNull(response.getBody(), "Тело ответа не должно быть пустым");
            });
        });
    }

    @Test
    @Story("Проверка полей")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Проверка обязательных полей")
    @Description("Убеждаемся что все обязательные поля присутствуют в ответе")
    public void testGetDiskInfoHasRequiredFields() {
        Allure.step("Отправляем запрос GET /disk", () -> {
            Response response = client.getDiskInfo();

            AllureAssert.assertStatusCode(response, 200);

            Allure.step("Проверяем наличие обязательных полей", () -> {
                AllureAssert.assertFieldNotNull(response, "total_space");
                AllureAssert.assertFieldNotNull(response, "used_space");
                AllureAssert.assertFieldNotNull(response, "trash_size");
                AllureAssert.assertFieldNotNull(response, "system_folders");
            });
        });
    }

    @Test
    @Story("Проверка значений")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Проверка корректности значений")
    @Description("Проверяем что значения полей соответствуют бизнес-логике")
    public void testGetDiskInfoValuesArePositive() {
        Allure.step("Отправляем запрос GET /disk", () -> {
            Response response = client.getDiskInfo();

            AllureAssert.assertStatusCode(response, 200);

            Allure.step("Проверяем что значения полей корректны", () -> {
                AllureAssert.assertFieldGreaterThan(response, "total_space", 0);
                AllureAssert.assertFieldGreaterThanOrEqual(response, "used_space", 0);
                AllureAssert.assertFieldGreaterThanOrEqual(response, "trash_size", 0);
            });
        });
    }

    @Test
    @Story("Системные папки")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Проверка наличия системных папок")
    @Description("Проверяем что в ответе присутствуют ссылки на системные папки")
    public void testGetDiskInfoSystemFolders() {
        Allure.step("Отправляем запрос GET /disk", () -> {
            Response response = client.getDiskInfo();

            AllureAssert.assertStatusCode(response, 200);

            Allure.step("Проверяем наличие системных папок", () -> {
                AllureAssert.assertFieldNotNull(response, "system_folders.applications");
                AllureAssert.assertFieldNotNull(response, "system_folders.downloads");
            });
        });
    }
}
