package com.ruoyi.common.core.domain;

import lombok.Data;

@Data
public class ErrorResult {
    private Integer code;

    private String massage;

    public ErrorResult(Integer code, String massage) {
        this.code = code;
        this.massage = massage;
    }
}