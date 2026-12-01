package methods;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.Login;
import models.User;

import java.util.HashMap;
import java.util.Map;

import static constants.ApiConstants.USER;
import static constants.ApiConstants.USER_LOGIN;
import static constants.ApiConstants.USER_REGISTER;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class UserRequests {

    @Step("Создание пользователя")
    public Response createUser(User user) {
        return given()
                .body(user)
                .when()
                .post(USER_REGISTER);
    }

    @Step("Авторизация пользователя")
    public Response loginUser(Login login) {
        return given()
                .body(login)
                .when()
                .post(USER_LOGIN);
    }

    @Step("Получение токена авторизации")
    public String getAccessToken(Response response) {
        return response.then().extract().path("accessToken");
    }

    @Step("Получение информации о пользователе")
    public Response getUser(String token) {
        return given()
                .header("Authorization", token)
                .when()
                .get(USER);
    }

    @Step("Изменение email пользователя")
    public Response updateEmail(String email, String token) {
        Map<String, String> body = new HashMap<>();
        body.put("email", email);
        return updateUserFields(body, token);
    }

    @Step("Изменение пароля пользователя")
    public Response updatePassword(String password, String token) {
        Map<String, String> body = new HashMap<>();
        body.put("password", password);
        return updateUserFields(body, token);
    }

    @Step("Изменение имени пользователя")
    public Response updateName(String name, String token) {
        Map<String, String> body = new HashMap<>();
        body.put("name", name);
        return updateUserFields(body, token);
    }

    @Step("Изменение данных пользователя без авторизации")
    public Response updateUserWithoutAuthorization(Map<String, String> body) {
        return given()
                .body(body)
                .when()
                .patch(USER);
    }

    @Step("Удаление пользователя")
    public Response deleteUser(String token) {
        return given()
                .header("Authorization", token)
                .when()
                .delete(USER);
    }

    @Step("Проверка ответа API: статус {expectedStatus}, success={expectedSuccess}")
    public void checkResponse(Response response, int expectedStatus, boolean expectedSuccess) {
        response.then()
                .statusCode(expectedStatus)
                .body("success", equalTo(expectedSuccess));
    }

    private Response updateUserFields(Map<String, String> body, String token) {
        return given()
                .header("Authorization", token)
                .body(body)
                .when()
                .patch(USER);
    }
}
