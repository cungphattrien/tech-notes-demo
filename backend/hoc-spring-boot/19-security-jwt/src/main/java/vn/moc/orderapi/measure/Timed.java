package vn.moc.orderapi.measure;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Marks a method whose running time should be measured. The annotation does nothing by itself: TimedAspect reads it through the proxy.
// RUNTIME: the annotation is kept at runtime so Spring can read it with reflection.
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Timed {
}
