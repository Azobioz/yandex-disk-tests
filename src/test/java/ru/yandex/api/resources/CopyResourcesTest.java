package ru.yandex.api.resources;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.yandex.api.BaseAPI;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class CopyResourcesTest {

    private static final BaseAPI baseAPI = new BaseAPI();
    private final String folderName1 = "TestFolder1_" + System.currentTimeMillis();
    private final String folderName2 = "TestFolder2_" + System.currentTimeMillis();

    @Test
    @DisplayName("""
            Порядок:
            PUT /v1/disk/resources?path=TestFolder1 200
            PUT /v1/disk/resources?path=TestFolder2 200
            POST /v1/disk/resources/upload?path=TestFolder1/image1&url={url} 202
            GET /v1/disk/operations/{operation_id} 200
            POST /v1/disk/resources/copy?from=TestFolder1/image1&path=TestFolder2/copiedImage1 201
            GET /v1/disk/resources/files 200
            DELETE /v1/disk/resources?path=TestFolder1 202
            GET /v1/disk/operations/{operation_id} 200
            DELETE /v1/disk/resources?path=TestFolder2 202
            GET /v1/disk/operations/{operation_id} 200
            """)
    public void copyImageFromOneFolderToAnotherAndCheckIfCopyExists() throws InterruptedException {
        //Создание папки TestFolder1
        given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .queryParam("path", folderName1)
                .accept(ContentType.JSON)

                .when()
                .put("/resources")

                .then()
                .statusCode(201);

        //Создание папки TestFolder2
        given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .queryParam("path", folderName2)
                .accept(ContentType.JSON)

                .when()
                .put("/resources")

                .then()
                .statusCode(201);

        //Загрузка изображения в папку TestFolder1
        String operationIdForUploadProcess = given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .queryParams("path", folderName1 + "/image1", "url", "https://images.unsplash.com/photo-1529778873920-4da4926a72c2?fm=jpg&q=60&w=3000&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxzZWFyY2h8Mnx8Y3V0ZSUyMGNhdHxlbnwwfHwwfHx8MA%3D%3D")
                .accept(ContentType.JSON)

                .when()
                .post("/resources/upload")

                .then()
                .statusCode(202)
                .extract()
                .path("href").toString().replaceFirst(".*/", "");

        //Проверка статуса операции удаления папки TestFolder
        baseAPI.waitForOperationSuccess(operationIdForUploadProcess, 30, 1000);

        //Копирование изображения из папки TestFolder1 в папку TestFolder2
        given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .queryParams("from", folderName1 + "/image1", "path", folderName2 + "/copiedImage1")
                .accept(ContentType.JSON)

                .when()
                .post("/resources/copy")

                .then()
                .statusCode(201);

        //Проверка наличия скопированного изображения в папке TestFolder2
        given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .accept(ContentType.JSON)

                .when()
                .get("/resources/files")

                .then()
                .body("items.path", hasItem(equalTo("disk:/" + folderName2 + "/copiedImage1")))
                .statusCode(200);

        //Удаление папки TestFolder1
        String operationIdForTestFolder1 = given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .accept(ContentType.JSON)
                .queryParams("path", folderName1, "permanently", true)

                .when()
                .delete("/resources")

                .then()
                .statusCode(202)
                .extract()
                .path("href").toString().replaceFirst(".*/", "");

        //Проверка статуса операции удаления папки TestFolder1
        baseAPI.waitForOperationSuccess(operationIdForTestFolder1, 30, 1000);

        //Удаление папки TestFolder2
        String operationIdForTestFolder2 = given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .accept(ContentType.JSON)
                .queryParams("path", folderName2, "permanently", true)

                .when()
                .delete("/resources")

                .then()
                .statusCode(202)
                .extract()
                .path("href").toString().replaceFirst(".*/", "");

        //Проверка статуса операции удаления папки TestFolder2
        baseAPI.waitForOperationSuccess(operationIdForTestFolder2, 30, 1000);

    }




}
