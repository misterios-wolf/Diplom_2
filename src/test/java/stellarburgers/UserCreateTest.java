package stellarburgers;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class UserCreateTest {

    String name = "Kirill";
    String password = "123456";
    Random random = new Random();
    String email = "kirill" + random.nextInt(10000000) + "@yandex.ru";

    String json = "{\"email\": \"" + email + "\", \"password\": \"" + password + "\", \"name\": \"" + name + "\"}";

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-stellarburgers.education-services.ru";
    }

    // Метод для регистрации пользователя
    public Response registerUser() {
        return given()
                .header("Content-type", "application/json")
                .body(json)
                .post("/api/auth/register");
    }

    @Test
    public void createUser() {
        registerUser()
                .then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    public void createUserAgain() {
        // Первая регистрация
        registerUser()
                .then()
                .statusCode(200)
                .body("success", equalTo(true));

        // Повторная регистрация
        registerUser()
                .then()
                .statusCode(403)
                .body("success", equalTo(false));
    }

    @Test
    public void createUserWithoutName() {
        String jsonWithoutName = "{\"email\": \"" + email + "\", \"password\": \"" + password + "\"}";

        given()
                .header("Content-type", "application/json")
                .body(jsonWithoutName)
                .post("/api/auth/register")
                .then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }
}
