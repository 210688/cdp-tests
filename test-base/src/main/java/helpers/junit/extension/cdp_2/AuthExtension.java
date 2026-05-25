package helpers.junit.extension.cdp_2;

import helpers.constructorForm.TestUserContext;
import helpers.junit.annotations.cdp_2.AuthorizedAs;
import org.junit.jupiter.api.extension.*;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.util.Optional;

public class AuthExtension implements BeforeAllCallback, BeforeEachCallback, AfterEachCallback, AfterAllCallback {

    @Override
    public void beforeAll(ExtensionContext context) {
        setUser(context);
    }

    @Override
    public void beforeEach(ExtensionContext context) {
        setUser(context);
    }

    @Override
    public void afterEach(ExtensionContext context) {
        TestUserContext.clear();
    }

    @Override
    public void afterAll(ExtensionContext context) {
        TestUserContext.clear();
    }

    private void setUser(ExtensionContext context) {
        AuthorizedAs auth = findAuthorizedAs(context);
        TestUserContext.set(auth.value());
    }

    private AuthorizedAs findAuthorizedAs(ExtensionContext context) {
        Class<?> testClass = context.getRequiredTestClass();

        Optional<AuthorizedAs> methodAuth = context.getTestMethod()
                .flatMap(this::findOnElement);

        return methodAuth
                .or(() -> findOnElement(testClass))
                .orElseThrow(() -> new RuntimeException("""
                        Нет аннотации @AuthorizedAs на методе или классе в тестах.
                        Добавить аннотацию @AuthorizedAs(...) или использовать аннотацию @ServiceUser.
                        """));
    }

    private Optional<AuthorizedAs> findOnElement(AnnotatedElement element) {
        // 1. Прямая аннотация
        AuthorizedAs direct = element.getAnnotation(AuthorizedAs.class);
        if (direct != null) {
            return Optional.of(direct);
        }

        // 2. Meta-аннотация (например @ServiceUser)
        for (Annotation annotation : element.getAnnotations()) {
            AuthorizedAs meta = annotation.annotationType().getAnnotation(AuthorizedAs.class);
            if (meta != null) {
                return Optional.of(meta);
            }
        }

        return Optional.empty();
    }
}