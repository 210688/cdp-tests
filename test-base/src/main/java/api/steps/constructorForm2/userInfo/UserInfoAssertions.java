package api.steps.constructorForm2.userInfo;

import org.assertj.core.api.SoftAssertions;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

public class UserInfoAssertions {

    public static void verifyUsersResponse(List<Map<String, Object>> users) {

        step("Проверить, что список пользователей: не пустой", () -> {
            assertThat(users).as("users").isNotNull().isNotEmpty();
        });

        step("Проверить пользователей: уникальные id и userName", () -> {
            Set<String> ids = new HashSet<>();
            Set<String> usernames = new HashSet<>();

            for (int i = 0; i < users.size(); i++) {
                Map<String, Object> user = users.get(i);

                Object idObj = user.get("id");
                assertThat(idObj).as("User[" + i + "].id").isInstanceOf(String.class);
                String id = (String) idObj;
                assertThat(id).as("User[" + i + "].id not blank").isNotBlank();
                assertThat(ids.add(id)).as("id уникален: " + id).isTrue();

                Object userNameObj = user.get("userName");
                assertThat(userNameObj).as("User[" + i + "].userName").isInstanceOf(String.class);
                String userName = (String) userNameObj;
                assertThat(userName).as("User[" + i + "].userName not blank").isNotBlank();
                assertThat(usernames.add(userName)).as("userName уникален: " + userName).isTrue();
            }
        });

        step("Проверить контракт пользователя ExtendedUserDto (sample до 3)", () -> {
            SoftAssertions softly = new SoftAssertions();

            int sampleSize = Math.min(3, users.size());

            for (int i = 0; i < sampleSize; i++) {
                Map<String, Object> user = users.get(i);

                softly.assertThat(user)
                        .as("User[" + i + "] обязательные поля")
                        .containsKeys("roles", "email", "displayName", "isEnabled", "discriminator", "id", "userName");

                softly.assertThat(user.get("roles")).as("User[" + i + "].roles").isInstanceOf(List.class);
                softly.assertThat(user.get("isEnabled")).as("User[" + i + "].isEnabled").isInstanceOf(Boolean.class);

                softly.assertThat(user.get("discriminator"))
                        .as("User[" + i + "].discriminator")
                        .isEqualTo("ExtendedUserDto");

                softly.assertThat(user.get("displayName"))
                        .as("User[" + i + "].displayName")
                        .isInstanceOf(String.class);

                Object email = user.get("email");
                if (email != null) {
                    softly.assertThat(email).as("User[" + i + "].email type").isInstanceOf(String.class);
                }
            }

            softly.assertAll();
        });
    }
}