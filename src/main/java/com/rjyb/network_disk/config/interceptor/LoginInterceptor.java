package com.rjyb.network_disk.config.interceptor;

import com.rjyb.network_disk.config.ServiceException;
import com.rjyb.network_disk.utils.Ug666TokenUtils;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * @author UG666
 * @date 2023/5/29 9:41
 * @description 登录拦截器
 */
@Slf4j
public class LoginInterceptor implements HandlerInterceptor {

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Override
    public boolean preHandle(HttpServletRequest request, @Nonnull HttpServletResponse response, @Nonnull Object handler) {
        //获取请求头中的token
        String token = request.getHeader(HttpHeaders.AUTHORIZATION);
        log.info(token);
        //判断token是否为空, 如果为空则返回false
        if (token != null) {
            if(Ug666TokenUtils.tokenVerify(token)){
                if(stringRedisTemplate.opsForValue().get("token:" + token) != null){
                    return true;
                }
                throw new ServiceException(4001 ,"token已过期");
            }
            throw new ServiceException(4001 ,"token无效");
        }
        return false;
    }
}
