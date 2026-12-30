package com.ruoyi.shop.domain;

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
import java.util.Date;

/**
 * 积分历史记录对象 shop_integration_change_history
 *
 * @author ruoyi
 * @date 2021-03-29
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_integration_change_history")
@KeySequence(value = "seq_shop_integration_change_history")
public class ShopIntegrationChangeHistory implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 会员ID
     */
    @Excel(name = "会员ID")
    private Long memberId;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 改变类型：0增加；1减少
     */
    @Excel(name = "改变类型")
    private Integer changeType;

    /**
     * 变更前积分
     */
    @Excel(name = "变更前积分")
    private Long beforeIntegration;

    /**
     * 积分改变数量
     */
    @Excel(name = "积分改变数量")
    private Long changeCount;

    /**
     * 操作人员
     */
    @Excel(name = "操作人员")
    private String operateMan;

    /**
     * 操作备注
     */
    @Excel(name = "操作备注")
    private String operateNote;

    /**
     * 积分来源：0登录；1评论；2注册；-1管理员修改
     */
    @Excel(name = "积分来源")
    private Integer sourceType;
}
