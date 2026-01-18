package com.nbpromax.masking.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface MaskerType {

    /**
     * Masker 类型唯一标识，例如: "ip", "ipv6", "mac", "phone", "email"
     */
    String value();

    /**
     * 可选别名，例如: ["ipmasker", "ip-address"]
     */
    String[] aliases() default {};

    /**
     * 描述信息，自动用于文档、UI、调试
     */
    String description() default "";
}
