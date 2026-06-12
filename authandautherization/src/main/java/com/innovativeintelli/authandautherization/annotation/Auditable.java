package com.innovativeintelli.authandautherization.annotation;

import com.innovativeintelli.authandautherization.model.audit.OperationType;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Auditable {
    OperationType operationType();
    String description() default "";
}
