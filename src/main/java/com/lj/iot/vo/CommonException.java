package com.lj.iot.vo;

/**
 * @author ykl
 * @since 2024/1/23
 */

public class CommonException extends RuntimeException {
    private Integer code;
    private String msg;

    public CommonException(Integer code, String message) {
        super(message);
        this.msg = message;
        this.code = code;
    }

    public static CommonException SUCCESS() {
        return new CommonException(0,"OK");
    }

    public static CommonException FAILURE() {
        return new CommonException(-1, "FAILURE");
    }

    public static CommonException FAILURE(String message) {
        return new CommonException(-1, message);
    }

    public static CommonException ERROR(String message) {
        return new CommonException(-1, message);
    }

    public static CommonException INSTANCE(Integer code, String message) {
        return new CommonException(code, message);
    }

    public Integer getCode() {
        return this.code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMsg() {
        return this.msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}

