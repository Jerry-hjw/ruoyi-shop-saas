package com.ruoyi.shop.model;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.shop.domain.ShopChangeExchangeDetail;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class ShopChangeExchangeModel implements Serializable {

    private static final long serialVersionUID=1L;


    /** ID */
    private Long id;

    /** 申请人 */
    private Long creator;

    private String creatorName;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 审批人 */
    private Long approver;

    private String approveName;

    /** 审批时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;


    /** 狀態：0-待审批,1-处理中,2-已完成,3-已拒绝,4-已取消 */
    private Integer status;

    /** 备注 */
    private String remark;

    /** 审批状态 1,审批拒绝 2,审批成功*/
    private Integer approveStatus;

    /** 拒絕原因 */
    private String rejectReason;


    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeBegin;

    /** 创建结束时间 */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeEnd;


    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTimeBegin;

    /** 创建结束时间 */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTimeEnd;


    private List<ShopChangeExchangeDetail> exchangeRatelist;


}
