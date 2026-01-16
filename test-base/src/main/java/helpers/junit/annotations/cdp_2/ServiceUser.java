package helpers.junit.annotations.cdp_2;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static data.enums.cdp_2.TestUser.SERVICE_USER_CDP_V2;
import static java.lang.annotation.ElementType.TYPE;

@Retention(RetentionPolicy.RUNTIME)
@Target(TYPE)
@AuthorizedAs(user = SERVICE_USER_CDP_V2)
public @interface ServiceUser {
}
