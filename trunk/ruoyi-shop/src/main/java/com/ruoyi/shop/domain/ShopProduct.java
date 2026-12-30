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
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品信息对象 shop_product
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@TableName("shop_product")
@KeySequence(value = "seq_shop_product")
public class ShopProduct implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键 */
    @TableId(value = "id")
    private Long id;

    /** 品牌ID */
    @Excel(name = "品牌ID")
    private Long brandId;

    /** 商品种类ID */
    @Excel(name = "商品种类ID")
    private Long productCategoryId;

    /** 模板ID */
    @Excel(name = "模板ID")
    private Long feightTemplateId;

    /** 商品属性类别ID */
    @Excel(name = "商品属性类别ID")
    private Long productAttributeCategoryId;

    /** 名称 */
    @Excel(name = "名称")
    private String name;

    /** 图片 */
    @Excel(name = "图片")
    private String pic;

    /** 货号 */
    @Excel(name = "货号")
    private String productSn;

    /** 删除状态：0-&gt;未删除；1-&gt;已删除 */
    @Excel(name = "删除状态：0-&gt;未删除；1-&gt;已删除")
    private Integer deleteStatus;

    /** 上架状态：0-&gt;下架；1-&gt;上架 */
    @Excel(name = "上架状态：0-&gt;下架；1-&gt;上架")
    private Integer publishStatus;

    /** 新品状态:0-&gt;不是新品；1-&gt;新品 */
    @Excel(name = "新品状态:0-&gt;不是新品；1-&gt;新品")
    private Integer newStatus;

    /** 推荐状态；0-&gt;不推荐；1-&gt;推荐 */
    @Excel(name = "推荐状态；0-&gt;不推荐；1-&gt;推荐")
    private Integer recommandStatus;

    /** 审核状态：0-&gt;未审核；1-&gt;审核通过 */
    @Excel(name = "审核状态：0-&gt;未审核；1-&gt;审核通过")
    private Integer verifyStatus;

    /** 排序 */
    @Excel(name = "排序")
    private Long sort;

    /** 销量 */
    @Excel(name = "销量")
    private Long sale;

    /** 价格 */
    @Excel(name = "价格")
    private BigDecimal price;

    /** 促销价格 */
    @Excel(name = "促销价格")
    private BigDecimal promotionPrice;

    /** 赠送的成长值 */
    @Excel(name = "赠送的成长值")
    private Long giftGrowth;

    /** 赠送的积分 */
    @Excel(name = "赠送的积分")
    private Long giftPoint;

    /** 限制使用的积分数 */
    @Excel(name = "限制使用的积分数")
    private Long usePointLimit;

    /** 副标题 */
    @Excel(name = "副标题")
    private String subTitle;

    /** 商品描述 */
    @Excel(name = "商品描述")
    private String description;

    /** 零售价 */
    @Excel(name = "零售价")
    private BigDecimal originalPrice;

    /** 库存 */
    @Excel(name = "库存")
    private Long stock;

    /** 库存预警值 */
    @Excel(name = "库存预警值")
    private Long lowStock;

    /** 单位 */
    @Excel(name = "单位")
    private String unit;

    /** 商品重量，默认为克 */
    @Excel(name = "商品重量，默认为克")
    private BigDecimal weight;

    /** 是否为预告商品：0-&gt;不是；1-&gt;是 */
    @Excel(name = "是否为预告商品：0-&gt;不是；1-&gt;是")
    private Integer previewStatus;

    /** 以逗号分割的产品服务：1-&gt;无忧退货；2-&gt;快速退款；3-&gt;免费包邮 */
    @Excel(name = "以逗号分割的产品服务：1-&gt;无忧退货；2-&gt;快速退款；3-&gt;免费包邮")
    private String serviceIds;

    /** 关键字 */
    @Excel(name = "关键字")
    private String keywords;

    /** 注释 */
    @Excel(name = "注释")
    private String note;

    /** 画册图片，连产品图片限制为5张，以逗号分割 */
    @Excel(name = "画册图片，连产品图片限制为5张，以逗号分割")
    private String albumPics;

    /** 详情标题 */
    @Excel(name = "详情标题")
    private String detailTitle;

    /** 详情说明 */
    @Excel(name = "详情说明")
    private String detailDesc;

    /** 产品详情网页内容 */
    @Excel(name = "产品详情网页内容")
    private String detailHtml;

    /** 移动端网页详情 */
    @Excel(name = "移动端网页详情")
    private String detailMobileHtml;

    /** 促销开始时间 */
    @Excel(name = "促销开始时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date promotionStartTime;

    /** 促销结束时间 */
    @Excel(name = "促销结束时间" , width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date promotionEndTime;

    /** 活动限购数量 */
    @Excel(name = "活动限购数量")
    private Long promotionPerLimit;

    /** 促销类型：0-&gt;没有促销使用原价;1-&gt;使用促销价；2-&gt;使用会员价；3-&gt;使用阶梯价格；4-&gt;使用满减价格；5-&gt;限时购 */
    @Excel(name = "促销类型：0-&gt;没有促销使用原价;1-&gt;使用促销价；2-&gt;使用会员价；3-&gt;使用阶梯价格；4-&gt;使用满减价格；5-&gt;限时购")
    private Integer promotionType;

    /** 品牌名称 */
    @Excel(name = "品牌名称")
    private String brandName;

    /** 商品分类名称 */
    @Excel(name = "商品分类名称")
    private String productCategoryName;

    /** 创建时间 */
    private Date createTime;

    /** 商品仓库类型 */
    private Integer warehouseType;

    /** 发货类型 */
    private Integer transFee;

    /** 运费 */
    private BigDecimal shipPrice;

    /** 进货价 */
    private BigDecimal costPrice;

    /** 商品类型：0 单品，1 套装 */
    private Integer productType;

    /** 套装原价合计 */
    private BigDecimal combinOriginalPrice;

    /** 运费模板ID */
    private Long transportTemplateId;

    /** 计量单位ID */
    private Long erpUnitId;

    /** 所选商品规格ID */
    private String selectedAttrSpecIds;

    /** 所选商品参数ID */
    private String selectedAttrParamIds;

    /**
     * 所属仓库（0,1,2）
     */
    private String belongWarehouse;

    /**
     * 单规格：0，多规格：1
     */
    private Integer specType;

    /**
     * 税率模板ID
     */
    @Excel(name = "税率模板ID")
    private Long rateTemplateId;

    /** 初级加盟价格 */
    private BigDecimal agentPrice;

    /** 高级加盟价格 */
    private BigDecimal secAgentPrice;

    /** 区域加盟价格 */
    private BigDecimal regionalAgentPrice;

    /** 省级加盟价格 */
    private BigDecimal provincialAgentPrice;

    /** pos专用更新时间 */
    private Date posUpdateTime;

    /** 生产酒庄ID */
    private Long codeOriginWineryId;

    /** 生产酒庄ID */
    private String codeOriginWineryCode;

    /** 是否是收藏品 */
    private Integer isCollection;

    @Excel(name = "RFID")
    private String rfId;

    /**
     * 是否可拆装：0：否；1：是(复合商品)
     * */
    private Integer isRemovable;

    //期酒价
    private BigDecimal enPrimeurPrice;

    /** 是否参与汇率浮动自动调价(0:不参与；1：参与) */
    private Integer exchangeAutoPrice;

    /** 自动调价目标币种 */
    private String exchangeCurrency;

    //汇率最低浮动比
    private BigDecimal exchangeFloatingRatio;
    //汇率最低浮动比
    private BigDecimal exchangeMaxFloatingRatio;

    //最低利润
    private BigDecimal exchangeMinProfit;

    //汇率
    private BigDecimal lastExchangeRate;
}
