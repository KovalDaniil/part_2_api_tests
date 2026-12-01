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
import java.util.List;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;

@DisplayName("Получение заказов пользователя")
public class GetOrderTest {

    private UserRequests userRequests;
    private OrderRequests orderRequests;
    private String accessToken;

    @BeforeEach
    public void setUp() {
        RestAssured.requestSpecification = RequestSpec.requestSpecification();
        userRequests = new UserRequests();
        orderRequests = new OrderRequests();
        accessToken = null;
    }

    @Test
    @DisplayName("Получение заказов авторизованным пользователем")
    public void getOrdersAuthorizedUser() {
        User user = UserGenerator.createRandomUser();
        Response createUserResponse = userRequests.createUser(user);
        createUserResponse.then().statusCode(200).body("success", equalTo(true));
        accessToken = userRequests.getAccessToken(createUserResponse);

        Response ingredientsResponse = orderRequests.getIngredients();
        List<String> ingredientIds = new ArrayList<>(
                ingredientsResponse.then().statusCode(200).extract().path("data._id")
        );

        Order order = new Order(List.of(ingredientIds.get(0), ingredientIds.get(1)));
        Response createOrderResponse = orderRequests.createOrderWithAuth(order, accessToken);
        int orderNumber = createOrderResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .extract()
                .path("order.number");

        Response response = orderRequests.getUserOrders(accessToken);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("orders", notNullValue())
                .body("orders.size()", greaterThanOrEqualTo(1))
                .body("orders.number", hasItem(orderNumber))
                .body("total", notNullValue())
                .body("totalToday", notNullValue());
    }

    @Test
    @DisplayName("Получение заказов неавторизованным пользователем")
    public void getOrdersUnauthorizedUser() {
        Response response = orderRequests.getUserOrdersWithoutAuthorization();

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @AfterEach
    public void deleteUser() {
        if (accessToken != null && !accessToken.isBlank()) {
            userRequests.deleteUser(accessToken);
        }
    }
}
