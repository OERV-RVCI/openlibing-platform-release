package com.openlibing.common.exception;

import com.openlibing.common.domain.DataResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.Objects;

/**
 * 全局异常处理
 *
 * @since: 2024/5/21 9:52
 */
@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 方法调用不支持
     *
     * @param e 异常信息
     * @return MultiResponse
     */
    @ResponseBody
    @ExceptionHandler(value = Throwable.class)
    public DataResult<Object> globalException(HttpServletRequest request, Throwable e) {
        LOGGER.error("{}  -- {}：{}", request.getRequestURI(), e.getClass().toString(), e.getMessage());
        StackTraceElement[] stackTraceElements = e.getStackTrace();
        if (stackTraceElements != null && stackTraceElements.length > 0) { // 打印具体的错误代码行
            StackTraceElement element = stackTraceElements[0];
            LOGGER.error("-- error class:{} .  -- error fileName:{} . -- error code lineNumber:{} .", element.getClassName(), element.getFileName(), element.getLineNumber());
        }
        Map<String, Object> exceptionInfo = ErrorCode.exceptionInfo().get(e.getClass()); // 获取异常类型对应的错误码、错误提示
        if (Objects.isNull(exceptionInfo) || exceptionInfo.size() == 0) { // 通用异常封装
            return new DataResult<>(ErrorCode.GENERAL_EXCEPTION.code(), ErrorCode.GENERAL_EXCEPTION.errorMsg(), ErrorCode.GENERAL_EXCEPTION.adviceMsg());
        } else {
            // code无对应值时，使用通用异常的状态码
            int code = Objects.nonNull(exceptionInfo.get("code")) ? Integer.parseInt(exceptionInfo.get("code").toString()) : ErrorCode.GENERAL_EXCEPTION.code();
            String errorMsg = Objects.toString(exceptionInfo.get("errorMsg"), ErrorCode.GENERAL_EXCEPTION.errorMsg());
            return new DataResult<>(code, errorMsg, exceptionInfo.get("adviceMsg"));
        }
    }
}
