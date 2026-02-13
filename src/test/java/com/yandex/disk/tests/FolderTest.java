package com.yandex.disk.tests;

import com.yandex.disk.client.DiskApiClient;
import com.yandex.disk.assertion.AllureAssert;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

@Epic("Яндекс.Диск API")
@Feature("Папки")
@DisplayName("Тесты операций с папками")
public class FolderTest {

    private DiskApiClient client;
    private String testFolderPath;

    @BeforeEach
    @Step("Подготовка тестовой папки")
    public void setUp() {
        client = new DiskApiClient();

        String folderName = "folder-test-" + System.currentTimeMillis();
        testFolderPath = "disk:/" + folderName;

        Allure.step("Создаем тестовую папку: " + testFolderPath, () -> {
            Response createResponse = client.createFolder(testFolderPath);
            AllureAssert.assertStatusCode(createResponse, 201);
        });
    }

    @AfterEach
    @Step("Очистка тестовых данных")
    public void tearDown() {
        if (client != null) {
            Allure.step("Удаляем тестовую папку: " + testFolderPath, () -> {
                client.deleteResource(testFolderPath, true);
            });
        }
    }

    @Test
    @Story("Создание папок")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Создание новой папки")
    @Description("Проверяем что папка успешно создается и доступна на диске")
    public void testCreateFolder() {
        Allure.step("Проверяем что папка существует", () -> {
            Response getResponse = client.getResource(testFolderPath);
            AllureAssert.assertResourceExists(getResponse, testFolderPath);
            AllureAssert.assertResourceType(getResponse, "dir");
        });
    }

    @Test
    @Story("Создание папок")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Создание папки по существующему пути")
    @Description("Проверяем что нельзя создать папку там, где уже есть ресурс")
    public void testCreateFolderAlreadyExists() {
        Allure.step("Пытаемся создать папку по уже существующему пути", () -> {
            Response createResponse = client.createFolder(testFolderPath);
            AllureAssert.assertStatusCode(createResponse, 409);
        });
    }

    @Test
    @Story("Удаление папок")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Удаление существующей папки")
    @Description("Проверяем что папку можно удалить")
    public void testDeleteFolder() {
        Allure.step("Удаляем папку", () -> {
            Response deleteResponse = client.deleteResource(testFolderPath, true);
            AllureAssert.assertStatusCode(deleteResponse, 204);
        });

        Allure.step("Проверяем что папка удалена", () -> {
            Response getResponse = client.getResource(testFolderPath);
            AllureAssert.assertResourceDeleted(getResponse, testFolderPath);
        });
    }

    @Test
    @Story("Получение информации")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Получение информации о существующей папке")
    @Description("Проверяем что можно получить метаинформацию о папке")
    public void testGetFolderInfo() {
        Allure.step("Получаем информацию о папке", () -> {
            Response getResponse = client.getResource(testFolderPath);
            AllureAssert.assertResourceExists(getResponse, testFolderPath);
            AllureAssert.assertResourceType(getResponse, "dir");

            AllureAssert.assertFieldNotNull(getResponse, "name");
            AllureAssert.assertFieldNotNull(getResponse, "path");
            AllureAssert.assertFieldNotNull(getResponse, "created");
            AllureAssert.assertFieldNotNull(getResponse, "modified");
        });
    }
}
