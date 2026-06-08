package base;

import api.steps.constructorForm2.RegistrationSteps;
import org.junit.jupiter.api.AfterEach;

public abstract class BaseRegistrationTest {

    protected String userId;

    @AfterEach
    void tearDown() {
        RegistrationSteps.deleteUserIfExists(userId);
        userId = null;
    }
}