package com.rjyb.network_disk.utils;


import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTPayload;
import cn.hutool.jwt.JWTUtil;
import com.rjyb.network_disk.config.ServiceException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @author UG666
 * @date 2023/5/20 14:32
 * @description token工具类
 */
@Component
public class Ug666TokenUtils {

    private static String key;

    @Value(value = "${token.key}")
    public void setKey(String key){
        Ug666TokenUtils.key = key;
    }


    public static String createToken(Integer userId, String account){
        DateTime now = DateTime.now();
        //过期时间60分钟
        DateTime newTime = now.offsetNew(DateField.HOUR, 24 * 7);

        Map<String,Object> payload = new HashMap<>();
        //签发时间
        payload.put(JWTPayload.ISSUED_AT, now);
        //过期时间
        payload.put(JWTPayload.EXPIRES_AT, newTime);
        //生效时间
        payload.put(JWTPayload.NOT_BEFORE, now);
        //载荷
        payload.put("userId", userId);
        payload.put("account", account);

        return JWTUtil.createToken(payload, key.getBytes());
    }


    public static boolean tokenVerify(String token){
        JWT jwt = JWTUtil.parseToken(token);
        //验证秘钥
        boolean verifyKey = jwt.setKey(key.getBytes()).verify();
        //验证时间
        boolean verifyTime = jwt.validate(0);

        return verifyKey && verifyTime;
    }


    public static Integer getUserId(String token){
        try {
            JWT jwt = JWTUtil.parseToken(token);
            return Integer.parseInt(String.valueOf(jwt.getPayload("userId")));
        } catch (Exception e){
            throw  new ServiceException(4001, "token验证异常");
        }
    }

}
