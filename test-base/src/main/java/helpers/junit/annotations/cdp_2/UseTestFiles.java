package helpers.junit.annotations.cdp_2;

import helpers.junit.extension.cdp_2.TestFilesExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Retention(RUNTIME)
@Target(TYPE)
@ExtendWith(TestFilesExtension.class)
public @interface UseTestFiles {
}