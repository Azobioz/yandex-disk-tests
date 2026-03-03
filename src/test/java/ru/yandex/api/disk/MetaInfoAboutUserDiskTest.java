package ru.yandex.api.disk;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.yandex.api.BaseAPI;

import static io.restassured.RestAssured.given;


public class MetaInfoAboutUserDiskTest {

    private final static BaseAPI baseAPI = new BaseAPI();

    @Test
    @DisplayName("""
            GET /v1/disk 200
            """)
    public void getMetainfoAboutUserDisk() {
        given()
                .baseUri(baseAPI.getBaseUrl())
                .header("Authorization", baseAPI.getAuthHeader())
                .accept("application/json")
                .when()
                .get()

                .then()
                .statusCode(200);
    }
}
