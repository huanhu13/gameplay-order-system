package com.kmu.gameplay.exception;

/**
 * 业务校验异常：由 Service 抛出，Servlet 统一捕获后转成页面提示。
 * 与 SQLException（技术异常）区分开，避免“校验失败”和“数据库挂了”混为一谈。
 */
public class BusinessException extends Exception {

    public BusinessException(String message) {
        super(message);
    }
}
