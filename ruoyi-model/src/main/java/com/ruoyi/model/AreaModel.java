package com.ruoyi.model;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class AreaModel {

    /**
     * ID
     */
    private Long id;

    /**
     * 区域名称
     */
    private String name;

    /**
     * 上一级名称ID（0=>一级分类）
     */
    private Long parentId;

    /**
     * 区域等级（0 => 国家 、1=>省份、2=>城市、3=>区县）
     */
    private Long level;

    /**
     * 创建时间
     */
    private Date createTime;

    private Boolean disabled;

    List<CityModel> cityModelList;
}
