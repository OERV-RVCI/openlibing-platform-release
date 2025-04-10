/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2020-2020. All rights reserved.
 *
 */

package com.openlibing.platformrelease.common.exception;

import com.alibaba.fastjson2.JSONException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.UnsatisfiedServletRequestParameterException;

import java.io.EOFException;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.FileAlreadyExistsException;
import java.text.ParseException;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;



/**
 * 系统公共状态码定义范围（共7位） :
 * 第一位：责任方：客户端以4开头；服务器以5开头；
 * 第二，三位： 微服务，01表示framework,
 * 第四，五位： 功能模块，
 * 第六，七位： 错误类型，
 */
public enum ErrorCode {
    // 通用异常，对于未在下列明确标注的异常类型
    GENERAL_EXCEPTION(null, 5010000, "异常", "请联系OpenLiBing开发人员排查"),

    /**
     * ****************************参数校验  4010101-4010199 ****************************************************
     */

    // 这个异常表示请求参数不能被正确转换为控制器方法中指定的类型。当请求参数的类型与控制器方法中的参数类型不匹配时，会抛出这个异常
    UNSATISFIED_SERVLET_REQUEST_PARAMETER_EXCEPTION(UnsatisfiedServletRequestParameterException.class, 4010101, "请求参数的类型与方法中的参数类型不匹配", "请确认参数是否正确"),

    // 这个异常表示期望的请求参数不存在。当你的控制器方法期望一个请求参数，但是在实际的请求中没有提供时，就会抛出这个异常
    MISSING_SERVLET_REQUEST_PARAMETER_EXCEPTION(MissingServletRequestParameterException.class, 4010102, "缺少请求参数", "请确认参数是否正确"),

    // 方法参数不合法异常
    METHOD_ARGUMENT_NOT_VALID_EXCEPTION(MethodArgumentNotValidException.class, 4010103, "方法参数不合法", "请确认参数是否正确"),

    // 发生在尝试将JSON字符串解析为Java对象时，但JSON的结构与Java对象的期望结构不匹配
    MISMATCHED_INPUT_EXCEPTION(MismatchedInputException.class, 4010104, " JSON 反序列化时输入数据与目标对象类型不匹配", "请确认参数是否正确"),

    // 通常发生在接收客户端发送的数据时，数据的格式不正确或者无法被解析为相应的对象
    HTTP_MESSAGE_NOT_READABLE_EXCEPTION(HttpMessageNotReadableException.class, 4010105, "数据的格式不正确或者无法被解析", "请确认参数是否正确"),

    // 参数不合法
    Illegal_Argument_Exception(IllegalArgumentException.class, 4010106, "参数不合法", "请联系OpenLiBing开发人员排查"),

    /**
     * ****************************参数解析  5010201-5010299 ****************************************************
     */

    // 数组下标越界
    INDEX_OUT_OF_BOUNDS_EXCEPTION(IndexOutOfBoundsException.class, 5010201, "数组下标越界", "请联系OpenLiBing开发人员排查"),

    // 算术异常
    ARITHMETIC_EXCEPTION(ArithmeticException.class, 5010202, "算术异常", "请联系OpenLiBing开发人员排查"),

    // 负数组长度异常
    NEGATIVE_ARRAYSIZE_EXCEPTION(NegativeArraySizeException.class, 5010203, "负数组长度异常", "请联系OpenLiBing开发人员排查"),

    /**
     * ****************************文件异常 5010301-5010399 ****************************************************
     */

    // IO异常
    IO_EXCEPTION(IOException.class, 5010301, "IO异常", "请联系OpenLiBing开发人员排查"),

    // 文件不存在
    FILE_NOT_FOUND_EXCEPTION(FileNotFoundException.class, 5010301, "文件不存在", "请联系OpenLiBing开发人员排查"),

    // 文件已存在
    FILE_ALREADY_EXISTS_EXCEPTION(FileAlreadyExistsException.class, 5010302, "文件已存在", "请联系OpenLiBing开发人员排查"),

    // 删除非空目录
    DIRECTORY_NOT_EMPTY_EXCEPTION(DirectoryNotEmptyException.class, 5010303, "删除非空目录", "请联系OpenLiBing开发人员排查"),

    // 文件结束异常
    EOF_EXCEPTION(EOFException.class, 5010304, "文件结束异常", "请联系OpenLiBing开发人员排查"),

    /**
     * ****************************数据解析/转换异常 5010401-5010499 ****************************************************
     */

    // 空指针异常
    NULL_POINTER_EXCEPTION(NullPointerException.class, 5010401, "空指针", "请联系OpenLiBing开发人员排查"),

    // 类型转换异常
    CLASS_CAST_EXCEPTION(ClassCastException.class, 5010402, "类型转换异常", "请联系OpenLiBing开发人员排查"),

    // 数字格式转换异常
    NUMBER_FORMAT_EXCEPTION(NumberFormatException.class, 5010403, "数字格式转换异常", "请联系OpenLiBing开发人员排查"),

    // json解析异常
    JSON_EXCEPTION(JSONException.class, 5010404, "json解析异常", "请联系OpenLiBing开发人员排查"),

    // 时间转换异常
    PARSE_EXCEPTION(ParseException.class, 5010405, "时间转换异常", "请联系OpenLiBing开发人员排查"),

    /**
     * ****************************类/方法异常 5010501-5010599 ****************************************************
     */

    // 不支持方法调用
    HTTP_REQUEST_METHOD_NOT_SUPPORTED_EXCEPTION(HttpRequestMethodNotSupportedException.class, 5010501, "不支持的方法调用", "请确认调用方法是否正确，如：POST接口用GET请求调用"),

    // 找不到指定类
    Class_Not_Found_Exception(ClassNotFoundException.class, 5010502, "找不到指定类", "请联系OpenLiBing开发人员排查"),

    // 对类的访问被拒绝异常
    ILLEGAL_ACCESS_EXCEPTION(IllegalAccessException.class, 5010503, "对类的访问被拒绝异常", "请联系OpenLiBing开发人员排查"),

    // 非法访问异常
    BIND_EXCEPTION(BindException.class, 5010504, "非法访问异常", "请联系OpenLiBing开发人员排查"),

    // 请求的方法不存在异常
    NO_SUCH_METHOD_EXCEPTION(NoSuchMethodException.class, 5010505, "请求的方法不存在异常", "请联系OpenLiBing开发人员排查"),

    /**
     * ****************************线程 5010701-5010799 ****************************************************
     */

    // 与Future和Executor相关的任务执行过程中抛出。它表示由于在执行任务的过程中出现了异常，而导致无法获取任务的结果。
    EXECUTION_EXCEPTION(ExecutionException.class, 5010701, "Future和Executor相关的任务执行失败", "请联系OpenLiBing开发人员排查"),

    // 当一个线程处于阻塞状态（如调用 sleep()、wait() 或者在等待锁时）时，另一个线程可以通过调用 interrupt() 方法来中断该线程。就会抛出此异常
    INTERRUPTED_EXCEPTION(InterruptedException.class, 5010702, "线程异常", "请联系OpenLiBing开发人员排查"),

    // 当尝试对线程进行不合法的操作时，比如对已经启动的线程再次调用 start() 方法，就会抛出此异常
    ILLEGAL_THREAD_STATE_EXCEPTION(IllegalThreadStateException.class, 5010703, "线程异常", "请联系OpenLiBing开发人员排查"),

    // 在使用 synchronized 关键字或者 ReentrantLock 时，如果在非法的情况下调用了 wait()、notify() 或者 notifyAll() 方法，就会抛出此异常
    ILLEGAL_MONITOR_STATE_EXCEPTION(IllegalMonitorStateException.class, 5010704, "线程异常", "请联系OpenLiBing开发人员排查"),

    /**
     * ****************************自定义异常类型 5010801-5010899 ****************************************************
     */


    // 入参校验AOP抛出的异常
    INPUT_VALIDATE_ERROR(InputValidateException.class, 5010801, "入参校验失败", "请确认参数是否正确"),

    // 三段式加解密异常
    CRYPTO_EXCEPTION(CryptoException.class, 5010802, "加解密异常", "请联系OpenLiBing开发人员排查"),



    /**
     * ****************************其他 5010901-5010999 ****************************************************
     */

    // 在使用迭代器遍历集合的过程中，如果在遍历过程中修改了集合的结构（如添加或删除元素），就会抛出 ConcurrentModificationException 异常。
    CONCURRENT_MODIFICATION_EXCEPTION(ConcurrentModificationException.class, 5010901, "并发修改异常", "请联系OpenLiBing开发人员排查"),

    // 操作错误异常
    UN_SUPPORTED_OPERATION_EXCEPTION(UnsupportedOperationException.class, 5010902, "操作错误异常", "请联系OpenLiBing开发人员排查"),

    // 内存溢出异常,包括内存溢出和内存泄漏，但是由于内存不足引起的(堆溢出：Java heap space,方法区溢出:PermGen space)
    OUTOF_MEMORY_ERROR(OutOfMemoryError.class, 5010903, "内存溢出异常", "请联系OpenLiBing开发人员排查"),

    // 超时异常
    TIMEOUT_EXCEPTION(TimeoutException.class, 5010904, "超时", "请联系OpenLiBing开发人员排查");

    /**
     * 异常类型
     */
    private Class exceptionClass;

    /**
     * 错误码
     */
    private int errorCode;

    /**
     * 错误信息
     */
    private String errorMsg;

    /**
     * 提示信息
     */
    private String adviceMsg;

    ErrorCode(Class exceptionClass, int errorCode, String errorMsg, String adviceMsg) {
        this.exceptionClass = exceptionClass;
        this.errorCode = errorCode;
        this.errorMsg = errorMsg;
        this.adviceMsg = adviceMsg;
    }

    /**
     * 错误码
     *
     * @return int
     */
    public int code() {
        return this.errorCode;
    }

    /**
     * 错误信息
     *
     * @return String
     */
    public String errorMsg() {
        return this.errorMsg;
    }

    /**
     * 建议信息
     *
     * @return String
     */
    public String adviceMsg() {
        return this.adviceMsg;
    }

    /**
     * 异常类型
     *
     * @return
     */
    public Class exceptionClass() {
        return this.exceptionClass;
    }

    /**
     * 异常信息集合
     *
     * @return Map<Class, Object>  key：异常类型 value:状态码和异常信息
     */
    public static final Map<Class, Map<String, Object>> exceptionInfo() {
        Map<Class, Map<String, Object>> errorMap = new HashMap<>();
        for (ErrorCode errorCode : values()) {
            Class exceptionType = errorCode.exceptionClass();
            if (exceptionType == null) { // 通用异常不用封装，key为null
                continue;
            }
            Map<String, Object> exceptionMap = new HashMap<>();
            exceptionMap.put("code", errorCode.code());
            exceptionMap.put("errorMsg", errorCode.errorMsg());
            exceptionMap.put("adviceMsg", errorCode.adviceMsg());
            errorMap.put(exceptionType, exceptionMap);
        }
        return errorMap;
    }
}
