package ru.yandex.api.public_resources;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.yandex.api.BaseAPI;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class SavePublicResourceInDownloadFolderTest {

    private static final BaseAPI baseAPI = new BaseAPI();
    private final String folderName = "TestFolder_" + System.currentTimeMillis();

    @Test
    @DisplayName("""
            Порядок:
            PUT /v1/disk/resources?path=TestFolder 201
            POST /v1/disk/resources/upload?path=TestFolder/image&url={url
            GET /v1/disk/operations/{operation_id} 200
            PUT /v1/disk/resources/publish?path=TestFolder 200
            GET /v1/disk/resources/public?path=TestFolder 200
            GET /v1/disk/public/resources/download?public_key={public_url} 200
            DELETE /v1/disk/resources?path=TestFolder 202
            GET /v1/disk/operations/{operation_id} 200
            """)
    public void savePublicResourceInDownloadFolder() throws InterruptedException {

        //Создание папки TestFolder
        RestAssured.given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .queryParam("path", folderName)
                .accept("application/json")

                .when()
                .put("/resources")

                .then()
                .statusCode(201);

        //Загрузка изображения в папку TestFolder под названием image
        String operationIdForUploadProcess = given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .queryParams("path", folderName + "/image", "url", "https://images.unsplash.com/photo-1529778873920-4da4926a72c2?fm=jpg&q=60&w=3000&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxzZWFyY2h8Mnx8Y3V0ZSUyMGNhdHxlbnwwfHwwfHx8MA%3D%3D")
                .accept(ContentType.JSON)

                .when()
                .post("/resources/upload")

                .then()
                .statusCode(202)
                .extract()
                .path("href").toString().replaceFirst(".*/", "");

        //Проверка статуса операции загрузки изображения в папку TestFolder
        baseAPI.waitForOperationSuccess(operationIdForUploadProcess, 60, 1000);

        //Публикация папки TestFolder
        given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .queryParams("path", folderName)
                .accept(ContentType.JSON)

                .when()
                .put("/resources/publish")

                .then()
                .statusCode(200);

        //Получение публичного URL папки TestFolder
        String publicUrl = given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .queryParams("path", folderName)
                .accept(ContentType.JSON)

                .when()
                .get("/resources/public")

                .then()
                .body("items.public_url", not(empty()))
                .statusCode(200)
                .extract()
                .path("items.public_url").toString().replace("[", "").replace("]", "");

        //Сохранение публичного ресурса в папку загрузки
        String linkToOperation = given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .queryParams("public_key", publicUrl)
                .accept(ContentType.JSON)

                .when()
                .post("/public/resources/save-to-disk")

                .then()
                .statusCode(202)
                .extract()
                .path("href").toString().replaceFirst(".*/", "");

        String operationId = linkToOperation.replaceFirst(".*/", "");

        //Проверка, что процесс сохранения публичного ресурса в папку загрузки прошел успешно
        baseAPI.waitForOperationSuccess(operationId, 60, 1000);

        //Удаление ресурса из папки загрузки
        given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .accept(ContentType.JSON)
                .queryParam("path", "Загрузки/" + folderName + "/image", "permanently", true)

                .when()
                .delete("/resources")

                .then()
                .statusCode(204);

        //Удаление папки TestFolder
        String operationIdForTestFolder = given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .accept(ContentType.JSON)
                .queryParam("path", folderName, "permanently", true)

                .when()
                .delete("/resources")

                .then()
                .statusCode(202)
                .extract()
                .path("href").toString().replaceFirst(".*/", "");

        //Проверка статуса операции удаления папки TestFolder
        baseAPI.waitForOperationSuccess(operationIdForTestFolder, 30, 1000);
    }
}
