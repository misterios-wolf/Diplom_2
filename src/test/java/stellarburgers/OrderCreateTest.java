package stellarburgers;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class OrderCreateTest {

    UserClient userClient = new UserClient();

    String name = "Kirill";
    String password = "123456";
    Random random = new Random();
    String email = "kirill" + random.nextInt(10000000) + "@yandex.ru";
    String accessToken;

    String json = "{\"email\": \"" + email + "\", \"password\": \"" + password + "\", \"name\": \"" + name + "\"}";

    OrderClient orderClient = new OrderClient();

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
    }

    @Test
    @DisplayName("Создание заказа с авторизацией")
    @Description("Проверка успешного создания заказа авторизованным пользователем")
    public void createOrderWithAuthorization() {
        Response response = createOrderWithAuthorizationStep();

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.ingredients[0]._id", equalTo(ingredients.get(0)))
                .body("order.ingredients[1]._id", equalTo(ingredients.get(1)))
                .body("order.ingredients[2]._id", equalTo(ingredients.get(2)));
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    @Description("Проверка возможности создания заказа без авторизации")
    public void createOrderWithoutAuthorization() {
        createOrderWithoutAuthorizationStep()
                .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    @Description("Проверка ошибки при создании заказа без ингредиентов")
    public void createOrderWithoutIngredients() {
        createOrderWithoutIngredientsStep()
                .then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа с неверными хешем ингредиентов")
    @Description("Проверка ошибки при создании заказа с неверными идентификаторами ингредиентов")
    public void createOrderWithWrongIngredients() {
        createOrderWithWrongIngredientsStep()
                .then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("One or more ids provided are incorrect"));
    }

    @Step("Создание заказа с авторизацией")
    private Response createOrderWithAuthorizationStep() {
        return orderClient.createOrder(accessToken, ingredients);
    }

    @Step("Создание заказа без авторизации")
    private Response createOrderWithoutAuthorizationStep() {
        return orderClient.createOrderWithoutAuthorization(ingredients);
    }

    @Step("Создание заказа без ингредиентов")
    private Response createOrderWithoutIngredientsStep() {
        List<String> emptyIngredients = new ArrayList<String>();
        return orderClient.createOrder(accessToken, emptyIngredients);
    }

    @Step("Создание заказа с неверным хешем ингредиентов")
    private Response createOrderWithWrongIngredientsStep() {
        List<String> wrongIngredients = new ArrayList<String>();
        wrongIngredients.add("123456789012345678901234");
        return orderClient.createOrder(accessToken, wrongIngredients);
    }

    @AfterEach
    public void tearDown() {
        userClient.deleteUser(accessToken)
                .then()
                .statusCode(202)
                .body("success", equalTo(true));
    }
}