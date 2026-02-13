package com.yandex.disk.tests;

import com.yandex.disk.client.DiskApiClient;
import com.yandex.disk.assertion.AllureAssert;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

@Epic("Яндекс.Диск API")
@Feature("Копирование и перемещение")
@DisplayName("Тесты копирования и перемещения папок")
public class CopyMoveTest {

    private DiskApiClient client;
    private String sourceFolder;
    private String targetFolder;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        client = new DiskApiClient();

        long timestamp = System.currentTimeMillis();
        sourceFolder = "disk:/test-source-" + timestamp;
        targetFolder = "disk:/test-target-" + timestamp;

        Allure.step("Создаем исходную папку: " + sourceFolder, () -> {
            Response createResponse = client.createFolder(sourceFolder);
            AllureAssert.assertStatusCode(createResponse, 201);
        });
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void tearDown() {
        if (client != null) {
            Allure.step("Очистка тестовых данных", () -> {
                Allure.step("Удаление исходной папки: " + sourceFolder, () -> {
                    client.deleteResource(sourceFolder, true);
                });
                Allure.step("Удаление целевой папки: " + targetFolder, () -> {
                    client.deleteResource(targetFolder, true);
                });
            });
        }
    }

    @Test
    @Story("Копирование")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Копирование пустой папки")
    @Description("Проверяем что пустую папку можно скопировать")
    public void testCopyEmptyFolder() {
        Allure.step("Копируем папку", () -> {
            Response copyResponse = client.copyResource(sourceFolder, targetFolder, false);
            AllureAssert.assertStatusCode(copyResponse, 201);
        });

        Allure.step("Проверяем что копия создалась", () -> {
            Response getResponse = client.getResource(targetFolder);
            AllureAssert.assertResourceExists(getResponse, targetFolder);
        });
    }

    @Test
    @Story("Перемещение")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Перемещение пустой папки")
    @Description("Проверяем что папку можно переместить через копирование и удаление")
    public void testMoveEmptyFolder() {
        Allure.step("Копируем папку в целевое место", () -> {
            Response copyResponse = client.copyResource(sourceFolder, targetFolder, false);
            AllureAssert.assertStatusCode(copyResponse, 201);
        });

        Allure.step("Проверяем что копия создалась", () -> {
            Response getNewResponse = client.getResource(targetFolder);
            AllureAssert.assertResourceExists(getNewResponse, targetFolder);
        });

        Allure.step("Удаляем оригинал", () -> {
            Response deleteResponse = client.deleteResource(sourceFolder, true);
            AllureAssert.assertStatusCode(deleteResponse, 204);
        });

        Allure.step("Проверяем что оригинал удален", () -> {
            Response getOldResponse = client.getResource(sourceFolder);
            AllureAssert.assertResourceDeleted(getOldResponse, sourceFolder);
        });
    }

    @Test
    @Story("Копирование")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Копирование с перезаписью")
    @Description("Проверяем что файл/папку можно скопировать с overwrite=true")
    public void testCopyWithOverwrite() {
        Allure.step("Копируем с перезаписью", () -> {
            Response copyResponse = client.copyResource(sourceFolder, targetFolder, true);
            AllureAssert.assertStatusCode(copyResponse, 201);
        });

        Allure.step("Проверяем что папка скопировалась", () -> {
            Response getResponse = client.getResource(targetFolder);
            AllureAssert.assertResourceExists(getResponse, targetFolder);
            AllureAssert.assertResourceType(getResponse, "dir");
        });
    }

    @Test
    @Story("Обработка ошибок")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Копирование несуществующего ресурса")
    @Description("Проверяем что при копировании несуществующей папки возвращается 404")
    public void testCopyNonExistentResource() {
        String nonExistent = "disk:/non-existent-" + System.currentTimeMillis();

        Allure.step("Пытаемся скопировать несуществующую папку", () -> {
            Response copyResponse = client.copyResource(nonExistent, targetFolder, false);
            AllureAssert.assertStatusCode(copyResponse, 404);
        });
    }
}
