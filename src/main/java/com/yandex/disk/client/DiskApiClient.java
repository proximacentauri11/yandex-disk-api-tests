package com.yandex.disk.client;

import com.yandex.disk.config.ProjectConfig;
import com.yandex.disk.config.TestConfig;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.nio.charset.StandardCharsets;

import static io.restassured.RestAssured.given;

public class DiskApiClient {

    private final RequestSpecification spec;

    public DiskApiClient() {
        this.spec = given()
                .baseUri(ProjectConfig.getBaseUrl())
                .basePath("/" + ProjectConfig.getApiVersion())
                .header("Authorization", "OAuth " + TestConfig.getToken())
                .contentType("application/json")
                .urlEncodingEnabled(false);
    }

    private RequestSpecification baseSpec() {
        return given()
                .baseUri(ProjectConfig.getBaseUrl())
                .basePath("/" + ProjectConfig.getApiVersion())
                .header("Authorization", "OAuth " + TestConfig.getToken())
                .contentType("application/json")
                .urlEncodingEnabled(false);
    }

    public Response getDiskInfo() {
        return spec
                .when()
                .get("/disk")
                .then()
                .extract()
                .response();
    }

    public Response getResource(String path) {
        return spec
                .queryParam("path", encode(path))
                .when()
                .get("/disk/resources")
                .then()
                .extract()
                .response();
    }

    public Response createFolder(String path) {
        return spec
                .queryParam("path", encode(path))
                .when()
                .put("/disk/resources")
                .then()
                .extract()
                .response();
    }

    public Response deleteResource(String path, boolean permanently) {
        return spec
                .queryParam("path", encode(path))
                .queryParam("permanently", permanently)
                .when()
                .delete("/disk/resources")
                .then()
                .extract()
                .response();
    }

    public Response getUploadLink(String path, boolean overwrite) {
        return spec
                .queryParam("path", path)
                .queryParam("overwrite", overwrite)
                .when()
                .get("/disk/resources/upload")
                .then()
                .extract()
                .response();
    }

    public Response copyResource(String from, String to, boolean overwrite) {
        return given()
                .baseUri(ProjectConfig.getBaseUrl())
                .basePath("/" + ProjectConfig.getApiVersion())
                .header("Authorization", "OAuth " + TestConfig.getToken())
                .contentType("application/json")
                .urlEncodingEnabled(false)
                .queryParam("from", encode(from))
                .queryParam("path", encode(to))
                .queryParam("overwrite", overwrite)
                .when()
                .post("/disk/resources/copy")
                .then()
                .extract()
                .response();
    }

    public Response getFilesList(int limit, String mediaType) {
        return given()
                .spec(baseSpec())
                .queryParam("limit", limit)
                .queryParam("media_type", mediaType)
                .when()
                .get("/disk/resources/files")
                .then()
                .extract()
                .response();
    }

    public Response getFilesList(int limit, int offset, String mediaType) {
        return given()
                .spec(baseSpec())
                .queryParam("limit", limit)
                .queryParam("offset", offset)
                .queryParam("media_type", mediaType)
                .when()
                .get("/disk/resources/files")
                .then()
                .extract()
                .response();
    }

    private String encode(String path) {
        try {
            return java.net.URLEncoder.encode(path, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка кодирования пути: " + path, e);
        }
    }
}
