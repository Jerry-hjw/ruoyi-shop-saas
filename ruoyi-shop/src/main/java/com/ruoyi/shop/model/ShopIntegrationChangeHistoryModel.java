package com.ruoyi.shop.model;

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
public class ShopIntegrationChangeHistoryModel implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 改变类型：0增加；1减少
     */
    @Excel(name = "改变类型")
    private Integer changeType;

    /**
     * 变动前积分
     */
    @Excel(name = "变动前积分")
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

    private Date beginTime;

    private Date endTime;

    private String memberUsername;

    private String phone;

    /**
     * 积分改动描述
     */
    private String changeDescription;

    private Long memberId;

    public static long getSerialVersionUID() {
        return serialVersionUID;
    }

    public Long getBeforeIntegration() {
        return beforeIntegration;
    }

    public void setBeforeIntegration(Long beforeIntegration) {
        this.beforeIntegration = beforeIntegration;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Integer getChangeType() {
        return changeType;
    }

    public void setChangeType(Integer changeType) {
        this.changeType = changeType;
    }

    public Long getChangeCount() {
        return changeCount;
    }

    public void setChangeCount(Long changeCount) {
        this.changeCount = changeCount;
    }

    public String getOperateMan() {
        return operateMan;
    }

    public void setOperateMan(String operateMan) {
        this.operateMan = operateMan;
    }

    public String getOperateNote() {
        return operateNote;
    }

    public void setOperateNote(String operateNote) {
        this.operateNote = operateNote;
    }

    public Integer getSourceType() {
        return sourceType;
    }

    public void setSourceType(Integer sourceType) {
        this.sourceType = sourceType;
    }

    public Date getBeginTime() {
        return beginTime;
    }

    public void setBeginTime(Date beginTime) {
        this.beginTime = beginTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public String getMemberUsername() {
        return memberUsername;
    }

    public void setMemberUsername(String memberUsername) {
        this.memberUsername = memberUsername;
    }

    public String getChangeDescription() {
        return changeDescription;
    }

    public void setChangeDescription(String changeDescription) {
        this.changeDescription = changeDescription;
    }

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }
}
