package com.ruoyi.shop.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * real_time_data_log
 *
 * @author zhengyu	
 * @date 2011-11-20
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("real_time_data_log")
@KeySequence(value = "seq_real_time_data_log")
public class RealTimeDataLog implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;
    /**
     * 接收到有参数
     */
    private String param;
    /**
     * 订单编号(shop_order.sub_order_id)
     */
    private String orderNo;
    /**
     * session ID
     */
    private String sessionId;
    /**
     * 0-已接收， 1-已推送
     */
    private Integer status;
    
    private String remark;
    
    private Date createTime;
    private Date updateTime;
}
