package com.ruoyi.erp.common.enums;

import lombok.Getter;

/**
 * @description:
 * @author: genlin.Li
 * @create: 2023-04-27 14:55
 **/

@Getter
public enum ErpSyncDataStatusEnums {

    NOT_SYNC(0,"未同步"),
    SYNC_ING(1,"同步中"),
    SYNC_FINISH(2,"同步完成");

    private Integer code;
    private String name;


    ErpSyncDataStatusEnums(Integer code, String name) {
        this.code = code;
        this.name = name;
    }
}
