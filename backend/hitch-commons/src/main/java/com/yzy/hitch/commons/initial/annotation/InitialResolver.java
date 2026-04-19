package com.yzy.hitch.commons.initial.annotation;

import com.yzy.hitch.commons.enums.InitialResolverType;
import com.yzy.hitch.commons.groups.Group;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD})
@Documented
public @interface InitialResolver {
    InitialResolverType resolver();

    Class<?>[] groups() default Group.All.class;

    //默认值
    String def() default "";
}
