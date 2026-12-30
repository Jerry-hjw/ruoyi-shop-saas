package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.PosNeedPrintRfidModel;
import com.ruoyi.pos.model.PosPrintRfidModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * GetWarehouseResponseBody
 *
 * @author ruoyi
 */
@Data
public class GetPrintRfidListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "打印速度")
    private Integer printSpeed;

    @ApiModelProperty(value = "打印黑度")
    private Integer printDarkness;

    @ApiModelProperty(value = "打印机分辨率")
    private Integer printDPI;

    @ApiModelProperty(value = "标签高度")
    private Float labelHeight;

    @ApiModelProperty(value = "标签宽度")
    private Float labelWidth;

    @ApiModelProperty(value = "标签间隙")
    private Float gapHeight;

    @ApiModelProperty(value = "名称X坐标")
    private Float nameX;

    @ApiModelProperty(value = "名称Y坐标")
    private Float nameY;

    @ApiModelProperty(value = "编码X坐标")
    private Float codeX;

    @ApiModelProperty(value = "编码Y坐标")
    private Float codeY;

    @ApiModelProperty(value = "是否有下一批次")
    private Boolean isHaveNextBatch;

    @ApiModelProperty(value = "标签类型(0:医疗PET U9(树脂)；1：不干胶 U9(树脂)；2：不干胶 R6p(树脂)；3：铜版纸 U9(蜡基))")
    private Integer labelType;

    @ApiModelProperty(value = "打印机总状态(1:开启；0：暂停)")
    private Integer printerStatus;

    @ApiModelProperty(value = "标签文字字号")
    private Float nameFontSize;

    @ApiModelProperty(value = "标签文字是否支持多行")
    private Boolean nameIsMultiLine;

    @ApiModelProperty(value = "标签支持多行最大长度")
    private Integer nameMaxLength;

    @ApiModelProperty(value = "条码横向缩放系数")
    private Integer codeScale;

    @ApiModelProperty(value = "RFID锁定密码")
    private String rfidLockPwd;

    @ApiModelProperty(value = "rfid列表")
    List<PosNeedPrintRfidModel> posPrintRfidModelList;

}
