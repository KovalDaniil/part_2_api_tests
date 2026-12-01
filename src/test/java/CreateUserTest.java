import io.restassured.RestAssured;
import io.restassured.response.Response;
import methods.RequestSpec;
import methods.UserRequests;
import models.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import utils.UserGenerator;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@DisplayName("Создание пользователя")
public class CreateUserTest {

    private UserRequests userRequests;
    private String accessToken;

    @BeforeEach
    public void setUp() {
        RestAssured.requestSpecification = RequestSpec.requestSpecification();
        userRequests = new UserRequests();
        accessToken = null;
    }

    @Test
    @DisplayName("Успешное создание уникального пользователя")
    public void createUniqueUserSuccess() {
        User user = UserGenerator.createRandomUser();

        Response response = userRequests.createUser(user);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(user.getEmail().toLowerCase()))
                .body("user.name", equalTo(user.getName()))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());

        accessToken = userRequests.getAccessToken(response);
    }

    @Test
    @DisplayName("Создание уже зарегистрированного пользователя")
    public void createAlreadyRegisteredUser() {
        User user = UserGenerator.createRandomUser();

        Response firstResponse = userRequests.createUser(user);
        firstResponse.then().statusCode(200).body("success", equalTo(true));
        accessToken = userRequests.getAccessToken(firstResponse);

        Response secondResponse = userRequests.createUser(user);
        secondResponse.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Создание пользователя без email")
    public void createUserWithoutEmail() {
        User user = new User(null, UserGenerator.randomPassword(), UserGenerator.randomName());

        Response response = userRequests.createUser(user);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без password")
    public void createUserWithoutPassword() {
        User user = new User(UserGenerator.randomEmail(), null, UserGenerator.randomName());

        Response response = userRequests.createUser(user);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без name")
    public void createUserWithoutName() {
        User user = new User(UserGenerator.randomEmail(), UserGenerator.randomPassword(), null);

        Response response = userRequests.createUser(user);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @AfterEach
    public void deleteUser() {
        if (accessToken != null && !accessToken.isBlank()) {
            userRequests.deleteUser(accessToken);
        }
    }
}
