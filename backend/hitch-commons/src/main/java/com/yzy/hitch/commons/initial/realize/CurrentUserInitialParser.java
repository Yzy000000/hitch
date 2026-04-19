package com.yzy.hitch.commons.initial.realize;


import com.yzy.hitch.commons.constant.HtichConstants;
import com.yzy.hitch.commons.initial.InitialParser;
import com.yzy.hitch.commons.initial.annotation.InitialResolver;
import com.yzy.hitch.commons.utils.RequestUtils;
import org.springframework.web.util.WebUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

public class CurrentUserInitialParser implements InitialParser {
    @Override
    public boolean isMatch(Class clazz) {
        return clazz.isAssignableFrom(String.class);
    }

    @Override
    public Object getDefaultValue(Class clazz, InitialResolver initialResolver) {
        return RequestUtils.getRequestHeader(HtichConstants.HEADER_ACCOUNT_KEY);
    }
}
