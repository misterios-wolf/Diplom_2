package stellarburgers;

import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class UserClient {

    // Метод для регистрации пользователя
    public Response registerUser(String json) {
        return given()
                .header("Content-type", "application/json")
                .body(json)
                .post("/api/auth/register");
    }

    // Метод для авторизации пользователя
    public Response loginUser(String json) {
        return given()
                .header("Content-type", "application/json")
                .body(json)
                .post("/api/auth/login");
    }

    // Метод для удаления пользователя
    public Response deleteUser(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .delete("/api/auth/user");
    }

    // Метод для обновления данных пользователя
    public Response updateUser(String accessToken, String json) {
        return given()
                .header("Authorization", accessToken)
                .header("Content-type", "application/json")
                .body(json)
                .patch("/api/auth/user");
    }

    // Метод для обновления данных без авторизации
    public Response updateUserWithoutAuthorization(String json) {
        return given()
                .header("Content-type", "application/json")
                .body(json)
                .patch("/api/auth/user");
    }
}
