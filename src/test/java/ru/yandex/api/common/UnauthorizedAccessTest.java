package ru.yandex.api.common;

import org.junit.jupiter.api.Test;
import ru.yandex.api.BaseAPI;

import static io.restassured.RestAssured.given;

public class UnauthorizedAccessTest {

    private final static BaseAPI baseAPI = new BaseAPI();

    private void assert401Unauthorized(String method, String path) {
        given()
                .baseUri(baseAPI.getBaseUrl())
                .when()
                .request(method, path)
                .then()
                .statusCode(401);
    }

    //Файлы и папки
    @Test public void deleteFileOrFolderTest() { assert401Unauthorized("DELETE", "/resources"); }
    @Test public void getMetainfoAboutFileOrCatalog() { assert401Unauthorized("GET", "/resources"); }
    @Test public void createFolder() { assert401Unauthorized("PUT", "/resources"); }
    @Test public void createCopyOfFileOrFolder() { assert401Unauthorized("POST", "/resources/copy"); }
    @Test public void getLinkToDownloadFile() { assert401Unauthorized("GET", "/resources/download"); }
    @Test public void getListOfFilesSortedByName() { assert401Unauthorized("GET", "/resources/files"); }
    @Test public void moveFileOrFolder() { assert401Unauthorized("POST", "/resources/move"); }
    @Test public void getListOfPublishedResources() { assert401Unauthorized("GET", "/resources/public"); }
    @Test public void publishResource() { assert401Unauthorized("PUT", "/resources/publish"); }
    @Test public void checkUserAccessToResource() { assert401Unauthorized("GET", "/resources/short-info"); }
    @Test public void cancelPublishingResource() { assert401Unauthorized("PUT", "/resources/unpublish"); }
    @Test public void getLinkForDownloadFile() { assert401Unauthorized("GET", "/resources/upload"); }
    @Test public void downloadFileToDiskFromURL() { assert401Unauthorized("POST", "/resources/upload"); }

    //Публичные файлы и папки
    @Test public void savePublicResourceToDownloadFolder() { assert401Unauthorized("POST", "/public/resources/save-to-disk"); }

    //Корзина
    @Test public void cleanBasket() { assert401Unauthorized("DELETE", "/trash/resources"); }
    @Test public void getBasketData() { assert401Unauthorized("GET", "/trash/resources"); }
    @Test public void restoreResourceFromBasket() { assert401Unauthorized("PUT", "/trash/resources/restore"); }

    // Асинхронная операция
    @Test public void getAsynchronousOperationStatus() { assert401Unauthorized("GET", "/operations/1"); }

    // Диск
    @Test public void getMetainfoAboutUserDisk() { assert401Unauthorized("GET", ""); }


}
