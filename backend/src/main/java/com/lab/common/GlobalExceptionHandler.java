package com.lab.common;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    @ResponseBody
    public Result<String> handleException(Exception e) {
        System.out.println("GlobalExceptionHandler caught exception: " + e.getClass().getName());
        System.out.println("Exception message: " + e.getMessage());
        e.printStackTrace();
        return Result.error("系统错误: " + e.getMessage());
    }
}
