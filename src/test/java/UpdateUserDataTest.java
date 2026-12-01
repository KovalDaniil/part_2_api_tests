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

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.equalTo;

@DisplayName("Изменение данных пользователя")
public class UpdateUserDataTest {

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
    @DisplayName("Изменение email авторизованного пользователя")
    public void updateEmailWithAuthorization() {
        String newEmail = UserGenerator.randomEmail();

        Response response = userRequests.updateEmail(newEmail, accessToken);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(newEmail.toLowerCase()))
                .body("user.name", equalTo(user.getName()));

        userRequests.getUser(accessToken).then()
                .statusCode(200)
                .body("user.email", equalTo(newEmail.toLowerCase()));

        user.setEmail(newEmail);
    }

    @Test
    @DisplayName("Изменение password авторизованного пользователя")
    public void updatePasswordWithAuthorization() {
        String newPassword = UserGenerator.randomPassword();

        Response response = userRequests.updatePassword(newPassword, accessToken);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true));

        Response loginResponse = userRequests.loginUser(new Login(user.getEmail(), newPassword));
        loginResponse.then()
                .statusCode(200)
                .body("success", equalTo(true));

        accessToken = userRequests.getAccessToken(loginResponse);
        user.setPassword(newPassword);
    }

    @Test
    @DisplayName("Изменение name авторизованного пользователя")
    public void updateNameWithAuthorization() {
        String newName = UserGenerator.randomName();

        Response response = userRequests.updateName(newName, accessToken);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.name", equalTo(newName))
                .body("user.email", equalTo(user.getEmail().toLowerCase()));

        userRequests.getUser(accessToken).then()
                .statusCode(200)
                .body("user.name", equalTo(newName));

        user.setName(newName);
    }

    @Test
    @DisplayName("Изменение email без авторизации")
    public void updateEmailWithoutAuthorization() {
        Map<String, String> body = new HashMap<>();
        body.put("email", UserGenerator.randomEmail());

        Response response = userRequests.updateUserWithoutAuthorization(body);

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @Test
    @DisplayName("Изменение password без авторизации")
    public void updatePasswordWithoutAuthorization() {
        Map<String, String> body = new HashMap<>();
        body.put("password", UserGenerator.randomPassword());

        Response response = userRequests.updateUserWithoutAuthorization(body);

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @Test
    @DisplayName("Изменение name без авторизации")
    public void updateNameWithoutAuthorization() {
        Map<String, String> body = new HashMap<>();
        body.put("name", UserGenerator.randomName());

        Response response = userRequests.updateUserWithoutAuthorization(body);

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
