package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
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
 * seckillActivity对象 shop_seckill_activity
 *
 * @author ruoyi
 * @date 2020-12-14
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_activity")
@KeySequence(value = "seq_shop_activity")
public class ShopActivity implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;

    /** 標題 */
    @Excel(name = "標題")
    private String title;

    /** 開始時間 */
    @Excel(name = "開始時間" , width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date beginTime;

    /** 結束時間 */
    @Excel(name = "結束時間" , width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /** LOGO */
    @Excel(name = "LOGO")
    private String logo;

    /** 活動大圖 */
    @Excel(name = "活動大圖")
    private String bigPic;

    /** PC大圖 */
    @Excel(name = "PC大圖")
    private String pcBigPic;

    /** 狀態（0：未開始 1：已開始 2：已暫停 3：已結束） */
    @Excel(name = "狀態" , readConverterExp = "0=：未開始,1=：已開始,2=：已暫停,3=：已結束")
    private String status;

    /** 排序 */
    @Excel(name = "排序")
    private Long sort;

    /** 創建時間 */
    private Date createTime;

    private Integer auditStatus;
}
