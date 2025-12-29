package org.bisag.JKRevenue.audit;

import java.lang.annotation.*;

import org.bisag.JKRevenue.models.enums.AuditAction;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Auditable {
    AuditAction action();

    String entityType() default "";

    boolean sensitiveRead() default false;
}
