package helpers.junit.annotations;

import org.junit.jupiter.api.extension.ExtendWith;
import ru.mos.smart.helpers.junit.DefectExtension;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@ExtendWith(DefectExtension.class)
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface Defect {
    String[] value();
}
