package com.yzy.hitch.commons.initial.realize;


import com.yzy.hitch.commons.initial.InitialParser;
import com.yzy.hitch.commons.initial.annotation.InitialResolver;

import java.util.Date;

public class CurrentDateInitialParser implements InitialParser {
    @Override
    public boolean isMatch(Class clazz) {
        return clazz.isAssignableFrom(Date.class);
    }

    @Override
    public Object getDefaultValue(Class clazz, InitialResolver initialResolver) {
        return new Date();
    }
}
