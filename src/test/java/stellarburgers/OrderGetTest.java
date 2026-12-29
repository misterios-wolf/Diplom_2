package stellarburgers;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class OrderGetTest {

    UserClient userClient = new UserClient();
    OrderClient orderClient = new OrderClient();

    String name = "Kirill";
    String password = "123456";
    Random random = new Random();
    String email = "kirill" + random.nextInt(10000000) + "@yandex.ru";
    String accessToken;

    String json = "{\"email\": \"" + email + "\", \"password\": \"" + password + "\", \"name\": \"" + name + "\"}";

    List<String> ingredients = new ArrayList<String>();

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-stellarburgers.education-services.ru";

        ingredients.clear();
        ingredients.add("691577430cc94f001a65b859");
        ingredients.add("691577430cc94f001a65b862");
        ingredients.add("691577430cc94f001a65b863");

        Response response = userClient.registerUser(json);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue());

        accessToken = response.jsonPath().getString("accessToken");

        orderClient.createOrder(accessToken, ingredients)
                .then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    public void getUserOrdersWithAuthorization() {
        Response response = orderClient.getUserOrders(accessToken);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("orders", notNullValue())
                .body("orders[0].ingredients[0]", equalTo(ingredients.get(0)))
                .body("orders[0].ingredients[1]", equalTo(ingredients.get(1)))
                .body("orders[0].ingredients[2]", equalTo(ingredients.get(2)));
    }

    @Test
    public void getUserOrdersWithoutAuthorization() {
        Response response = orderClient.getUserOrdersWithoutAuthorization();

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @AfterEach
    public void tearDown() {
        userClient.deleteUser(accessToken)
                .then()
                .statusCode(202)
                .body("success", equalTo(true));
    }
}
