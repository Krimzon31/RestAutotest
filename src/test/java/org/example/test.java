package org.example;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

public class test extends TestConfig{

    private static String jsessionId;
    private Response response;
    boolean tableExist = false;

    @BeforeAll
    static void initSession() {
        jsessionId =
                given()
                        .baseUri("http://localhost:8080")
                        .when()
                        .get("/food")
                        .then()
                        .statusCode(200)
                        .extract()
                        .cookie("JSESSIONID");

        System.out.println("Получен JSESSIONID = " + jsessionId);
    }

    @Test
    void correctDataTest() {
        response = addProduct("Груша", "FRUIT", "false");
        response.then().log().all();
        checkSuccessfullRequest(response);
    }

    @Test
    void withoutDataTest() {
        response = addProduct("", "", "");
        response.then().log().all();
        checkFailRequest(response);

    }

    @Test
    void withSpaceInNameTest() {
        response = addProduct(" ", "FRUIT", "false");
        response.then().log().all();
        checkFailRequest(response);
    }
    @Test
    void withNumbersTest() {
        response = addProduct("11111", "FRUIT", "true");
        response.then().log().all();
        checkSuccessfullRequest(response);
    }

    @Test
    void withSpecialCharactersTest() {
        response = addProduct("+=_-*/", "FRUIT", "true");
        response.then().log().all();
        checkSuccessfullRequest(response);
    }

    @Test
    void testingGetListOfProduct() {
        given()
                .baseUri("http://localhost:8080")
                .cookie("JSESSIONID", jsessionId)
                .accept("application/json")
                .when()
                .get("/api/food")
                .then()
                .statusCode(200)
                .log().all();
    }



    Response addProduct(String name, String type, String exotic) {
        return given()
                .baseUri("http://localhost:8080")
                .cookie("JSESSIONID", jsessionId)
                .contentType("application/json")
                .accept("application/json")
                .body("{\"name\": \""+ name +"\", \"type\": \""+ type +"\", \"exotic\": "+ exotic +"}")
                .when()
                .post("/api/food"); // должно работать
    }

    void checkSuccessfullRequest(Response response){
        assertTrue(response.statusCode() >= 200 && response.statusCode() < 300,
                "Ожидался успешный код, а пришёл " + response.statusCode());
    }
    void checkFailRequest(Response response){
        assertTrue(response.statusCode() >= 400 && response.statusCode() < 600,
                "Ожидался код ошибки, а пришёл " + response.statusCode());
    }

}

