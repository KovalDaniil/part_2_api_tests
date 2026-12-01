package utils;

import com.github.javafaker.Faker;
import models.User;

public class UserGenerator {

    private static final Faker FAKER = new Faker();

    public static User createRandomUser() {
        return new User(
                FAKER.internet().emailAddress(),
                FAKER.internet().password(8, 16),
                FAKER.name().firstName()
        );
    }

    public static String randomEmail() {
        return FAKER.internet().emailAddress();
    }

    public static String randomPassword() {
        return FAKER.internet().password(8, 16);
    }

    public static String randomName() {
        return FAKER.name().firstName();
    }
}
