package com.ruoyi.common.core.domain.model;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class ShopTakeDeliveryOperatorModel implements Serializable {
    /** 操作员id */
    private Long id;

    /** 操作员编号 */
    private String operatorSn;

    /** 创建时间 */
    private Date createTime;

    /** 账号 */
    private String account;

    /** 密码 */
    private String password;

    /** 账号状态（0：正常； 1：停用） */
    private Integer status;

    /** 修改时间 */
    private Date updateTime;

    private Long posId;

    /** POS机终端号 */
    private String terminalNumber;

    /** 取货点ID */
    private Long takePointId;

    /** 仓库类型 */
    private Integer warehouseType;

    /** 仓库编号 */
    private Long warehouseId;

    /**
     * 1.仓库 2.销售点
     */
    private Integer posType;


    /**
     * 销售点id
     */
    private Long salespointId;
    /**
     * 销售点类型：1-直营， 2-加盟店
     */
    private Integer salesPointType;
    /**
     * 子仓库 ID
     */
    private Long warehouseSubId;
    

}
