package stellarburgers;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.hamcrest.Matchers.equalTo;

public class UserCreateTest {

    UserClient userClient = new UserClient();

    String name = "Kirill";
    String password = "123456";
    Random random = new Random();
    String email = "kirill" + random.nextInt(10000000) + "@yandex.ru";

    String json = "{\"email\": \"" + email + "\", \"password\": \"" + password + "\", \"name\": \"" + name + "\"}";

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-stellarburgers.education-services.ru";
    }

    @Test
    public void createUser() {
        userClient.registerUser(json)
                .then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    public void createUserAgain() {
        // Первая регистрация
        userClient.registerUser(json)
                .then()
                .statusCode(200)
                .body("success", equalTo(true));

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
}
