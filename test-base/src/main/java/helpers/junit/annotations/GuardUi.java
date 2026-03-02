package helpers.junit.annotations;


import helpers.junit.extension.AllureSelenideExtension;
import helpers.junit.extension.CustomListener;
import helpers.junit.extension.RunTestOnUserExtension;
import helpers.junit.extension.SelenoidConfigGuardExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Target(TYPE)
@Retention(RUNTIME)
@Inherited
@ExtendWith({
        SelenoidConfigGuardExtension.class,
        AllureSelenideExtension.class,
        RunTestOnUserExtension.class,
        CustomListener.class
})
public @interface GuardUi {
}
