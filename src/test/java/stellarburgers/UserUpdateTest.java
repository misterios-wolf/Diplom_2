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

public class UserUpdateTest {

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
        accessToken = response.jsonPath().getString("accessToken");

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue());
    }

    @Test
    @DisplayName("Изменение данных пользователя с авторизацией")
    @Description("Проверка успешного изменения имени авторизованного пользователя")
    public void updateUserWithAuthorization() {
        String newName = "Kirill007";

        updateUserWithAuthorization(newName)
                .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.name", equalTo(newName));
    }

    @Test
    @DisplayName("Изменение данных пользователя без авторизации")
    @Description("Проверка ошибки при попытке изменить данные без авторизации")
    public void updateUserWithoutAuthorization() {
        String newName = "Kirill007";

        updateUserWithoutAuthorization(newName)
                .then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @Step("Изменение имени пользователя с авторизацией")
    private Response updateUserWithAuthorization(String newName) {
        String jsonWithNewName = "{\"name\": \"" + newName + "\"}";
        return userClient.updateUser(accessToken, jsonWithNewName);
    }

    @Step("Попытка изменения имени пользователя без авторизации")
    private Response updateUserWithoutAuthorization(String newName) {
        String jsonWithNewName = "{\"name\": \"" + newName + "\"}";
        return userClient.updateUserWithoutAuthorization(jsonWithNewName);
    }

    @AfterEach
    public void tearDown() {
        userClient.deleteUser(accessToken)
                .then()
                .statusCode(202);
    }
}