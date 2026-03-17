package helpers.junit.annotations.cdp_2;

import data.enums.cdp_2.TestUser;
import helpers.junit.extension.cdp_2.AuthExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@ExtendWith(AuthExtension.class)
@Retention(RUNTIME)
@Target({TYPE, METHOD})
public @interface AuthorizedAs {
    TestUser value();
}
