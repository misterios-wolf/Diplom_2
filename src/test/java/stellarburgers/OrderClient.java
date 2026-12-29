package stellarburgers;

import io.restassured.response.Response;

import java.util.List;

import static io.restassured.RestAssured.given;

public class OrderClient {

    // Метод для создания заказа с авторизацией
    public Response createOrder(String accessToken, List<String> ingredients) {
        Order order = new Order(ingredients);

        return given()
                .header("Authorization", accessToken)
                .header("Content-type", "application/json")
                .body(order)
                .post("/api/orders");
    }

    // Метод для создания заказа без авторизации
    public Response createOrderWithoutAuthorization(List<String> ingredients) {
        Order order = new Order(ingredients);

        return given()
                .header("Content-type", "application/json")
                .body(order)
                .post("/api/orders");
    }
}
