package com.markerhub.common.exception;

import com.markerhub.common.lang.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.ShiroException;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(value = ShiroException.class)
    public Result handler(ShiroException e) {
        log.warn("权限异常：{}", e.getMessage(), e);
        return Result.fail(401, message(e, "没有访问权限"), null);
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public Result handler(MethodArgumentNotValidException e) {
        log.warn("实体校验异常：{}", e.getMessage(), e);
        BindingResult bindingResult = e.getBindingResult();

        String msg = bindingResult.getAllErrors().stream()
                .findFirst()
                .map(ObjectError::getDefaultMessage)
                .orElse("参数校验失败");

        return Result.fail(msg);
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(value = IllegalArgumentException.class)
    public Result handler(IllegalArgumentException e) {
        log.warn("Assert异常：{}", e.getMessage(), e);
        return Result.fail(message(e, "参数不合法"));
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(value = RuntimeException.class)
    public Result handler(RuntimeException e) {
        log.error("运行时异常：{}", e.getMessage(), e);
        return Result.fail(message(e, "系统繁忙，请稍后再试"));
    }

    /**
     * 兜底处理，避免异常直接以错误页/堆栈的形式返回给前端
     */
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(value = Exception.class)
    public Result handler(Exception e) {
        log.error("系统异常：{}", e.getMessage(), e);
        return Result.fail(500, "系统异常，请联系管理员", null);
    }

    private String message(Exception e, String defaultMessage) {
        return StringUtils.hasText(e.getMessage()) ? e.getMessage() : defaultMessage;
    }

}
