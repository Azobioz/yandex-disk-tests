package ru.yandex.api.resources;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;
import ru.yandex.api.BaseAPI;

import static io.restassured.RestAssured.given;

public class CreateResourcesTest {

    private static final BaseAPI baseAPI = new BaseAPI();
    private final String folderName = "TestFolder_" + System.currentTimeMillis();

    @Test
    @DisplayName("GET /v1/disk/resources?path=app:/ 200")
    public void getMetainfoAboutFolder() {
        given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .queryParam("path", "app:/")
                .accept(ContentType.JSON)

                .when()
                .get("/resources")

                .then()
                .statusCode(200);
    }

    @Test
    @DisplayName("""
            Порядок:
            PUT /v1/disk/resources?path=TestFolder 201
            GET /v1/disk/resources?path=TestFolder 200
            DELETE /v1/disk/resources?path=TestFolder 204
                """)
    public void createNewFolderAndCheckIfFolderExists() {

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

        // Проверка, что папка TestFolder есть
        given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .queryParam("path", folderName)
                .accept(ContentType.JSON)

                .when()
                .get("/resources")
                .then()
                .statusCode(200);


        //Удаление папки TestFolder
        given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .queryParams("path", folderName, "permanently", "true")
                .accept(ContentType.JSON)

                .when()
                .delete("/resources")

                .then()
                .statusCode(204);
    }


}


