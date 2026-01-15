package helpers.junit.annotations;

import helpers.junit.extension.RunTestOnPreprodOrStageOnlyExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@ExtendWith(RunTestOnPreprodOrStageOnlyExtension.class)
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface OnPreprodAndStageAndLcsOnly {
}

