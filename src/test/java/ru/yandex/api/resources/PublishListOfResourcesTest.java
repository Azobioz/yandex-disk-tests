package ru.yandex.api.resources;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.yandex.api.BaseAPI;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class PublishListOfResourcesTest {

    private static final BaseAPI baseAPI = new BaseAPI();
    private final String folderName = "TestFolder_" + System.currentTimeMillis();

    @Test
    @DisplayName(""" 
            Порядок:
            PUT /v1/disk/resources?path=TestFolder 201
            POST /v1/disk/resources/upload?path=TestFolder/image1&url={url} 202
            GET /v1/disk/operations/{operation_id} 200
            POST /v1/disk/resources/upload?path=TestFolder/image2&url={url} 202
            GET /v1/disk/operations/{operation_id} 200
            PUT /v1/disk/resources/publish?path=TestFolder 200
            GET /v1/disk/resources/public?path=TestFolder 200
            PUT /v1/disk/resources/unpublish?path=TestFolder 200
            GET /v1/disk/resources/public?path=TestFolder 200
            DELETE /v1/disk/resources?path=TestFolder 202
            GET /v1/disk/operations/{operation_id} 200
            """)
    public void postFilesAndFoldersToPublicAndCheckIfTheyArePublicAndThenUnpublish() throws InterruptedException {

        //Создание папки TestFolder
        given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .queryParam("path", folderName)
                .accept(ContentType.JSON)

                .when()
                .put("/resources")

                .then()
                .statusCode(201);

        //Загрузка изображения в папку TestFolder под названием image1
        String operationIdForUploadProcess = given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .queryParams("path", folderName + "/image1", "url", "https://images.unsplash.com/photo-1529778873920-4da4926a72c2?fm=jpg&q=60&w=3000&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxzZWFyY2h8Mnx8Y3V0ZSUyMGNhdHxlbnwwfHwwfHx8MA%3D%3D")
                .accept(ContentType.JSON)

                .when()
                .post("/resources/upload")

                .then()
                .statusCode(202)
                .extract()
                .path("href").toString().replaceFirst(".*/", "");

        //Проверка статуса операции загрузки изображения в папку TestFolder
        baseAPI.waitForOperationSuccess(operationIdForUploadProcess, 30, 1000);

        //Загрузка изображения в папку TestFolder под названием image2
        operationIdForUploadProcess = given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .queryParams("path", folderName + "/image2", "url", "https://images.unsplash.com/photo-1529778873920-4da4926a72c2?fm=jpg&q=60&w=3000&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxzZWFyY2h8Mnx8Y3V0ZSUyMGNhdHxlbnwwfHwwfHx8MA%3D%3D")
                .accept(ContentType.JSON)

                .when()
                .post("/resources/upload")

                .then()
                .statusCode(202)
                .extract()
                .path("href").toString().replaceFirst(".*/", "");

        //Проверка статуса операции загрузки изображения в папку TestFolder
        baseAPI.waitForOperationSuccess(operationIdForUploadProcess, 30, 1000);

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

        //Проверка, что папка TestFolder опубликована
        given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .queryParams("path", folderName)
                .accept(ContentType.JSON)

                .when()
                .get("/resources/public")

                .then()
                .body("items", not(empty()))
                .statusCode(200);

        //Отменить публикацию папки TestFolder
        given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .queryParams("path", folderName)
                .accept(ContentType.JSON)

                .when()
                .put("/resources/unpublish")

                .then()
                .statusCode(200);

        //Проверить, что папка TestFolder не опубликована
        given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .queryParams("path", folderName)
                .accept(ContentType.JSON)

                .when()
                .get("/resources/public")

                .then()
                .body("items", empty())
                .statusCode(200);

        //Удаление папки TestFolder
        String operationIdForTestFolder = given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .accept(ContentType.JSON)
                .queryParams("path", folderName, "permanently", true)

                .when()
                .delete("/resources")

                .then()
                .statusCode(202)
                .extract()
                .path("href").toString().replaceFirst(".*/", "");

        //Проверка статуса процесса удаления папки TestFolder
        baseAPI.waitForOperationSuccess(operationIdForTestFolder, 30, 1000);

    }


}
