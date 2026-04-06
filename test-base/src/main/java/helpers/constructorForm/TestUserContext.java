package helpers.constructorForm;

import data.enums.cdp_2.TestUser;

public class TestUserContext {

    private static final ThreadLocal<TestUser> CURRENT_USER = new ThreadLocal<>();

    private TestUserContext() {
    }

    public static void set(TestUser user) {
        CURRENT_USER.set(user);
    }

    public static TestUser get() {
        TestUser user = CURRENT_USER.get();
        if (user == null) {
            throw new IllegalStateException(
                    "Добавьте аннотацию @AuthorizedAs(...) или @ServiceUser к тесту."
            );
        }
        return user;
    }

    public static void clear() {
        CURRENT_USER.remove();
    }
}
