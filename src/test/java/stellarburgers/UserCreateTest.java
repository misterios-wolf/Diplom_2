package stellarburgers;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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
    @DisplayName("Успешная регистрация пользователя")
    @Description("Проверка успешного создания нового пользователя")
    public void createUser() {
        Response response = registerUser();
        accessToken = response.jsonPath().getString("accessToken");

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue());
    }

    @Test
    @DisplayName("Повторная регистрация пользователя")
    @Description("Проверка повторной регистрации уже существующего пользователя")
    public void createUserAgain() {
        // Первая регистрация
        Response response = registerUser();
        accessToken = response.jsonPath().getString("accessToken");

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue());

        // Повторная регистрация
        registerUserAgain()
                .then()
                .statusCode(403)
                .body("success", equalTo(false));
    }

    @Test
    @DisplayName("Регистрация пользователя без имени")
    @Description("Проверка ошибки при отсутствии обязательного поля name")
    public void createUserWithoutName() {

        registerUserWithoutName()
                .then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Step("Регистрация пользователя")
    private Response registerUser() {
        return userClient.registerUser(json);
    }

    @Step("Повторная регистрация уже существующего пользователя")
    private Response registerUserAgain() {
        return userClient.registerUser(json);
    }

    @Step("Регистрация пользователя без обязательного поля name")
    private Response registerUserWithoutName() {
        String jsonWithoutName = "{\"email\": \"" + email + "\", \"password\": \"" + password + "\"}";
        return userClient.registerUser(jsonWithoutName);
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
