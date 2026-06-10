package org.bisag.JKRevenue.security.ratelimit;

import java.lang.annotation.*;

@Target({ ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimited {
    /**
     * Logical key used to lookup properties under "ratelimit.<key>.*"
     * e.g. "forms" or "auth".
     */
    String key() default "";

    /**
     * Apply rate limiting per user (UUID extracted from JWT).
     */
    boolean perUser() default false;

    /**
     * Apply rate limiting per client IP.
     */
    boolean perIp() default false;
}
