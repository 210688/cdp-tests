package helpers.junit.extension;

import helpers.junit.annotations.NoAuth;
import helpers.junit.annotations.UserParameter;
import models.user.User;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pages.cdp.LoginPage;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.NoSuchElementException;
import java.util.Optional;

import static com.codeborne.selenide.Selenide.closeWebDriver;
import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.WebDriverRunner.hasWebDriverStarted;
import static config.ConfigHelper.getWebSecureUrl;

public class RunTestOnUserExtension implements BeforeEachCallback {

    private final Logger log = LoggerFactory.getLogger(RunTestOnUserExtension.class);

    @Override
    public void beforeEach(ExtensionContext context) {
        // Если есть аннотация @NoAuth - авторизация пропускается
        if (isNoAuth(context)) {
            log.info("Авторизация пропущена (@NoAuth)");
            return;
        }

        int userNumber = getUserNumber(context);
        Optional<User> optionalUser = User.loadUser(userNumber);
        User user = optionalUser.orElseThrow(() -> new NoSuchElementException("Пользователь не найден"));

        log.info("Начинаем авторизацию за пользователя: {}", user.login());

        // Закрываем предыдущую сессию WebDriver, если она была запущена
        try {
            if (hasWebDriverStarted()) {
                log.info("Закрываем старый WebDriver, если он остался");
                closeWebDriver();
            }

            String url = getWebSecureUrl();
            LoginPage loginPage = open(url, LoginPage.class);

            log.info("Страница входа открыта. Выполняем логин в систему...");
            loginPage.mainAuthWithLoginAndPassword(user.login(), user.password());

            log.info("Авторизация за пользователя {} прошла успешно", user.login());

        } catch (Exception e) {
            log.error("Ошибка при авторизации пользователя {}: {}", user.login(), e.getMessage(), e);
            throw e;
        }
    }

    private int getUserNumber(ExtensionContext context) {
        UserParameter annotation = findUserParameterAnnotation(context, UserParameter.class);
        return annotation.value();
    }

    private boolean isNoAuth(ExtensionContext context) {
        return context.getTestMethod()
                .map(method -> method.isAnnotationPresent(NoAuth.class))
                .orElse(false)
                || context.getRequiredTestClass()
                .isAnnotationPresent(NoAuth.class);
    }

    private <A extends Annotation> A findUserParameterAnnotation(ExtensionContext context, Class<A> annotationType) {
        Optional<Method> testMethod = context.getTestMethod();
        Optional<Class<?>> testClass = Optional.ofNullable(context.getRequiredTestClass());

        return testMethod.flatMap(method -> findAnnotationOnMethodOrClass(method, annotationType))
                .or(() -> testClass.flatMap(clazz -> findAnnotationOnMethodOrClass(clazz, annotationType)))
                .orElseThrow(() -> {
                    log.error("❗️Забыли объявить аннотацию @UserParameter");
                    return new IllegalStateException("Забыли объявить аннотацию @UserParameter");
                });
    }

    private <A extends Annotation> Optional<A> findAnnotationOnMethodOrClass(Class<?> type, Class<A> annotationType) {
        return Optional.ofNullable(type.getAnnotation(annotationType));
    }

    private <A extends Annotation> Optional<A> findAnnotationOnMethodOrClass(Method method, Class<A> annotationType) {
        return Optional.ofNullable(method.getAnnotation(annotationType));
    }
}

