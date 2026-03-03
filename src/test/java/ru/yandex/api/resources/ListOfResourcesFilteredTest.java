package ru.yandex.api.resources;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.yandex.api.BaseAPI;

import static io.restassured.RestAssured.baseURI;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;


public class ListOfResourcesFilteredTest {

    private static final BaseAPI baseAPI = new BaseAPI();
    private static final String folderName = "TestFolder_" + System.currentTimeMillis();

    @Test
    @DisplayName("""
            Порядок:
            PUT /v1/disk/resources?path=TestFolder 201
            POST /v1/disk/resources/upload?path=TestFolder/imageA&url={url} 202
            GET /v1/disk/operations/{operation_id} 200
            POST /v1/disk/resources/upload?path=TestFolder/imageB&url={url} 202
            GET /v1/disk/operations/{operation_id} 200
            POST /v1/disk/resources/upload?path=TestFolder/imageC&url={url} 202
            GET /v1/disk/operations/{operation_id} 200
            POST /v1/disk/resources/upload?path=TestFolder/imageD&url={url} 202
            GET /v1/disk/operations/{operation_id} 200
            GET /v1/disk/resources/files 200
            GET /v1/disk/resources/last-uploaded 200
            DELETE /v1/disk/resources?path=TestFolder 202
            GET /v1/disk/operations/{operation_id} 200
            """)
    public void getListOfFilesFilteredByNameAndDateAndCheckIfListIsFiltered() throws InterruptedException {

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

        //Загрузка изображения в папку TestFolder с названием imageA
        String operationIdForUploadProcess = given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .queryParams("path", folderName + "/imageA", "url", "https://images.unsplash.com/photo-1529778873920-4da4926a72c2?fm=jpg&q=60&w=3000&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxzZWFyY2h8Mnx8Y3V0ZSUyMGNhdHxlbnwwfHwwfHx8MA%3D%3D")
                .accept(ContentType.JSON)

                .when()
                .post("/resources/upload")

                .then()
                .statusCode(202)
                .extract()
                .path("href").toString().replaceFirst(".*/", "");

        //Проверка статуса операции загрузки изображения в папку TestFolder
        baseAPI.waitForOperationSuccess(operationIdForUploadProcess, 90, 1000);

        //Загрузка изображения в папку TestFolder с названием imageB
        operationIdForUploadProcess = given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .queryParams("path", folderName + "/imageB", "url", "https://images.unsplash.com/photo-1529778873920-4da4926a72c2?fm=jpg&q=60&w=3000&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxzZWFyY2h8Mnx8Y3V0ZSUyMGNhdHxlbnwwfHwwfHx8MA%3D%3D")
                .accept(ContentType.JSON)

                .when()
                .post("/resources/upload")

                .then()
                .statusCode(202)
                .extract()
                .path("href").toString().replaceFirst(".*/", "");

        //Проверка статуса операции загрузки изображения в папку TestFolder
        baseAPI.waitForOperationSuccess(operationIdForUploadProcess, 90, 1000);

        //Загрузка изображения в папку TestFolder с названием imageC
        operationIdForUploadProcess = given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .queryParams("path", folderName + "/imageC", "url", "https://images.unsplash.com/photo-1529778873920-4da4926a72c2?fm=jpg&q=60&w=3000&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxzZWFyY2h8Mnx8Y3V0ZSUyMGNhdHxlbnwwfHwwfHx8MA%3D%3D")
                .accept(ContentType.JSON)

                .when()
                .post("/resources/upload")

                .then()
                .statusCode(202)
                .extract()
                .path("href").toString().replaceFirst(".*/", "");

        //Проверка статуса операции загрузки изображения в папку TestFolder
        baseAPI.waitForOperationSuccess(operationIdForUploadProcess, 90, 1000);

        //Загрузка изображения в папку TestFolder с названием imageD
        operationIdForUploadProcess = given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .queryParams("path", folderName + "/imageD", "url", "https://images.unsplash.com/photo-1529778873920-4da4926a72c2?fm=jpg&q=60&w=3000&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxzZWFyY2h8Mnx8Y3V0ZSUyMGNhdHxlbnwwfHwwfHx8MA%3D%3D")
                .accept(ContentType.JSON)

                .when()
                .post("/resources/upload")

                .then()
                .statusCode(202)
                .extract()
                .path("href").toString().replaceFirst(".*/", "");

        //Проверка статуса операции загрузки изображения в папку TestFolder
        baseAPI.waitForOperationSuccess(operationIdForUploadProcess, 90, 1000);

        //Получение всех файлов упорядоченные по имени и проверка фильтрафикации
        given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .accept(ContentType.JSON)

                .when()
                .get("/resources/files")

                .then()
                .body("items.name", contains("imageA", "imageB", "imageC", "imageD"))
                .statusCode(200);

        //Получение всех файлов упорядоченные по дате загрузки и проверка и проверка фильтрафикации
        given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .accept(ContentType.JSON)

                .when()
                .get("/resources/last-uploaded")

                .then()
                .body("items.name", contains("imageD", "imageC", "imageB", "imageA"))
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

        //Проверка статуса операции удаления папки TestFolder
        baseAPI.waitForOperationSuccess(operationIdForTestFolder, 90, 1000);
    }

}
