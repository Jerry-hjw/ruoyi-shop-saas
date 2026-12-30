package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 秒殺活動時間对象 shop_secondkill_activity_time
 *
 * @author ruoyi
 * @date 2021-02-04
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_secondkill_activity_time")
@KeySequence(value = "seq_shop_secondkill_activity_time")
public class ShopSecondkillActivityTime implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;

    /** 名稱 */
    @Excel(name = "名稱")
    private String name;

    /** 開始時間 */
    @Excel(name = "開始時間" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "HH:mm:ss")
    private Date beginTime;

    /** 結束時間 */
    @Excel(name = "結束時間" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "HH:mm:ss")
    private Date endTime;

    /** 狀態 */
    @Excel(name = "狀態")
    private String status;

    /** 秒殺活動 */
    @Excel(name = "秒殺活動")
    private Long activityId;

    /** 創建時間 */
    private Date createTime;

    @TableField(exist = false)
    private String beginTimeStr;

    @TableField(exist = false)
    private String endTimeStr;

}
