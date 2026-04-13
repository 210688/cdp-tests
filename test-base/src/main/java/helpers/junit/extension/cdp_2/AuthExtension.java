package helpers.junit.extension.cdp_2;

import data.enums.cdp_2.TestUser;
import helpers.constructorForm.TestUserContext;
import helpers.junit.annotations.cdp_2.AuthorizedAs;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Method;
import java.util.Optional;

public class AuthExtension implements BeforeEachCallback, AfterEachCallback {

    @Override
    public void beforeEach(ExtensionContext context) {
        AuthorizedAs auth = findAuthorizedAs(context);

        TestUser user = auth.value();
        TestUserContext.set(user);
    }

    @Override
    public void afterEach(ExtensionContext context) {
        TestUserContext.clear();
    }

    private AuthorizedAs findAuthorizedAs(ExtensionContext context) {
        Method testMethod = context.getRequiredTestMethod();
        Class<?> testClass = context.getRequiredTestClass();

        return findOnElement(testMethod)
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