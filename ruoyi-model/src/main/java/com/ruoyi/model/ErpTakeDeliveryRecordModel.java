package com.ruoyi.model;

import com.ruoyi.model.domain.ErpTakeDeliveryRecord;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
public class ErpTakeDeliveryRecordModel extends ErpTakeDeliveryRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    private List<Integer> StockOutStatusList;
}
