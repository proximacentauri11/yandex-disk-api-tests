package com.yandex.disk.tests;

import com.yandex.disk.client.DiskApiClient;
import com.yandex.disk.assertion.AllureAssert;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

@Epic("Яндекс.Диск API")
@Feature("Плоский список файлов")
@DisplayName("Тесты GET /disk/resources/files")
public class FilesListTest {

    private final DiskApiClient client = new DiskApiClient();

    @ParameterizedTest(name = "Лимит = {0}")
    @ValueSource(ints = {1, 5, 10, 20, 50})
    @Story("Пагинация")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Получение списка файлов с разными лимитами")
    @Description("Проверяем что параметр limit работает корректно")
    public void testFilesListWithDifferentLimits(int limit) {
        Allure.step("Запрашиваем список файлов с limit=" + limit, () -> {
            Response response = client.getFilesList(limit, null);

            AllureAssert.assertStatusCode(response, 200);
            AllureAssert.assertFieldEquals(response, "limit", limit);

            int itemsSize = response.jsonPath().getList("items").size();
            AllureAssert.assertTrue(itemsSize <= limit,
                    "Количество элементов (" + itemsSize + ") не превышает лимит (" + limit + ")");
        });
    }

    @ParameterizedTest(name = "offset={0}, limit={1}")
    @CsvSource({
            "0, 5",
            "5, 5",
            "10, 10",
            "0, 20"
    })
    @Story("Пагинация")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Пагинация с offset и limit")
    @Description("Проверяем совместную работу параметров offset и limit")
    public void testFilesListPagination(int offset, int limit) {
        Allure.step(String.format("Запрашиваем список файлов с offset=%d, limit=%d", offset, limit), () -> {
            Response response = client.getFilesList(limit, offset, null);

            AllureAssert.assertStatusCode(response, 200);
            AllureAssert.assertFieldEquals(response, "limit", limit);
            AllureAssert.assertFieldEquals(response, "offset", offset);
        });
    }

    @ParameterizedTest(name = "Поле = {0}")
    @ValueSource(strings = {"name", "path", "created", "modified", "size", "mime_type"})
    @Story("Структура ответа")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Проверка обязательных полей у файлов")
    @Description("Убеждаемся что каждый файл содержит все обязательные поля")
    public void testFilesListRequiredFields(String fieldName) {
        Response response = client.getFilesList(5, null);

        AllureAssert.assertStatusCode(response, 200);

        Allure.step("Проверяем поле '" + fieldName + "' у первого файла", () -> {
            var items = response.jsonPath().getList("items");
            if (!items.isEmpty()) {
                Object value = response.jsonPath().get("items[0]." + fieldName);
                AllureAssert.assertNotNull(value, "Поле " + fieldName + " не должно быть null");
            }
        });
    }
}
