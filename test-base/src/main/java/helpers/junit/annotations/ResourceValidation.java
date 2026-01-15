package helpers.junit.annotations;

import helpers.junit.extension.ResourceValidationExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@ExtendWith(ResourceValidationExtension.class)
@Target({METHOD, TYPE})
@Retention(RUNTIME)
public @interface ResourceValidation {
}
