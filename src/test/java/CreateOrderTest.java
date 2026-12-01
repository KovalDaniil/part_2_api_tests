import io.restassured.RestAssured;
import io.restassured.response.Response;
import methods.OrderRequests;
import methods.RequestSpec;
import methods.UserRequests;
import models.Order;
import models.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import utils.UserGenerator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@DisplayName("Создание заказа")
public class CreateOrderTest {

    private OrderRequests orderRequests;
    private UserRequests userRequests;
    private String accessToken;
    private List<String> ingredientIds;

    @BeforeEach
    public void setUp() {
        RestAssured.requestSpecification = RequestSpec.requestSpecification();
        orderRequests = new OrderRequests();
        userRequests = new UserRequests();
        accessToken = null;

        Response ingredientsResponse = orderRequests.getIngredients();
        ingredientsResponse.then().statusCode(200).body("success", equalTo(true));
        ingredientIds = new ArrayList<>(ingredientsResponse.then().extract().path("data._id"));
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и корректными ингредиентами")
    public void createOrderWithAuthorization() {
        User user = UserGenerator.createRandomUser();
        Response createUserResponse = userRequests.createUser(user);
        createUserResponse.then().statusCode(200);
        accessToken = userRequests.getAccessToken(createUserResponse);

        Order order = new Order(List.of(ingredientIds.get(0), ingredientIds.get(1)));
        Response response = orderRequests.createOrderWithAuth(order, accessToken);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue())
                .body("order.owner.email", equalTo(user.getEmail().toLowerCase()));
    }

    @Test
    @DisplayName("Создание заказа без авторизации и с корректными ингредиентами")
    public void createOrderWithoutAuthorization() {
        Order order = new Order(List.of(ingredientIds.get(0), ingredientIds.get(1)));

        Response response = orderRequests.createOrder(order);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    public void createOrderWithoutIngredients() {
        Order order = new Order(Collections.emptyList());

        Response response = orderRequests.createOrder(order);

        response.then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиентов")
    public void createOrderWithInvalidIngredientHash() {
        Order order = new Order(List.of("invalidHash12345"));

        Response response = orderRequests.createOrder(order);

        response.then().statusCode(500);
    }

    @AfterEach
    public void deleteUser() {
        if (accessToken != null && !accessToken.isBlank()) {
            userRequests.deleteUser(accessToken);
        }
    }
}
