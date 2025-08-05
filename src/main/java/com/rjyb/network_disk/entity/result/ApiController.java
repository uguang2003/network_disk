package com.rjyb.network_disk.entity.result;

/**
 * @author UG666
 * @date 2023/5/19 11:49
 * @description 自定义的控制层方法类
 */
public class ApiController {

    /**
     * 请求成功
     *
     * @return Result
     */
    protected <T> Result<T> success() {
        return Result.success();
    }
    /**
     * 请求成功
     *
     * @param data 数据内容
     * @return Result
     */
    protected <T> Result<T> success(T data) {
        return Result.success(data);
    }
    /**
     * 请求成功
     *
     * @param msg 提示内容
     * @return Result
     */
    protected <T> Result<T> success(String msg) {
        return Result.success(msg);
    }
    /**
     * 请求成功
     *
     * @param msg  提示内容
     * @param data 数据内容
     * @return Result
     */
    protected <T> Result<T> success(String msg, T data) {
        return Result.success(msg, data);
    }





    /**
     * 请求失败
     *
     * @param   msg 提示内容
     * @return Result
     */
    protected <T> Result<T> error(String msg) {
        return Result.error(msg);
    }
    /**
     * 请求失败
     *
     * @param   code 状态码
     * @param   msg 提示内容
     * @return Result
     */
    protected <T> Result<T> error(Integer code, String msg) {
        return Result.error(code, msg);
    }
    /**
     * 失败,使用CodeMsg状态码,返回消息,无返回数据
     *
     * @param resultCode CodeMsg,参数如下:
     *                   <p> code 状态码
     *                   <p> msg  返回消息
     * @param <T>        返回类泛型
     * @return 通用返回Result
     */
    protected static <T> Result<T> error(ResultCode resultCode) {
        return Result.error(resultCode);
    }
}
