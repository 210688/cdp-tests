package helpers.junit.annotations.cdp_2;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static data.enums.cdp_2.TestUser.FILESTORAGE_USER_CDP_V2;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Retention(RUNTIME)
@Target({TYPE, METHOD})
@AuthorizedAs(value = FILESTORAGE_USER_CDP_V2)
public @interface FilestorageUser {
}
