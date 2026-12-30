package stellarburgers;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class UserLoginTest {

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
        Response response = userClient.registerUser(json);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue());

        accessToken = response.jsonPath().getString("accessToken");
    }

    @Test
    public void loginUser() {
        userClient.loginUser(json)
                .then()
                .statusCode(200)
                .body("accessToken", notNullValue())
                .body("success", equalTo(true));
    }

    @Test
    public void loginUserWithWrongPassword() {
        String wrongJson = "{\"email\": \"wrong@yandex.ru\", \"password\": \"wrongPassword\"}";

        userClient.loginUser(wrongJson)
                .then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

    @AfterEach
    public void tearDown() {
        userClient.deleteUser(accessToken)
                .then()
                .statusCode(202)
                .body("success", equalTo(true));
    }
}
