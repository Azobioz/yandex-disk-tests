package ru.yandex.api;

import io.restassured.http.ContentType;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.fail;

public class BaseAPI {

    private final static String BASE_URL = "https://cloud-api.yandex.net/v1/disk";
    private final String TOKEN = System.getenv("TOKEN");

    public String getBaseUrl() {
        return BASE_URL;
    }
    public String getToken() {
        return TOKEN;
    }

    public String getAuthHeader() {
        return "OAuth " + getToken();
    }

    public void waitForOperationSuccess(String operationId, int maxAttempts, long delayMs) {
        for (int i = 0; i < maxAttempts; i++) {
            var resp = given()
                    .baseUri(BASE_URL)
                    .header("Authorization", getAuthHeader())
                    .accept(ContentType.JSON)
                    .when()
                    .get("/operations/" + operationId)
                    .then()
                    .statusCode(200)
                    .extract()
                    .response();

            String status = resp.jsonPath().getString("status");

            if ("success".equals(status)) {
                return;
            }

            if ("failed".equals(status)) {
                fail("Operation failed: " + resp.prettyPrint());
            }

            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                fail("Thread interrupted");
            }
        }

        fail("Operation timeout");

    }

}
