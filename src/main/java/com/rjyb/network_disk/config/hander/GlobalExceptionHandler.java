package com.rjyb.network_disk.config.hander;

import com.rjyb.network_disk.config.ServiceException;
import com.rjyb.network_disk.entity.result.Result;
import com.rjyb.network_disk.entity.result.ResultCodeEnum;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.javassist.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.Objects;


@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {


    /**-------- 通用异常处理方法 --------**/
    @ExceptionHandler(Exception.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<String> error(Exception e) {
        e.printStackTrace();
        log.error("全局异常捕获：" + e);
        return Result.error();    // 通用异常结果
    }

    /**-------- 指定异常处理方法 --------**/
    @ExceptionHandler(NotFoundException.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<String> error(NullPointerException e) {
        e.printStackTrace();
        log.error("全局异常捕获：" + e);
        return Result.error(ResultCodeEnum.NULL_POINT.getCode(), ResultCodeEnum.NULL_POINT.getMsg());
    }

    /**-------- 下标越界处理方法 --------**/
    @ExceptionHandler(IndexOutOfBoundsException.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<String> error(IndexOutOfBoundsException e) {
        e.printStackTrace();
        log.error("全局异常捕获：" + e);
        return Result.error(ResultCodeEnum.INDEX_OUT_OF_BOUNDS.getCode(), ResultCodeEnum.INDEX_OUT_OF_BOUNDS.getMsg());
    }

    /**
     * 方法参数校验
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<String> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        log.error(e.getMessage(), e);
        return Result.error(ResultCodeEnum.PARAM_ERROR.getCode(), Objects.requireNonNull(e.getBindingResult().getFieldError()).getDefaultMessage());
    }

    /**
     * 方法参数校验
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<String> handleMethodArgumentNotValidException(ConstraintViolationException e) {
        log.error(e.getMessage(), e);
        return Result.error(ResultCodeEnum.PARAM_ERROR.getCode(), e.getMessage());
    }




    /**-------- 自定义定异常处理方法 --------**/
    @ExceptionHandler(ServiceException.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.OK)
    public Result<String> error(ServiceException e) {
        e.printStackTrace();
        log.error("全局自定义异常捕获：" + e);
        return Result.error(e.getCode(), e.getMessage());
    }

}
