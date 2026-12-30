package com.ruoyi.model;

import com.ruoyi.model.domain.ErpUnit;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 计量单位对象 erp_unit
 *
 * @author ruoyi
 * @date 2021-04-08
 */
@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
public class ErpUnitModel extends ErpUnit implements Serializable {

    private static final long serialVersionUID = 1L;

    private String createTimeBegin;

    private String createTimeEnd;
}
