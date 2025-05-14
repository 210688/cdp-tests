package helpers.junit.annotations;

import io.qameta.allure.LabelAnnotation;

import java.lang.annotation.*;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Documented
@Inherited
@Retention(RUNTIME)
@Target({METHOD, TYPE})
@LabelAnnotation(name = "layer")
public @interface Layer {
    String value();
}

