package com.ruoyi.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
public class ErpStockTransferModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private String fromWarehouseName;

    private String toWarehouseName;

    private List<ErpStockTransferDetailModel> stockTransferDetail;

    private Long id;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date transferTime;

    private Long creator;

    private String creatorName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;

    private Long approver;

    private String approverName;

    private Integer status;

    private String rejectReason;

    private String remark;

    private Long fromWarehouseId;

    private Long toWarehouseId;

    private Long fromWarehouseSubId;

    private Long toWarehouseSubId;

    private Integer fromWarehouseType;

    private Integer toWarehouseType;

    private String transferTimeBegin;

    private String transferTimeEnd;

    private String approveTimeBegin;

    private String approveTimeEnd;

}
