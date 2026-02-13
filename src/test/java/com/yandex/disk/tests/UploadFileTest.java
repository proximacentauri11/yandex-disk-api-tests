package com.yandex.disk.tests;

import com.yandex.disk.client.DiskApiClient;
import com.yandex.disk.model.Link;
import com.yandex.disk.assertion.AllureAssert;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

@Epic("Яндекс.Диск API")
@Feature("Загрузка файлов")
@DisplayName("Тесты загрузки файлов")
public class UploadFileTest {

    private DiskApiClient client;
    private String testFilePath;
    private String testFolderPath;

    @BeforeEach
    @Step("Подготовка тестовой папки")
    public void setUp() {
        client = new DiskApiClient();

        long timestamp = System.currentTimeMillis();
        testFolderPath = "disk:/test-upload-folder-" + timestamp;
        testFilePath = testFolderPath + "/test-file.txt";

        Allure.step("Создаем тестовую папку: " + testFolderPath, () -> {
            Response createFolder = client.createFolder(testFolderPath);
            AllureAssert.assertStatusCode(createFolder, 201);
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
    @Story("Получение ссылки")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Получение ссылки для загрузки файла")
    @Description("Проверяем что GET /disk/resources/upload возвращает валидную ссылку")
    public void testGetUploadLink() {
        Allure.step("Удаляем файл если он существовал", () -> {
            client.deleteResource(testFilePath, true);
        });

        Allure.step("Запрашиваем ссылку для загрузки", () -> {
            Response uploadLinkResponse = client.getUploadLink(testFilePath, true);
            AllureAssert.assertStatusCode(uploadLinkResponse, 200);
        });

        Allure.step("Проверяем структуру ответа", () -> {
            Response uploadLinkResponse = client.getUploadLink(testFilePath, true);
            Link link = uploadLinkResponse.as(Link.class);

            AllureAssert.assertNotNull(link.getHref(), "Ссылка для загрузки не должна быть null");
            AllureAssert.assertEquals("PUT", link.getMethod(), "Метод должен быть PUT");
        });
    }

    @Test
    @Story("Обработка ошибок")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Загрузка в несуществующую папку")
    @Description("Проверяем что при загрузке в несуществующую папку возвращается 409")
    public void testUploadToNonExistentFolder() {
        String nonExistentPath = "disk:/non-existent-" + System.currentTimeMillis() + "/file.txt";

        Allure.step("Запрашиваем ссылку для загрузки в несуществующую папку", () -> {
            Response uploadLinkResponse = client.getUploadLink(nonExistentPath, false);
            AllureAssert.assertStatusCode(uploadLinkResponse, 409);
        });
    }
}
