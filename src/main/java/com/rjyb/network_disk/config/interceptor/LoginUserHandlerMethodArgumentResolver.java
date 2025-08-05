package com.rjyb.network_disk.config.interceptor;

import com.rjyb.network_disk.entity.sql.User;
import com.rjyb.network_disk.service.UserService;
import com.rjyb.network_disk.utils.Ug666TokenUtils;
import jakarta.annotation.Resource;
import lombok.NonNull;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * @author UG666
 * @date 2023/6/3 10:16
 * @description 保存登录用户信息类
 */
@Component
public class LoginUserHandlerMethodArgumentResolver implements HandlerMethodArgumentResolver {

    @Resource
    private UserService userService;

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(CurrentUser.class) && parameter.getParameterType().isAssignableFrom(User.class);
    }

    @Override
    public Object resolveArgument(@NonNull MethodParameter parameter, ModelAndViewContainer container, NativeWebRequest request, WebDataBinderFactory factory) {
        // header中获取用户token
        String token = request.getHeader("authorization");
        Integer userId = Ug666TokenUtils.getUserId(token);
        // 根据userId获取User信息。
        return userService.getById(userId);
    }
}
