package com.openlibing.platformrelease.openeuler.enums;

/**
 * @author chentao
 * @since 2022/12/1
 */
public enum ResponseEnum {

    /**
     * jenkins任务执行成功
     */
    JENKINS_HTTP_OK(201, ""),

    /**
     * 请求成功返回码
     */
    RESPONSE_SUCCESS_CODE(200, ""),

    /**
     * radiaTest测试请求成功返回码
     */
    SUCCESS_CODE_2000(2000, ""),

    /**
     * gitee api请求失败返回码
     */
    ERROR_CODE_401(401, ""),

    ERROR_CODE_5003(5003, ""),

    /**
     * gitee api请求失败返回码
     */
    ERROR_CODE_404(404, "");


    private final Integer code;
    private final String msg;

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    ResponseEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    @Override
    public String toString() {
        return "ResponseEnum{" + "code='" + code + '\'' + ", msg='" + msg + '\'' + "} " + super.toString();
    }
}
