package com.ruoyi.model.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 平台对象 erp_platform
 *
 * @author ruoyi
 * @date 2023-04-21
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("erp_platform")
@KeySequence(value = "seq_erp_platform")
public class ErpPlatform implements Serializable {

private static final long serialVersionUID=1L;


    /** $column.columnComment */
    @TableId(value = "id")
    private Long id;

    /** 平台名称 */
    @Excel(name = "平台名称")
    private String platformName;

    /** 平台名称简写 */
    @Excel(name = "平台名称简写")
    private String abbreviation;

    /** 平台API地址 */
    @Excel(name = "平台API地址")
    private String apiUrl;

    /** 平台API密钥 */
    @Excel(name = "平台API密钥")
    private String apiKey;

    /** 网址 */
    @Excel(name = "网址")
    private String websiteUrl;

    /** 公司地址 */
    @Excel(name = "公司地址")
    private String address;

    /** 公司联系人姓名 */
    @Excel(name = "公司联系人姓名")
    private String contactsName;

    /** 公司联系人电话 */
    @Excel(name = "公司联系人电话")
    private String contactsTel;

    /** 公司联系邮箱 */
    @Excel(name = "公司联系邮箱")
    private String email;

    /** 缺省仓库ID */
    @Excel(name = "缺省仓库ID")
    private Long defaultWarehouseId;

    @Excel(name = "缺省保税仓ID")
    private Long bondedWarehouseId;
    /** 平台交易币别 */
    @Excel(name = "平台交易币别")
    private String currency;
}
