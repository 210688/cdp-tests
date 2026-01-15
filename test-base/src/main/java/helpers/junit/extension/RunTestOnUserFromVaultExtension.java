package helpers.junit.extension;

import helpers.junit.annotations.UserParameterFromVault;
import models.user.LoadUserFromVault;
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
import static config.ConfigHelper.getWebSecureUrl;

public class RunTestOnUserFromVaultExtension implements BeforeEachCallback {

    private final Logger log = LoggerFactory.getLogger(RunTestOnUserFromVaultExtension.class);

    @Override
    public void beforeEach(ExtensionContext context) {
        int userNumber = getUserNumber(context);
        Optional<LoadUserFromVault> optionalUser = LoadUserFromVault.loadUser(userNumber);
        LoadUserFromVault user = optionalUser.orElseThrow(() -> new NoSuchElementException("Пользователь не найден"));

        log.info("Начинаем авторизацию за пользователя: {}", user.login());

        try {
            // Закрываем браузер, если что-то осталось от предыдущих запусков
            log.info("Закрываем старый WebDriver, если он остался");
            closeWebDriver();

            //Открытие login-страницы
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
        UserParameterFromVault annotation = findUserParameterAnnotation(context, UserParameterFromVault.class);
        return annotation.value();
    }

    private <A extends Annotation> A findUserParameterAnnotation(ExtensionContext context, Class<A> annotationType) {
        Optional<Method> testMethod = context.getTestMethod();
        Optional<Class<?>> testClass = Optional.ofNullable(context.getRequiredTestClass());

        return testMethod.flatMap(method -> findAnnotationOnMethodOrClass(method, annotationType))
                .or(() -> testClass.flatMap(clazz -> findAnnotationOnMethodOrClass(clazz, annotationType)))
                .orElseThrow(() -> {
                    log.error("❗️Забыли объявить аннотацию @UserParameterFromVault");
                    return new IllegalStateException("Забыли объявить аннотацию @UserParameterFromVault");
                });
    }

    private <A extends Annotation> Optional<A> findAnnotationOnMethodOrClass(Class<?> type, Class<A> annotationType) {
        return Optional.ofNullable(type.getAnnotation(annotationType));
    }

    private <A extends Annotation> Optional<A> findAnnotationOnMethodOrClass(Method method, Class<A> annotationType) {
        return Optional.ofNullable(method.getAnnotation(annotationType));
    }
}

