package com.rjyb.network_disk.config;

/**
 * @author UG666
 * @date 2023/5/29 11:17
 * @description 自定义业务异常
 */
public class ServiceException extends RuntimeException{

    private Integer code;
    private String message;

    public ServiceException(Integer code, String message){
        this.message = message;
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    @Override
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
