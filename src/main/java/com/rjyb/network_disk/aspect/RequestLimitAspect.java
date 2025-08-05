package com.rjyb.network_disk.aspect;

import com.rjyb.network_disk.entity.result.Result;
import jakarta.servlet.http.HttpServletRequest;
import net.jodah.expiringmap.ExpirationPolicy;
import net.jodah.expiringmap.ExpiringMap;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * @author UG666
 * @date 2023/6/9 12:28
 * @description 请求限制AOP
 */
@Aspect
@Component
public class RequestLimitAspect {
    private static final ConcurrentHashMap<String, ExpiringMap<String, Integer>> book = new ConcurrentHashMap<>();
    // 定义切点
    // 让所有有@LimitRequest注解的方法都执行切面方法
    @Pointcut("@annotation(requestLimit)")
    public void requestLimitService(RequestLimit requestLimit) {
    }

    @Around(value = "requestLimitService(requestLimit)", argNames = "pjp,requestLimit")
    public Object doAround(ProceedingJoinPoint pjp, RequestLimit requestLimit) throws Throwable {
        // 获得request对象
        RequestAttributes ra = RequestContextHolder.getRequestAttributes();
        ServletRequestAttributes sra = (ServletRequestAttributes) ra;
        HttpServletRequest request = sra.getRequest();
        // 获取Map对象， 如果没有则返回默认值
        // 第一个参数是key， 第二个参数是默认值
        ExpiringMap<String, Integer> map = book.getOrDefault(request.getRequestURI(), ExpiringMap.builder().variableExpiration().build());
        Integer uCount = map.getOrDefault(request.getRemoteAddr(), 0);

        if (uCount >= requestLimit.maxCount()) { // 超过次数，不执行目标方法
            //这里的返回对象类型根据controller方法的返回方式一致
            return Result.error(3333,"接口访问次数超过限制,请60秒重试");
        } else if (uCount == 0){ // 第一次请求时，设置开始有效时间
            map.put(request.getRemoteAddr(), uCount + 1, ExpirationPolicy.CREATED, requestLimit.second(), TimeUnit.SECONDS);
        } else { // 未超过次数， 记录数据加一
            map.put(request.getRemoteAddr(), uCount + 1);
        }
        book.put(request.getRequestURI(), map);
        // result的值就是被拦截方法的返回值
        return pjp.proceed();
    }
}
