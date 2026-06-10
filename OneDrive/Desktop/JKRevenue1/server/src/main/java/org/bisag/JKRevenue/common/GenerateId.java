package org.bisag.JKRevenue.common;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface GenerateId {
    String prefix();
    String idField();
    String idDb();
    String table();
    String sequence() default "";
}