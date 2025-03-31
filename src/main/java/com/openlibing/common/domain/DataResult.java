/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2020-2020. All rights reserved.
 *
 */

package com.openlibing.common.domain;


import com.openlibing.common.constants.ResultStatusConstant;

/**
 * 通用RPC数据序列化传递对象
 *
 * @param <T>
 * @author kanghaijun
 * @since 2020-03-12
 */
public class DataResult<T> {
    private int code;

    private String msg;

    private T data;

    /**
     * 构造方法
     */
    private DataResult() {
    }

    /**
     * DataResult
     *
     * @param code code
     * @param msg msg
     * @param data data
     */
    public DataResult(int code, String msg, T data) {
        this();
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    /**
     * success
     *
     * @return DataResult
     */
    public static DataResult success() {
        DataResult result = new DataResult();
        result.setCode(ResultStatusConstant.SUCCESS.getCode());
        result.setMsg(ResultStatusConstant.SUCCESS.getMsg());
        return result;
    }

    /**
     * success
     *
     * @param data data
     * @return DataResult
     */
    public static DataResult success(Object data) {
        DataResult result = new DataResult();
        result.setCode(ResultStatusConstant.SUCCESS.getCode());
        result.setMsg(ResultStatusConstant.SUCCESS.getMsg());
        result.setData(data);
        return result;
    }

    /**
     * failure
     *
     * @param code code
     * @param message message
     * @return DataResult
     */
    public static DataResult failure(int code, String message) {
        DataResult result = new DataResult();
        result.setCode(code);
        result.setMsg(message);
        return result;
    }

    /**
     * failure
     *
     * @param code code
     * @param message message
     * @param data data
     * @return DataResult
     */
    public static DataResult failure(int code, String message, Object data) {
        DataResult result = new DataResult();
        result.setCode(code);
        result.setMsg(message);
        result.setData(data);
        return result;
    }

    /**
     * failure
     *
     * @param message message
     * @return DataResult
     */
    public static DataResult failure(String message) {
        DataResult result = new DataResult();
        result.setMsg(message);
        return result;
    }

    /**
     * paramError
     *
     * @return DataResult
     */
    public static DataResult paramError() {
        DataResult result = new DataResult();
        result.setCode(ResultStatusConstant.PARAM_ERROR.getCode());
        result.setMsg(ResultStatusConstant.PARAM_ERROR.getMsg());
        return result;
    }

    /**
     * userNotExist
     *
     * @return DataResult
     */
    public static DataResult userNotExist() {
        DataResult result = new DataResult();
        result.setCode(ResultStatusConstant.USER_NOT_EXIST.getCode());
        result.setMsg(ResultStatusConstant.USER_NOT_EXIST.getMsg());
        return result;
    }

    /**
     * userNotLogin
     *
     * @return DataResult
     */
    public static DataResult userNotLogin() {
        DataResult result = new DataResult();
        result.setCode(ResultStatusConstant.USER_NOT_LOGIN.getCode());
        result.setMsg(ResultStatusConstant.USER_NOT_LOGIN.getMsg());
        return result;
    }

    /**
     * userNotLogin
     *
     * @return DataResult
     */
    public static DataResult userNotAuthorized() {
        DataResult result = new DataResult();
        result.setCode(ResultStatusConstant.USER_NOT_LOGIN.getCode());
        result.setMsg(ResultStatusConstant.USER_NOT_LOGIN.getMsg());
        return result;
    }

    /**
     * ok
     *
     * @return boolean
     */
    public boolean ok() {
        return this.code == ResultStatusConstant.SUCCESS.getCode();
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Object getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
