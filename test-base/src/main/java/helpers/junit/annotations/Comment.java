package helpers.junit.annotations;

import helpers.junit.extension.CustomCommentExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@ExtendWith(CustomCommentExtension.class)
@Target({METHOD, TYPE})
@Retention(RUNTIME)
public @interface Comment {
    String issue() default "";
    String description() default "";
}
