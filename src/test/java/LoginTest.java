import io.restassured.RestAssured;
import io.restassured.response.Response;
import methods.RequestSpec;
import methods.UserRequests;
import models.Login;
import models.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import utils.UserGenerator;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@DisplayName("Авторизация пользователя")
public class LoginTest {

    private UserRequests userRequests;
    private User user;
    private String accessToken;

    @BeforeEach
    public void setUp() {
        RestAssured.requestSpecification = RequestSpec.requestSpecification();
        userRequests = new UserRequests();
        accessToken = null;

        user = UserGenerator.createRandomUser();
        Response createResponse = userRequests.createUser(user);
        createResponse.then().statusCode(200).body("success", equalTo(true));
        accessToken = userRequests.getAccessToken(createResponse);
    }

    @Test
    @DisplayName("Успешная авторизация существующего пользователя")
    public void loginExistingUserSuccess() {
        Login login = new Login(user.getEmail(), user.getPassword());

        Response response = userRequests.loginUser(login);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue())
                .body("user.email", equalTo(user.getEmail().toLowerCase()))
                .body("user.name", equalTo(user.getName()));

        accessToken = userRequests.getAccessToken(response);
    }

    @Test
    @DisplayName("Авторизация с неверным логином и паролем")
    public void loginWithWrongCredentials() {
        Login login = new Login(user.getEmail(), UserGenerator.randomPassword());

        Response response = userRequests.loginUser(login);

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

    @AfterEach
    public void deleteUser() {
        if (accessToken != null && !accessToken.isBlank()) {
            userRequests.deleteUser(accessToken);
        }
    }
}
