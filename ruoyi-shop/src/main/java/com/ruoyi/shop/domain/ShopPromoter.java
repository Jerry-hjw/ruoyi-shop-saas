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

@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_promoter")
@KeySequence(value = "seq_shop_promoter")
public class ShopPromoter implements Serializable {

    /** 主键id */
    @TableId(value = "id")
    private String id;

    /** 会员id */
    private Long memberId;

    /** 所属分销商的ID */
    private Long distributorId;

    /** "帐号状态:0->未认证；1->已认证(正常状态);2->禁用状态")*/
    private Integer status;

    /** 销售员的推荐码(UUID) */
    private String promotionCode;

    /** 姓名 */
    private String name;

    /** 创建时间 */
    private Date createTime;
}
