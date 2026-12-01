package methods;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.Order;

import static constants.ApiConstants.INGREDIENTS;
import static constants.ApiConstants.ORDERS;
import static io.restassured.RestAssured.given;

public class OrderRequests {

    @Step("Получение ингредиентов")
    public Response getIngredients() {
        return given()
                .when()
                .get(INGREDIENTS);
    }

    @Step("Создание заказа без авторизации")
    public Response createOrder(Order order) {
        return given()
                .body(order)
                .when()
                .post(ORDERS);
    }

    @Step("Создание заказа с авторизацией")
    public Response createOrderWithAuth(Order order, String token) {
        return given()
                .header("Authorization", token)
                .body(order)
                .when()
                .post(ORDERS);
    }

    @Step("Получение заказов пользователя")
    public Response getUserOrders(String token) {
        return given()
                .header("Authorization", token)
                .when()
                .get(ORDERS);
    }

    @Step("Получение заказов без авторизации")
    public Response getUserOrdersWithoutAuthorization() {
        return given()
                .when()
                .get(ORDERS);
    }
}
