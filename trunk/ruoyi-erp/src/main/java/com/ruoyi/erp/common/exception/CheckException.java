package com.ruoyi.erp.common.exception;

import java.util.List;

/**
 * 盘点异常
 *
 * @author haojun.wu
 */
public class CheckException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private Integer code;
    private String message;
    private List<String> messageList;

    public CheckException(String message, List<String> messageList, Integer code) {
        this.messageList = messageList;
        this.code = code;
        this.message = message;
    }

    public CheckException(String message) {
        this.message = message;
    }

    public CheckException(String message, Integer code) {
        this.message = message;
        this.code = code;
    }

    public CheckException(String message, Throwable e) {
        super(message, e);
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public Integer getCode() {
        return code;
    }

    public List<String> getMessageList() {
        return messageList;
    }
}
