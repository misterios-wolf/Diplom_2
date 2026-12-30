package stellarburgers;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class UserCreateTest {

    UserClient userClient = new UserClient();

    String name = "Kirill";
    String password = "123456";
    Random random = new Random();
    String email = "kirill" + random.nextInt(10000000) + "@yandex.ru";
    String accessToken;

    String json = "{\"email\": \"" + email + "\", \"password\": \"" + password + "\", \"name\": \"" + name + "\"}";

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-stellarburgers.education-services.ru";
    }

    @Test
    public void createUser() {
        Response response = userClient.registerUser(json);
        accessToken = response.jsonPath().getString("accessToken");

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue());
    }

    @Test
    public void createUserAgain() {
        // Первая регистрация
        Response response = userClient.registerUser(json);
        accessToken = response.jsonPath().getString("accessToken");

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue());

        // Повторная регистрация
        userClient.registerUser(json)
                .then()
                .statusCode(403)
                .body("success", equalTo(false));
    }

    @Test
    public void createUserWithoutName() {
        String jsonWithoutName = "{\"email\": \"" + email + "\", \"password\": \"" + password + "\"}";

        userClient.registerUser(jsonWithoutName)
                .then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @AfterEach
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken)
                    .then()
                    .statusCode(202)
                    .body("success", equalTo(true));
        }
    }
}
