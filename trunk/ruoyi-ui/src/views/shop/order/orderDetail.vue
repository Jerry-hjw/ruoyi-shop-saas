<template>
  <div class="detail-container" ref="printDom">
    <div v-show="false">
      <el-steps :active="formatStepStatus(order.status)" finish-status="success" align-center>
        <el-step title="提交订单" :description="formatTime(order.createTime)"></el-step>
        <el-step title="支付订单" :description="formatTime(order.paymentTime)"></el-step>
        <el-step title="平台发货" :description="formatTime(order.deliveryTime)"></el-step>
        <el-step title="确认收货" :description="formatTime(order.receiveTime)"></el-step>
        <el-step title="完成评价" :description="formatTime(order.commentTime)"></el-step>
      </el-steps>
    </div>
    <el-card shadow="never" style="margin-top: 15px">
      <div class="operate-container">
        <i class="el-icon-warning color-danger" style="margin-left: 20px"></i>
        <span class="color-danger">当前订单状态：{{order.status | formatStatus}}</span>
        <i class="el-icon-warning color-danger" style="margin-left: 20px"></i>
        <span class="color-danger">仓库类型：{{formatWarehouseType(order.warehouseType)}}</span>
<!--        <el-button-->
<!--          class="btn-add"-->
<!--          style="float: right"-->
<!--          @click="handlePreviewPdf()"-->
<!--          size="mini">-->
<!--          打印提货单-Pdf-->
<!--        </el-button>-->

                <div class="operate-button-container no-print">
                  <el-button size="mini" @click="handlePreviewPdf">打印销售单</el-button>
                </div>

        <div class="operate-button-container no-print" v-show="(order.payType === 3 || order.payType === 10) && order.status === 0">
          <el-button v-if="order.remittanceCertificate"
                     size="mini"
                     @click="handleUploadMaterial(order.id)"
                     v-hasPermi="['shop:order:uploadOrderFile']">上传到账凭证</el-button>
        </div>

<!--        <div class="operate-button-container no-print" v-show="order.payType === 8 && order.status === 0">-->
<!--          <el-button-->
<!--                     size="mini"-->
<!--                     @click="handleUploadMaterial(order.id)"-->
<!--                     v-hasPermi="['shop:order:uploadOrderFile']">上传到账凭证</el-button>-->
<!--        </div>-->

        <div class="operate-button-container" v-show="order.status===0">
          <!--          <el-button size="mini" @click="showUpdateReceiverDialog">修改收货人信息</el-button>-->
          <!--          <el-button size="mini">修改商品信息</el-button>-->
          <!--          <el-button size="mini" @click="showUpdateMoneyDialog">修改费用信息</el-button>-->
          <!--          <el-button size="mini" @click="showMessageDialog">发送站内信</el-button>-->
          <!--          <el-button size="mini" @click="showCloseOrderDialog">关闭订单</el-button>-->
          <!--          <el-button size="mini" @click="showMarkOrderDialog">备注订单</el-button>-->
        </div>

        <div class="operate-button-container" v-show="order.status===1">
          <!--          <el-button size="mini" @click="showUpdateReceiverDialog">修改收货人信息</el-button>-->
          <!--          <el-button size="mini" @click="showMessageDialog">发送站内信</el-button>-->
          <!--          <el-button size="mini">取消订单</el-button>-->
          <!--          <el-button size="mini" @click="showMarkOrderDialog">备注订单</el-button>-->
        </div>
        <div class="operate-button-container no-print" v-show="(order.status===2||order.status===3||order.status===5) && order.warehouseType!=2 && order.sourceType!=2">
          <el-button size="mini" @click="showLogisticsDialog">物流跟踪</el-button>
          <!--          <el-button size="mini" @click="showMessageDialog">发送站内信</el-button>-->
          <!--          <el-button size="mini" @click="showMarkOrderDialog">备注订单</el-button>-->
        </div>
        <div class="operate-button-container" v-show="order.status===4">
          <!--          <el-button size="mini" @click="handleDeleteOrder">删除订单</el-button>-->
          <!--          <el-button size="mini" @click="showMarkOrderDialog">备注订单</el-button>-->
        </div>
      </div>
      <div style="margin-top: 20px">
        <svg-icon icon-class="marker" style="color: #606266"></svg-icon>
        <span class="font-small">基本信息</span>
      </div>
      <div class="table-layout">
        <el-row>
          <el-col :span="4" class="table-cell-title">订单编号</el-col>
          <el-col :span="4" class="table-cell-title">具体仓库</el-col>
          <el-col :span="4" class="table-cell-title">用户账号</el-col>
          <el-col :span="5" class="table-cell-title">支付方式</el-col>
          <el-col :span="3" class="table-cell-title">订单来源</el-col>
          <el-col :span="4" class="table-cell-title">订单类型</el-col>
        </el-row>
        <el-row >
          <el-col :span="4" class="table-cell">{{order.orderSn}}</el-col>
          <el-col :span="4" class="table-cell">{{order.warehouseName}}</el-col>
          <el-col :span="4" class="table-cell" >
            <el-button type="text" style="color: #606266;" @click="toViewDetail(order.memberId)">{{order.memberUsername}}</el-button>
          </el-col>
          <el-col :span="5" class="table-cell">{{order.payType | formatPayType}}</el-col>
          <el-col :span="3" class="table-cell">{{order.sourceType | formatSourceType}}</el-col>
          <el-col :span="4" class="table-cell">{{order.orderType | formatOrderType}}</el-col>
        </el-row>
        <el-row>
          <!--          <el-col :span="4" class="table-cell-title">配送方式</el-col>-->
          <!--          <el-col :span="4" class="table-cell-title">物流单号</el-col>-->
          <!--          <el-col :span="4" class="table-cell-title">自动确认收货时间</el-col>-->
          <el-col :span="4" class="table-cell-title">获得积分</el-col>
          <!--          <el-col :span="4" class="table-cell-title">订单可得成长值</el-col>-->
          <el-col :span="4" class="table-cell-title">税费</el-col>
          <el-col :span="4" class="table-cell-title">分销商/加盟商</el-col>
          <el-col :span="5" class="table-cell-title">佣金</el-col>
          <el-col :span="3" class="table-cell-title">二级分销商</el-col>
          <el-col :span="4" class="table-cell-title">二级分销佣金</el-col>
        </el-row>
        <el-row>
          <!--          <el-col :span="4" class="table-cell">{{order.deliveryCompany | formatNull}}</el-col>-->
          <!--          <el-col :span="4" class="table-cell">{{order.deliverySn | formatNull}}</el-col>-->
          <!--          <el-col :span="4" class="table-cell">{{order.autoConfirmDay}}天</el-col>-->
          <el-col :span="4" class="table-cell">{{order.gainIntegration}}</el-col>
          <!--          <el-col :span="4" class="table-cell">{{order.growth}}</el-col>-->
          <el-col :span="4" class="table-cell">
            <el-popover
              placement="top-start"
              title="税费"
              width="200"
              trigger="hover"
              :content="String(order.tax)">
              <span slot="reference">{{order.tax | formatLongText}}</span>
            </el-popover>
          </el-col>
          <el-col :span="4" class="table-cell">{{ order.distributorName | formatNull}}</el-col>
          <el-col :span="5" class="table-cell">
            <span v-if="isSensitiveInformation==1">
              {{ checkDistributorProfit(order.distributorProfit,order.distributorName) | formatNull }}
            </span>
            <span v-else></span>
            </el-col>
          <el-col :span="3" class="table-cell">{{ order.secDistributorName | formatNull }}</el-col>
          <el-col :span="4" class="table-cell">
            <span v-if="isSensitiveInformation==1">
               {{ checkDistributorProfit(order.secondDistributorProfit,order.secDistributorName) | formatNull }}
            </span>
            <span v-else></span>
           </el-col>
        </el-row>
        <el-row>
          <el-col :span="4" class="table-cell-title over">订单备注</el-col>
          <el-col :span="4" class="table-cell-title over">销售点</el-col>
          <el-col :span="4" class="table-cell-title over" v-if="order.promoterName">销售员</el-col>
        </el-row>
        <el-row>
          <el-col :span="4" class="table-cell">
            <el-popover
              placement="top-start"
              title="订单备注"
              width="200"
              trigger="hover"
              :content="order.note"
            >
              <span slot="reference">{{ order.note | formatLongText }}</span>
            </el-popover>
          </el-col>
          <el-col :span="4" class="table-cell">
            <el-popover
              placement="top-start"
              title="销售点"
              width="200"
              trigger="hover"
              :content="order.note"
            >
              <span slot="reference">{{ order.salesPointName | formatLongText }}</span>
            </el-popover>
          </el-col>
          <el-col :span="4" class="table-cell" v-if="order.promoterName">
            <el-popover
              placement="top-start"
              title="销售员"
              width="200"
              trigger="hover"
              content="销售员"
            >
              <span slot="reference">{{ order.promoterName  }}</span>
            </el-popover>
          </el-col>
        </el-row>
      </div>

      <!-- 提货信息 -->
      <div v-if="order.warehouseType === 2">
        <div v-if="order.takeDeliveryRecordList && order.takeDeliveryRecordList.length > 0">
          <div style="margin-top: 20px">
            <svg-icon icon-class="marker" style="color: #606266"></svg-icon>
            <span class="font-small">提货信息</span>
          </div>
          <div class="table-layout">
            <el-row>
              <el-col class="table-cell-title span-width">提货单编号</el-col>
              <el-col class="table-cell-title span-width">提货码</el-col>
              <el-col class="table-cell-title span-width">申请提货时间</el-col>
              <el-col class="table-cell-title span-width">提货状态</el-col>
              <el-col class="table-cell-title span-width">提货地区</el-col>
              <el-col class="table-cell-title span-width">提货门店</el-col>
              <el-col class="table-cell-title span-width">操作</el-col>
            </el-row>
            <el-row v-for="o of order.takeDeliveryRecordList">
              <el-col class="table-cell span-width">{{o.id}}</el-col>
              <el-col class="table-cell span-width">
                <el-popover
                  placement="top-start"
                  title="提货单编号"
                  width="200"
                  trigger="hover"
                  :content="o.pickUpSn">
                  <span slot="reference">{{o.pickUpSn | formatLongText}}</span>
                </el-popover>
              </el-col>
              <el-col class="table-cell span-width">{{o.createTime}}</el-col>
              <el-col class="table-cell span-width">{{o.status | takeDeliveryStatusFormat}}</el-col>
              <el-col class="table-cell span-width">{{order.takeArea}}</el-col>
              <el-col class="table-cell span-width">{{o.pickUpPoint}}</el-col>
              <el-col class="table-cell span-width">
                <el-button type="plain" @click="toTakeDetail(o.id)">查看详情</el-button>
              </el-col>
            </el-row>
          </div>
        </div>
      </div>
      <div v-else>
        <!-- 发货信息 -->
        <div v-if="order.deliveryList && order.deliveryList.length > 0">
          <div style="margin-top: 20px">
            <svg-icon icon-class="marker" style="color: #606266"></svg-icon>
            <span class="font-small">发货信息</span>
          </div>
          <div class="table-layout">
            <el-row>
              <el-col :span="6" class="table-cell-title">快递公司</el-col>
              <el-col :span="6" class="table-cell-title">快递单号</el-col>
              <el-col :span="6" class="table-cell-title">发货单状态</el-col>
              <el-col :span="6" class="table-cell-title">发货单创建时间</el-col>
            </el-row>
            <el-row v-for="o of order.deliveryList">
              <el-col :span="6" class="table-cell">{{o.deliveryCompany | formatNull}}</el-col>
              <el-col :span="6" class="table-cell">{{o.deliverySerialNumber | formatNull}}</el-col>
              <el-col :span="6" class="table-cell">{{o.deliveryStatus | deliveryStatusFormat}}</el-col>
              <el-col :span="6" class="table-cell">{{o.createTime}}</el-col>
            </el-row>
          </div>
        </div>
        <!-- 收货人信息 -->
        <div style="margin-top: 20px" v-if="order.sourceType!=2">
          <svg-icon icon-class="marker" style="color: #606266"></svg-icon>
          <span class="font-small">收货人信息</span>
        </div>
        <div class="table-layout" v-if="order.sourceType!=2">
          <el-row>
            <el-col :span="6" class="table-cell-title">收货人</el-col>
            <el-col :span="6" class="table-cell-title">手机号码</el-col>
            <el-col :span="6" class="table-cell-title">邮政编码</el-col>
            <el-col :span="6" class="table-cell-title">收货地址</el-col>
          </el-row>
          <el-row>
            <el-col :span="6" class="product-messgae-table-cell">{{order.receiverName | formatNull}}</el-col>
            <el-col :span="6" class="product-messgae-table-cell">{{order.receiverPhone | formatNull}}</el-col>
            <el-col :span="6" class="product-messgae-table-cell">{{order.receiverPostCode | formatNull}}</el-col>
            <el-col :span="6" class="product-address-table-cell">
              <el-popover
                placement="top-start"
                title="收货地址"
                width="200"
                trigger="hover"
                :content="address">
                <span slot="reference">{{ address | formatAddressText }}</span>
              </el-popover>
            </el-col>
          </el-row>
        </div>
      </div>

      <!-- 支付信息 -->
      <div v-if="order.status !== 0 || (order.payType === 3 || order.payType === 10) || order.outOrderId !== null">
        <div style="margin-top: 20px">
          <svg-icon icon-class="marker" style="color: #606266"></svg-icon>
          <span class="font-small">支付信息</span>
        </div>
        <div class="table-layout">
          <template v-if="order.payType === 3">
            <el-row>
              <el-col :span="8" class="table-cell-title">支付时间</el-col>
              <el-col :span="8" class="table-cell-title">支付渠道</el-col>
<!--              <el-col :span="6" class="table-cell-title">汇款单号</el-col>-->
              <el-col :span="8" class="table-cell-title">汇款人姓名</el-col>
            </el-row>
            <el-row>
              <el-col :span="8" class="table-cell">{{order.paymentTime | formatNull}}</el-col>
              <el-col :span="8" class="table-cell">{{order.payType | formatPayType}}</el-col>
<!--              <el-col :span="6" class="table-cell">{{order.remittanceOrderNo | formatNull}}</el-col>-->
              <el-col :span="8" class="table-cell">{{order.remittanceBankAccount | formatNull}}</el-col>
            </el-row>
            <el-row>
<!--              <el-col :span="6" class="table-cell-title">汇款金额</el-col>-->

              <template v-if="order.remittanceBankAccount">
                <el-col :span="12" class="table-cell-title">实际到账金额</el-col>
                <el-col :span="12" class="table-cell-title" v-if="isSensitiveInformation==1" >收款凭证</el-col>
              </template>
            </el-row>

            <el-row>
<!--              <el-col :span="6" class="table-cell-new">-->
<!--                <span class="color-danger"> {{getCurrency()}} {{order.remittanceAmount | formatNull}}</span>-->
<!--              </el-col>-->

              <template v-if="order.remittanceBankAccount">
                <el-col :span="12" class="table-cell-new">
                  <span class="color-danger"> {{getCurrency()}} {{ order.actualReceivedAmount | formatNull}}</span>
                </el-col>
                <el-col :span="12" class="table-cell-new" v-if="isSensitiveInformation==1" >
               <span class="color-danger">
                  <el-image
                    style="height: 100px;"
                    :src="getFilePath(order.receiptVoucher, true)"
                    :preview-src-list="getFilePath(order.receiptVoucher, false)">
                    <div slot="error" class="image-slot">
                      <img :src="defaultImageUrl" style="height: 100px; width: 150px" alt="">
                    </div>
                 </el-image>
                </span>
                </el-col>
              </template>
            </el-row>
            <el-row v-if="isSensitiveInformation==1">
              <el-col :span="24" class="table-cell-title">汇款凭证</el-col>
            </el-row>
            <el-row v-if="isSensitiveInformation==1" class="table-cell-new2-container">
              <el-col :span="24" class="table-cell-new table-cell-new2">
               <span class="color-danger">
                 <template v-for="(item,index) in order.remittanceCertificateArray">
                   <el-image
                   :key="index"
                    style="width: 150px;height: 100px; margin-right: 10px"
                    :src="item"
                    :preview-src-list="order.remittanceCertificateArray">
                    <div slot="error" class="image-slot asdasdadadasd">
                      <img :src="defaultImageUrl" style="height: 100px; width: 150px" alt="">
                    </div>
                 </el-image>
                 </template>
                </span>
              </el-col>
            </el-row>
          </template>
          <template v-else-if="order.payType === 8">
            <el-row>
              <el-col style="width: 16.66%;" :span="4" class="table-cell-title">支付时间</el-col>
              <el-col style="width: 16.66%;" :span="4" class="table-cell-title">支付渠道</el-col>
              <el-col style="width: 16.66%;" :span="4" class="table-cell-title">应付金额</el-col>

              <el-col style="width: 16.66%;" :span="4" class="table-cell-title" v-if="getCurrency().trim() == 'CNY'">到账金额{{getCurrency()}}</el-col>
              <el-col style="width: 16.66%;" :span="4" class="table-cell-title" v-else="getCurrency().trim() == 'HKD'">到账金额MOP</el-col>

              <el-col style="width: 16.66%;" :span="4" class="table-cell-title" v-if="getCurrency().trim() != 'CNY'">到账金额{{getCurrency()}}</el-col>
                       <el-col style="width: 16.66%;" :span="4" class="table-cell-title" v-if=" isSensitiveInformation==1">收款凭证</el-col>
            </el-row>
            <el-row>
              <el-col style="width: 16.66%;" :span="4" class="table-cell-new">{{order.paymentTime | formatNull}}</el-col>
              <el-col style="width: 16.66%;" :span="4" class="table-cell-new">{{order.payType | formatPayType}}</el-col>
              <el-col style="width: 16.66%;" :span="4" class="table-cell-new">
                <span class="color-danger"> {{getCurrency()}} {{ order.payAmount | formatNull}}</span>
              </el-col>

              <el-col style="width: 16.66%;" :span="4" class="table-cell-new">
                <span class="color-danger"  v-if="getCurrency().trim() == 'CNY'"> {{getCurrency()}} {{ formatPriceMopPrice(order.payAmount,order.mopPrice) | formatNull}}</span>
                <span class="color-danger"  v-else="getCurrency().trim() != 'CNY'"> MOP {{ order.mopPrice | formatNull}}</span>

              </el-col>
              <el-col style="width: 16.66%;" :span="4" class="table-cell-new" v-if="getCurrency().trim() != 'CNY'">
                <span class="color-danger"> {{getCurrency()}} {{ order.hkdPrice | formatNull}}</span>
              </el-col>
              <el-col style="width: 16.66%;" :span="4" class="table-cell-new" v-if=" isSensitiveInformation==1" >
               <span class="color-danger"  v-if="order.sourceType == 2">
                  <el-image
                    style="height: 100px;"
                    :src="getFilePath(order.receiptPic, true)"
                    :preview-src-list="getFilePath(order.receiptPic, false)">
                    <div slot="error" class="image-slot">
                      <img :src="defaultImageUrl" style="height: 100px; width: 150px" alt="">
                    </div>
                 </el-image>
                </span>
                <span class="color-danger"  v-else>
                  <el-image
                    style="height: 100px;"
                    :src="getFilePath(order.receiptVoucher, true)"
                    :preview-src-list="getFilePath(order.receiptVoucher, false)">
                    <div slot="error" class="image-slot">
                      <img :src="defaultImageUrl" style="height: 100px; width: 150px" alt="">
                    </div>
                 </el-image>
                </span>
              </el-col>
            </el-row>
          </template>
          <template v-else-if="order.payType === 10">
            <el-row>
              <el-col style="width: 16.66%;" :span="4" class="table-cell-title">支付时间</el-col>
              <el-col style="width: 16.66%;" :span="4" class="table-cell-title">支付渠道</el-col>
              <el-col style="width: 16.66%;" :span="4" class="table-cell-title">应付金额</el-col>

              <el-col style="width: 16.66%;" :span="4" class="table-cell-title" v-if="getCurrency().trim() == 'CNY'">到账金额{{getCurrency()}}</el-col>
              <el-col style="width: 16.66%;" :span="4" class="table-cell-title" v-else="getCurrency().trim() == 'HKD'">到账金额MOP</el-col>

              <el-col style="width: 16.66%;" :span="4" class="table-cell-title" v-if="getCurrency().trim() != 'CNY'">到账金额{{getCurrency()}}</el-col>
              <el-col style="width: 16.66%;" :span="4" class="table-cell-title" v-if="isSensitiveInformation==1" >收款凭证</el-col>
            </el-row>
            <el-row>
              <el-col style="width: 16.66%;" :span="4" class="table-cell-new">{{order.paymentTime | formatNull}}</el-col>
              <el-col style="width: 16.66%;" :span="4" class="table-cell-new">{{order.payType | formatPayType}}</el-col>
              <el-col style="width: 16.66%;" :span="4" class="table-cell-new">
                <span class="color-danger" v-if="order.sourceType == 2"> {{getCurrency()}} {{ order.payAmount | formatNull}}</span>
                <span class="color-danger" v-else> {{getCurrency()}} {{ order.actualReceivedAmount | formatNull}}</span>
              </el-col>

              <el-col style="width: 16.66%;" :span="4" class="table-cell-new" >
                <span class="color-danger"  v-if="getCurrency().trim() == 'CNY'"> {{getCurrency()}} {{ formatPriceMopPrice(order.payAmount,order.mopPrice) | formatNull}}</span>
                <span class="color-danger"  v-else="getCurrency().trim() != 'CNY'"> MOP {{ order.mopPrice | formatNull}}</span>
              </el-col>
              <el-col style="width: 16.66%;" :span="4" class="table-cell-new" v-if="getCurrency().trim() != 'CNY'">
                <span class="color-danger"> {{getCurrency()}} {{ order.hkdPrice | formatNull}}</span>
              </el-col>
              <el-col style="width: 16.66%;" :span="4" class="table-cell-new" v-if=" isSensitiveInformation==1">
               <span class="color-danger"  v-if="order.sourceType == 2">
                  <el-image
                 style="height: 100px;"
                 :src="getFilePath(order.receiptPic, true)"
                 :preview-src-list="getFilePath(order.receiptPic, false)">
                    <div slot="error" class="image-slot">
                      <img :src="defaultImageUrl" style="height: 100px; width: 150px" alt="">
                    </div>
                 </el-image>
                </span>
                <span class="color-danger"  v-else>
                  <el-image
                    style="height: 100px;"
                    :src="getFilePath(order.receiptVoucher, true)"
                    :preview-src-list="getFilePath(order.receiptVoucher, false)">
                    <div slot="error" class="image-slot">
                      <img :src="defaultImageUrl" style="height: 100px; width: 150px" alt="">
                    </div>
                 </el-image>
                </span>
              </el-col>
            </el-row>
            <el-row>
              <el-col :span="24" class="table-cell-title"  v-if=" isSensitiveInformation==1">支票凭证</el-col>
            </el-row>
            <el-row class="table-cell-new2-container" v-if="isSensitiveInformation==1" >
              <el-col :span="24" class="table-cell-new table-cell-new2">
               <span class="color-danger">
                  <template v-for="(item,index) in order.remittanceCertificateArray">
                      <el-image
                        :key="index"
                        style="width: 150px;height: 100px; margin-right: 10px"
                        :src="item"
                        :preview-src-list="order.remittanceCertificateArray">
                        <div slot="error" class="image-slot">
                          <img :src="defaultImageUrl" style="height: 100px; width: 150px" alt="">
                    </div>
                      </el-image>
                  </template>
                </span>
              </el-col>
            </el-row>
          </template>
          <template v-else>
            <el-row>
              <el-col :span="6" class="table-cell-title">支付时间</el-col>
              <el-col :span="6" class="table-cell-title">支付渠道</el-col>
              <el-col :span="6" class="table-cell-title">渠道账单号</el-col>
              <el-col :span="6" class="table-cell-title">渠道出单号</el-col>
            </el-row>
            <el-row>
              <el-col :span="6" class="table-cell-new">{{order.paymentTime | formatNull}}</el-col>
              <el-col :span="6" class="table-cell-new">{{order.payType | formatPayType}}</el-col>
              <el-col :span="6" class="table-cell-new">
                <el-popover
                  placement="top-start"
                  title="渠道子订单号"
                  width="200"
                  trigger="hover"
                  :content="order.channelOrderNo">
                  <span slot="reference">{{order.channelOrderNo | formatLongText}}</span>
                </el-popover>
              </el-col>
              <el-col :span="6" class="table-cell-new">
                <el-popover
                  placement="top-start"
                  title="渠道子订单号"
                  width="200"
                  trigger="hover"
                  :content="order.outOrderId">
                  <span slot="reference">{{order.outOrderId | formatLongText}}</span>
                </el-popover>
              </el-col>
            </el-row>
            <template>
              <el-row>
                <el-col :span="6" class="table-cell-title">渠道订单号</el-col>
                <el-col :span="6" class="table-cell-title">渠道子订单号</el-col>
                <!--el-col :span="6" class="table-cell-title">渠道报关单号</el-col -->
                <el-col :span="6" class="table-cell-title" v-if="order.sourceType == 2 && order.payType != 8 && order.payType != 18">线下销售凭证</el-col>
                <el-col :span="6" class="table-cell-title" v-if="order.receiptVoucher != null">收款凭证</el-col>
              </el-row>
              <el-row>
                <el-col :span="6" class="table-cell-new">{{order.merReferenceId | formatNull}}</el-col>
                <el-col :span="6" class="table-cell-new">{{order.subOrderId | formatNull}}</el-col>
                <!--el-col :span="6" class="table-cell">{{order.applyToCustomsId | formatNull}}</el-col -->
                <el-col :span="6" class="table-cell-new" v-if="order.sourceType == 2 && order.payType != 8 && order.payType != 18">
               <span class="color-danger">
                  <el-image
                    style="height: 100px;"
                    :src="getFilePath(order.receiptPic, true)"
                    :preview-src-list="getFilePath(order.receiptPic, false)">
                    <div slot="error" class="image-slot">
                      <img :src="defaultImageUrl" style="height: 100px; width: 150px" alt="">
                    </div>
                 </el-image>
                </span>
                </el-col>
                <el-col :span="6" class="table-cell-new" v-if="order.receiptVoucher != null">
               <span class="color-danger">
                  <el-image
                    style="height: 100px;"
                    :src="getFilePath(order.receiptVoucher, true)"
                    :preview-src-list="getFilePath(order.receiptVoucher, false)">
                    <div slot="error" class="image-slot">
                      <img :src="defaultImageUrl" style="height: 100px; width: 150px" alt="">
                    </div>
                 </el-image>
                </span>
                </el-col>
              </el-row>
            </template>
          </template>
        </div>
      </div>

       <!-- 支付报关信息 -->
      <div v-if="order.warehouseType == 0">
        <div style="margin-top: 20px">
          <svg-icon icon-class="marker" style="color: #606266"></svg-icon>
          <span class="font-small">支付报关信息 </span>
        </div>
        <div class="table-layout">
           <template>
              <el-row  >
                <el-col :span="6" class="table-cell-title">渠道报关单号</el-col>
                <el-col :span="6" class="table-cell-title">支付报关状态</el-col>
                <el-col :span="6" class="table-cell-title">推送仓库状态</el-col>
                <el-col :span="6" class="table-cell-title">推送仓库订单号</el-col>
              </el-row>
              <el-row >
                <el-col :span="6" class="table-cell">{{order.applyToCustomsId | formatNull}}</el-col>
                <el-col :span="6" class="table-cell">{{formatApplyToCustomesState(order.applyToCustomsState)}}</el-col>
                <el-col :span="6" class="table-cell" >{{order.isPushWarehouse ==1 ? "已推送" : "未推送"}}</el-col>
                <el-col :span="6" class="table-cell" >{{order.isPushWarehouse ==1 ? order.subOrderId : ""}}</el-col>
              </el-row>
            </template>
        </div>
      </div>


      <!-- 仓库与海关接口信息 -->
      <div v-if="order.warehouseType == 0">
        <div style="margin-top: 20px">
          <svg-icon icon-class="marker" style="color: #606266"></svg-icon>
          <span class="font-small">海关接口信息</span>
        </div>
        <div class="table-layout">
          <el-table ref="realTimeDataLog" :data="order.realTimeDateLogList"  style="width: 100%;height:100%;margin-top: 0px" border>
            <el-table-column label="海关查询Session ID"  align="center" prop="sessionId"> </el-table-column>
            <el-table-column label="海关查询订单编号"  align="center" prop="orderNo"></el-table-column>
            <el-table-column label="海关查询时间" align="center" prop="createTime" >
              <template slot-scope="scope">
                <span>{{ formatTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
              </template>
            </el-table-column>
            <el-table-column label="发送数据到海关时间" align="center" prop="updateTime" >
              <template slot-scope="scope">
                <span>{{ formatTime(scope.row.updateTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
              </template>
            </el-table-column>
             <el-table-column label="备注" align="center" prop="remark" ></el-table-column>
          </el-table>
        </div>
      </div>

      <!-- 商品信息 -->
      <div style="margin-top: 20px">
        <svg-icon icon-class="marker" style="color: #606266"></svg-icon>
        <span class="font-small">商品信息</span>
      </div>
      <el-table
        ref="orderItemTable"
        :data="order.orderItemList"
        style="width: 100%;margin-top: 20px" border>
        <el-table-column label="商品图片" width="120" align="center">
          <template slot-scope="scope">
            <el-image :src="getFilePath(scope.row.productPic,true)" style="height: 80px">
              <div slot="error" class="image-slot">
                <img style="height: 80px" :src="defaultImageUrl">
              </div>
            </el-image>
          </template>
        </el-table-column>
        <el-table-column label="商品名称" align="center">
          <template slot-scope="scope">
            <p>{{scope.row.productName}}</p>
            <p>品牌：{{scope.row.productBrand}}</p>
          </template>
        </el-table-column>
        <el-table-column label="价格/货号" width="120" align="center">
          <template slot-scope="scope">
            <p>价格：{{getCurrency()}} {{scope.row.productPrice}}</p>
            <p>货号：{{scope.row.productSn}}</p>
          </template>
        </el-table-column>
        <el-table-column label="单位成本" width="120" align="center">
          <template slot-scope="scope">
            <span v-if="isSensitiveInformation==1">
              {{scope.row.unitCost ? getCurrency() + ' ' + scope.row.unitCost : ''}}
            </span>
            <span v-else></span>
            </template>
        </el-table-column>
        <el-table-column label="规格" width="120" align="center">
          <template slot-scope="scope">
            {{scope.row.productAttr | formatProductAttr}}
          </template>
        </el-table-column>
        <el-table-column label="数量" width="120" align="center">
          <template slot-scope="scope">
            {{scope.row.productQuantity}}
          </template>
        </el-table-column>
        <el-table-column label="单品佣金(一级)" width="120" align="center">
          <template  slot-scope="scope">
             <span v-if="isSensitiveInformation==1">
               {{scope.row.distributorProfit}}
            </span>
            <span v-else></span>
          </template>
        </el-table-column>
        <el-table-column label="小计" width="120" align="center">
          <template slot-scope="scope">
            {{getCurrency()}} {{scope.row.productPrice*scope.row.productQuantity}}
          </template>
        </el-table-column>
      </el-table>
      <div style="float: right;margin: 20px">
        合计：<span class="color-danger">{{getCurrency()}} {{order.totalAmount}}</span>
      </div>

      <!-- 费用信息 -->
      <div style="margin-top: 60px">
        <svg-icon icon-class="marker" style="color: #606266"></svg-icon>
        <span class="font-small">费用信息</span>
      </div>
      <div class="table-layout">
        <el-row>
          <el-col :span="4" class="table-cell-title">商品合计</el-col>
          <el-col :span="4" class="table-cell-title">运费</el-col>
          <el-col :span="4" class="table-cell-title">税费</el-col>
          <el-col :span="4" class="table-cell-title">金额优惠券</el-col>
          <el-col :span="4" class="table-cell-title">运费优惠券</el-col>
          <el-col :span="4" class="table-cell-title">积分抵扣</el-col>
        </el-row>
        <el-row>
          <el-col :span="4" class="table-cell">{{getCurrency()}} {{order.totalAmount}}</el-col>
          <el-col :span="4" class="table-cell">{{getCurrency()}} {{order.freightAmount}}</el-col>
          <el-col :span="4" class="table-cell">{{getCurrency()}} {{order.tax}}</el-col>
          <el-col :span="4" class="table-cell">-{{getCurrency()}} {{order.couponAmount}}</el-col>
          <el-col :span="4" class="table-cell">-{{getCurrency()}} {{order.shippingCouponAmount}}</el-col>
          <el-col :span="4" class="table-cell">-{{getCurrency()}} {{order.integrationAmount}}</el-col>
        </el-row>
        <el-row>
          <el-col :span="4" class="table-cell-title">会员等级折扣金额</el-col>
          <el-col :span="4" class="table-cell-title">订单总金额</el-col>
          <el-col :span="4" class="table-cell-title">手续费</el-col>
          <el-col :span="4" class="table-cell-title">应付款金额</el-col>
        </el-row>
        <el-row>
          <el-col :span="4" class="table-cell">-{{getCurrency()}} {{order.memberDiscountAmount}}</el-col>
          <el-col :span="4" class="table-cell">
            <span class="color-danger">{{getCurrency()}} {{ order.totalAmount + order.freightAmount + order.tax}}</span>
          </el-col>
          <el-col :span="4" class="table-cell">
            <span class="color-danger">{{getCurrency()}} {{order.chargeAmount}}</span>
          </el-col>
          <el-col :span="4" class="table-cell">
            <span class="color-danger">{{getCurrency()}} {{order.payAmount}}</span>
          </el-col>
        </el-row>
      </div>

      <!-- 退款信息 -->
      <div v-if="order.orderReturnApplyList && order.orderReturnApplyList.length > 0">
        <div style="margin-top: 60px">
          <svg-icon icon-class="marker" style="color: #606266"></svg-icon>
          <span class="font-small">退款信息</span>
        </div>
        <div class="table-layout">
          <el-row>
            <el-col :span="4" class="table-cell-title">退款单号</el-col>
            <el-col :span="4" class="table-cell-title">申请退款时间</el-col>
            <el-col :span="4" class="table-cell-title">退款金额</el-col>
            <el-col :span="4" class="table-cell-title">退款状态</el-col>
            <el-col :span="4" class="table-cell-title">处理时间</el-col>
            <el-col :span="4" class="table-cell-title">操作</el-col>
          </el-row>
          <el-row v-for="o of order.orderReturnApplyList">
            <el-col :span="4" class="table-cell">{{ o.id }}</el-col>
            <el-col :span="4" class="table-cell">{{ o.createTime }}</el-col>
            <el-col :span="4" class="table-cell">{{getCurrency()}} {{ o.returnAmount }}</el-col>
            <el-col :span="4" class="table-cell">{{ o.status | refundStatusFormat }}</el-col>
            <el-col :span="4" class="table-cell">{{ o.handleTime }}</el-col>
            <el-col :span="4" class="table-cell">
              <el-button type="plain" @click="toReturnApplyDetail(o.id)">查看详情</el-button>
            </el-col>
          </el-row>
        </div>
      </div>

      <!-- 实际到账金额、收款凭证 -->
      <!-- 支付方式为3银行汇款 且 订单状态为 1代发货 或 2已发货 或 3已完成 或 4已关闭 才显示  -->
      <!--        <div v-if="order.payType === 3 && (order.status === 1 || order.status === 2 || order.status === 3 || order.status === 4)">-->
      <!--          <div style="margin-top: 60px">-->
      <!--            <svg-icon icon-class="marker" style="color: #606266"></svg-icon>-->
      <!--            <span class="font-small">银行费用信息</span>-->
      <!--          </div>-->
      <!--          <div class="table-layout-new">-->
      <!--            <el-row>-->
      <!--              <el-col :span="6" class="table-cell-title">实际到账金额</el-col>-->
      <!--              <el-col :span="6" class="table-cell-title">收款凭证</el-col>-->
      <!--            </el-row>-->
      <!--            <el-row>-->
      <!--              <el-col :span="6" class="table-cell-new">-->
      <!--                <span class="color-danger"> {{getCurrency()}}{{ order.actualReceivedAmount }}</span>-->
      <!--              </el-col>-->
      <!--              <el-col :span="6" class="table-cell-new">-->
      <!--              <span class="color-danger">-->
      <!--                <el-image-->
      <!--                  style="height: 100px; width: 150px"-->
      <!--                  :src="getFilePath(order.receiptVoucher, true)"-->
      <!--                  :preview-src-list="getFilePath(order.receiptVoucher, false)"/>-->
      <!--              </span>-->
      <!--              </el-col>-->
      <!--            </el-row>-->
      <!--          </div>-->
      <!--        </div>-->


      <!-- 操作信息 -->
      <!--      <div style="margin-top: 50px">-->
      <!--        <svg-icon icon-class="marker" style="color: #606266"></svg-icon>-->
      <!--        <span class="font-small">操作信息</span>-->
      <!--      </div>-->
      <!--      <el-table style="margin-top: 20px;width: 100%"-->
      <!--                ref="orderHistoryTable"-->
      <!--                :data="order.historyList" border>-->
      <!--        <el-table-column label="操作者" width="120" align="center">-->
      <!--          <template slot-scope="scope">-->
      <!--            {{scope.row.operateMan}}-->
      <!--          </template>-->
      <!--        </el-table-column>-->
      <!--        <el-table-column label="操作时间" width="160" align="center">-->
      <!--          <template slot-scope="scope">-->
      <!--            {{formatTime(scope.row.createTime)}}-->
      <!--          </template>-->
      <!--        </el-table-column>-->
      <!--        <el-table-column label="订单状态" width="120" align="center">-->
      <!--          <template slot-scope="scope">-->
      <!--            {{scope.row.orderStatus | formatStatus}}-->
      <!--          </template>-->
      <!--        </el-table-column>-->
      <!--        <el-table-column label="付款状态" width="120" align="center">-->
      <!--          <template slot-scope="scope">-->
      <!--            {{scope.row.orderStatus | formatPayStatus}}-->
      <!--          </template>-->
      <!--        </el-table-column>-->
      <!--        <el-table-column label="发货状态" width="120" align="center">-->
      <!--          <template slot-scope="scope">-->
      <!--            {{scope.row.orderStatus | formatDeliverStatus}}-->
      <!--          </template>-->
      <!--        </el-table-column>-->
      <!--        <el-table-column label="备注" align="center">-->
      <!--          <template slot-scope="scope">-->
      <!--            {{scope.row.note}}-->
      <!--          </template>-->
      <!--        </el-table-column>-->
      <!--      </el-table>-->
    </el-card>

    <!-- dialog -->
    <el-dialog title="修改收货人信息"
               :visible.sync="receiverDialogVisible"
               width="40%">
      <el-form :model="receiverInfo"
               ref="receiverInfoForm"
               label-width="150px">
        <el-form-item label="收货人姓名：">
          <el-input v-model="receiverInfo.receiverName" style="width: 200px"></el-input>
        </el-form-item>
        <el-form-item label="手机号码：">
          <el-input v-model="receiverInfo.receiverPhone" style="width: 200px">
          </el-input>
        </el-form-item>
        <el-form-item label="邮政编码：">
          <el-input v-model="receiverInfo.receiverPostCode" style="width: 200px">
          </el-input>
        </el-form-item>
        <el-form-item label="所在区域：">
          <v-distpicker :province="receiverInfo.receiverProvince"
                        :city="receiverInfo.receiverCity"
                        :area="receiverInfo.receiverRegion"
                        @selected="onSelectRegion"></v-distpicker>
        </el-form-item>
        <el-form-item label="详细地址：">
          <el-input v-model="receiverInfo.receiverDetailAddress" type="textarea" rows="3">
          </el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
      <el-button @click="receiverDialogVisible = false">取 消</el-button>
      <el-button type="primary" @click="handleUpdateReceiverInfo">确 定</el-button>
      </span>
    </el-dialog>
    <el-dialog title="修改费用信息"
               :visible.sync="moneyDialogVisible"
               width="40%">
      <div class="table-layout">
        <el-row>
          <el-col :span="6" class="table-cell-title">商品合计</el-col>
          <el-col :span="6" class="table-cell-title">运费</el-col>
          <el-col :span="6" class="table-cell-title">优惠券</el-col>
          <el-col :span="6" class="table-cell-title">积分抵扣</el-col>
        </el-row>
        <el-row>
          <el-col :span="6" class="table-cell">{{getCurrency()}} {{order.totalAmount}}</el-col>
          <el-col :span="6" class="table-cell">
            <el-input v-model.number="moneyInfo.freightAmount" size="mini">
              <template slot="prepend">{{getCurrency()}}</template>
            </el-input>
          </el-col>
          <el-col :span="6" class="table-cell">-{{getCurrency()}} {{order.couponAmount}}</el-col>
          <el-col :span="6" class="table-cell">-{{getCurrency()}} {{order.integrationAmount}}</el-col>
        </el-row>
        <el-row>
          <el-col :span="6" class="table-cell-title">活动优惠</el-col>
          <el-col :span="6" class="table-cell-title">折扣金额</el-col>
          <el-col :span="6" class="table-cell-title">订单总金额</el-col>
          <el-col :span="6" class="table-cell-title">应付款金额</el-col>
        </el-row>
        <el-row>
          <el-col :span="6" class="table-cell">-{{getCurrency()}} {{order.promotionAmount}}</el-col>
          <el-col :span="6" class="table-cell">
            <el-input v-model.number="moneyInfo.discountAmount" size="mini">
              <template slot="prepend">-{{getCurrency()}}</template>
            </el-input>
          </el-col>
          <el-col :span="6" class="table-cell">
            <span class="color-danger">{{getCurrency()}} {{order.totalAmount+moneyInfo.freightAmount}}</span>
          </el-col>
          <el-col :span="6" class="table-cell">
            <span class="color-danger">{{getCurrency()}} {{order.payAmount+moneyInfo.freightAmount-moneyInfo.discountAmount}}</span>
          </el-col>
        </el-row>
      </div>
      <span slot="footer" class="dialog-footer">
      <el-button @click="moneyDialogVisible = false">取 消</el-button>
      <el-button type="primary" @click="handleUpdateMoneyInfo">确 定</el-button>
      </span>
    </el-dialog>
    <el-dialog title="发送站内信"
               :visible.sync="messageDialogVisible"
               width="40%">
      <el-form :model="message"
               ref="receiverInfoForm"
               label-width="150px">
        <el-form-item label="标题：">
          <el-input v-model="message.title" style="width: 200px"></el-input>
        </el-form-item>
        <el-form-item label="内容：">
          <el-input v-model="message.content" type="textarea" rows="3">
          </el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="messageDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSendMessage">确 定</el-button>
      </span>
    </el-dialog>
    <el-dialog title="关闭订单"
               :visible.sync="closeDialogVisible"
               width="40%">
      <el-form :model="closeInfo"
               label-width="150px">
        <el-form-item label="操作备注：">
          <el-input v-model="closeInfo.note" type="textarea" rows="3">
          </el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="closeDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleCloseOrder">确 定</el-button>
      </span>
    </el-dialog>
    <el-dialog title="备注订单"
               :visible.sync="markOrderDialogVisible"
               width="40%">
      <el-form :model="markInfo"
               label-width="150px">
        <el-form-item label="操作备注：">
          <el-input v-model="markInfo.note" type="textarea" rows="3">
          </el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="markOrderDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleMarkOrder">确 定</el-button>
      </span>
    </el-dialog>
    <logistics-dialog v-model="logisticsDialogVisible" :current-order="order" :logistics-tracking-list="logisticsTrackingList"></logistics-dialog>

    <!-- 上传到账凭证 dialog -->
    <el-dialog title="上传到账凭证" :visible.sync="uploadMaterialDialog.dialogVisible" width="600px" append-to-body>
      <el-form ref="uploadMaterialDialogForm" :model="uploadMaterialDialog.form" :rules="uploadMaterialDialog.rules"
               label-width="auto">
        <el-row>
          <el-card class="filter-container" style="border: none" shadow="never">
              <el-form-item label="实际到账金额" prop="actualReceivedAmount">
                <el-input v-model="uploadMaterialDialog.form.actualReceivedAmount" placeholder="请输入实际到账金额"/>
              </el-form-item>
              <el-form-item label="收款凭证" prop="receiptVoucher">
                <el-upload action="#"
                           :show-file-list="false"
                           :before-upload="beforeUpload"
                           :http-request="requestUpload">
                  <img v-if="uploadMaterialDialog.pictureImg" :src="uploadMaterialDialog.pictureImg" width="120px">
                  <i v-else class="el-icon-plus el-upload--picture-card"></i>
                </el-upload>
              </el-form-item>
            <el-form-item label="存入账号" prop="accountId">
              <el-select v-model="uploadMaterialDialog.form.accountId"
                         @change="handleSelect"
                         placeholder="请选择存入账号"
                         clearable
                         style="width: 300px">
                <el-option
                  v-for="dict in accountOptions"
                  :key="dict.id"
                  :label="dict.accountName"
                  :value="dict.id"
                />
              </el-select>
            </el-form-item>
            <el-row>
              <el-col :span="12">
                <el-form-item label="银行名称" prop="bankName">
                  {{ uploadMaterialDialog.form.bankName }}
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="银行账号" prop="accountNo">
                  {{ uploadMaterialDialog.form.accountNo }}
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="币种" prop="currency">
              {{ uploadMaterialDialog.form.currency }}
            </el-form-item>
          </el-card>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" v-preventReClick @click="uploadMaterialSubmitForm">确 定</el-button>
        <el-button @click="uploadMaterialCancel">取 消</el-button>
      </div>
    </el-dialog>

  </div>
</template>
<script>
import {
  getOrderDetail,
  updateReceiverInfo,
  updateMoneyInfo,
  closeOrder,
  updateOrderNote,
  deleteOrder,
  uploadReceiptVoucher, logisticsTracking, exportPdf, getCheckSensitiveInformation
} from '@/api/shop/order'
import LogisticsDialog from '@/views/shop/order/components/logisticsDialog';
import {formatDate} from '@/utils/date';
import VDistpicker from 'v-distpicker';
import defaultIcon from "@/assets/default_images/load_failure.jpg";
import Template from '@/views/shop/template/index'
import {
  RefundStatus,
  TakeDeliveryStatusEnum,
  DeliveryStatusEnum,
  PayTypeEnum, SourceType, OrderTypeEnum, OrderStatusEnum, OrderStatusOverseasEnum, ApplyToCustomsEnum
} from '@/enums/shop/orderEnum'
import {listPool} from "@/api/erp/capitalPool";
import {getAccountInfo} from "@/utils/amount";


// 面額校驗（保留兩位小數）
const validateAmount = (rule, value, callback) => {
  if (!value) {
    return callback(new Error('只能是正数，限2位小数'));
  }
  setTimeout(() => {
    if (!Number(value)) {
      callback(new Error('只能是正数，限2位小数'));
    } else {
      const re = /^((0{1}\.\d{1,2})|([1-9]\d*\.{1}\d{1,2})|([1-9]+\d*))$/;
      const rsCheck = re.test(value);
      if (!rsCheck) {
        callback(new Error('只能是正数，限2位小数'));
      } else if (Number(value) > 99999999) {
        callback(new Error('不能超过 99,999,999 元'));
      } else {
        callback();
      }
    }
  }, 0);
};

const defaultReceiverInfo = {
  orderId: null,
  receiverName: null,
  receiverPhone: null,
  receiverPostCode: null,
  receiverDetailAddress: null,
  receiverProvince: null,
  receiverCity: null,
  receiverRegion: null,
  status: null
};
export default {
  name: 'OrderDetail',
  components: { Template, VDistpicker, LogisticsDialog},
  data() {
    // this.uploadMaterialDialog.pictureFiles
    const validatePic = (rule, value, callback) => {
      console.log('this.uploadMaterialDialog.pictureFiles', this.uploadMaterialDialog.pictureFiles)
      if (!this.uploadMaterialDialog.pictureFiles) {
        return callback(new Error('收款凭证不能为空'));
      }
      setTimeout(() => {
        if (!this.uploadMaterialDialog.pictureFiles) {
          return callback(new Error('收款凭证不能为空'));
        } else {
          callback();
        }
      }, 0);
    };
    return {
      address: '',
      defaultImageUrl: defaultIcon,
      uploadMaterialDialog: {
        dialogVisible: false,
        loadingImg: null,
        loading: true,
        form: {
          orderId: null,
          actualReceivedAmount: null,
          receiptVoucher: null,
          accountId:null,
          accountNo:null,
          bankName :null,
          currency :null,

        },
        pictureFiles: null,
        pictureImg: null,
        rules: {
          actualReceivedAmount: [
            {
              required: true,
              validator: validateAmount,
              trigger: "change"
            }
          ],
          receiptVoucher: [
            {
              required: true,
              validator: validatePic,
              trigger: "change"
            }
          ],
          accountId:[
            {
              required: true,
              message:'请选择存入账号' ,
              trigger: "change"
            }
          ],
        },
      },
      id: null,
      order: {},
      receiverDialogVisible: false,
      receiverInfo: Object.assign({}, defaultReceiverInfo),
      moneyDialogVisible: false,
      moneyInfo: {orderId: null, freightAmount: 0, discountAmount: 0, status: null},
      messageDialogVisible: false,
      message: {title: null, content: null},
      closeDialogVisible: false,
      closeInfo: {note: null, id: null},
      markOrderDialogVisible: false,
      markInfo: {note: null},
      logisticsDialogVisible: false,
      warehouseTypeOptions: null,
      logisticsTrackingList:[],
      isSensitiveInformation:null,
      accountOptions:[],
    }
  },
  beforeRouteLeave(to, from, next) {
    if (to.name === 'Invoice') {
      to.meta.isUseCache = true;
    }
    if (to.name === 'distributorOrder') {
      to.meta.isUseCache = true;
    }
    if (to.name === 'Order') {
      to.meta.isUseCache = true;
    }
    if (to.name === 'MemberIndex') {
      to.meta.isUseCache = true;
    }
    next();
  },
  created() {
    this.id = this.list = this.$route.query.id;
    this.getCheckInfo();
    this.initOrderDetail();
    this.getDicts("sys_warehouse_type").then(response => {
      this.warehouseTypeOptions = response.data;
    });
    this.getPoolOptions()
  },
  filters: {
    deliveryStatusFormat(code) {
      for (const o of DeliveryStatusEnum) {
        if (o.code === code) {
          return o.name;
        }
      }
    },
    refundStatusFormat(code) {
      for (const o of RefundStatus) {
        if (o.code === code) {
          return o.name;
        }
      }
    },
    takeDeliveryStatusFormat(code) {
      for (const o of TakeDeliveryStatusEnum) {
        if (o.code === code) {
          return o.name;
        }
      }
    },
    formatPayType(code) {
      for (const o of PayTypeEnum) {
        if (o.code === code) {
          return o.name;
        }
      }
    },
    formatNull(value) {
      if (value === undefined || value === null || value === '') {
        return '暂无';
      } else {
        return value;
      }
    },
    formatLongText(value) {
      if (value === undefined || value === null || value === '') {
        return '暂无';
      } else if (value.length > 20) {
        return value.substr(0, 20) + '...';
      } else {
        return value;
      }
    },
    formatAddressText(value) {
      if (value === undefined || value === null || value === '') {
        return '暂无';
      } else if (value.length > 52) {
        return value.substr(0, 52) + '...';
      } else {
        return value;
      }
    },
    formatSourceType(code) {
      for (const o of SourceType) {
        if (o.code === code) {
          return o.name;
        }
      }
    },
    formatOrderType(code) {
      for (const o of OrderTypeEnum) {
        if (o.code === code) {
          return o.name;
        }
      }
    },
    formatStatus(code) {
      let statuss = OrderStatusOverseasEnum;
      if(process.env.VUE_APP_PLATFORM_TYPE === 'CN'){
        statuss = OrderStatusEnum;
      }
      for (const o of statuss) {
        if (o.code === code) {
          return o.name;
        }
      }
    },
    formatPayStatus(value) {
      if (value === 0) {
        return '未支付';
      } else if (value === 4) {
        return '已退款';
      } else {
        return '已支付';
      }
    },
    formatDeliverStatus(value) {
      if (value === 0 || value === 1) {
        return '未发货';
      } else {
        return '已发货';
      }
    },
    formatProductAttr(value) {
      if (value == null) {
        return '';
      } else {
        let attr = JSON.parse(value);
        let result = '';
        for (let i = 0; i < attr.length; i++) {
          result += attr[i].key;
          result += ":";
          result += attr[i].value;
          result += ";";
        }
        return result;
      }
    }
  },
  methods: {

    getPoolOptions() {
      this.accountOptions= []
      const platformType = process.env.VUE_APP_PLATFORM_TYPE;
      const currency = process.env.VUE_APP_BASE_CURRENCY.trim();

      listPool().then(res=>{
        const list = res.rows
        let tempList = []
       let newList =  list.filter(item=>{
          if (platformType === 'HK') {
           return  item.currency == 'HKD' || item.currency == 'MOP'
          }else{
            return item.currency == currency
          }
        })
        newList.map(item=>{
            let obj={}
            obj.id = item.id;
            obj.accountName = item.accountName
            obj.currency = item.currency
            obj.balance = item.balance
            tempList.push(obj)
          })
        this.accountOptions = tempList
      });
    },
    handleSelect(val) {
      console.log('val',val)
      listPool().then(res=>{
       const data =  res.rows.filter(i=>i.id === val)[0]
        console.log('data',data)
        this.uploadMaterialDialog.form.accountId = data.id
        this.uploadMaterialDialog.form.accountNo = data.accountId
        this.uploadMaterialDialog.form.bankName = data.bankName
        this.uploadMaterialDialog.form.currency = data.currency
        console.log('this.uploadMaterialDialog.form',this.uploadMaterialDialog.form)
      })
    },

    formatPriceMopPrice(payAmount,mopPrice) {
      if((mopPrice==null || mopPrice==0) && payAmount>0) {
        return payAmount
      }
      return mopPrice
    },
    formatAddress(order) {
      let str = order.receiverProvince;
      if (order.receiverCity != null) {
        str += "  " + order.receiverCity;
      }
      str += "  " + order.receiverRegion;
      str += "  " + order.receiverDetailAddress;
      return str;
    },
    print() {
      this.$print(this.$refs.printDom);
    },
    handlePreviewPdf(){
      const id = this.$route.query.id;
      exportPdf(id).then(response => {
        window.open(this.getFilePath("/profile/download/"+ response.msg),'_blank');
        // this.download(response.msg);
        // this.msgSuccess("导出doc成功")
      })
    },
    initOrderDetail() {
      getOrderDetail(this.id).then(response => {
        this.order = response.data;
        if(this.order.remittanceCertificate) {
          this.order.remittanceCertificateArray = []
          if(this.order.remittanceCertificate.indexOf(',')>-1) {
            let urls = this.order.remittanceCertificate.split(',')
            urls.pop()

            urls.map((v)=>{
              this.order.remittanceCertificateArray.push(this.getFilePath(v, false))
            })
          }else{
            this.order.remittanceCertificateArray.push(this.getFilePath(this.order.remittanceCertificate, false))
          }
        }
        console.log('v',this.order.remittanceCertificateArray)
        console.log(response)
        this.markInfo.note = this.order.note;
        this.address = this.formatAddress(this.order)
      });
    },
    // 覆盖默认的上传行为
    requestUpload(file) {
      this.uploadMaterialDialog.pictureFiles = file.file;
    },
    beforeUpload(file) {
      this.openLoading();
      const fileMaxSize = this.fileMaxSize;
      if (file.type != "image/jpeg" && file.type != "image/jpg" && file.type != "image/png") {
        this.msgError('文件上传错误，请上传图片类型为,如：JPG，PNG后缀的文件。');
      } else if (file.size > fileMaxSize * 1024 * 1024) {
        this.msgError('上传图片不能大于' + fileMaxSize.toString() + "M");
      } else {
        const reader = new FileReader();
        reader.readAsDataURL(file);
        reader.onload = () => {
          this.uploadMaterialDialog.pictureImg = reader.result;
        };
      }
      this.uploadMaterialDialog.loadingImg.close();
    },
    openLoading() {
      this.uploadMaterialDialog.loadingImg = this.$loading({
        lock: true,
        text: '拼命读取中',
        spinner: "el-icon-loading",
        background: "rgba(0, 0, 0, 0.7)"
      });
    },
    uploadMaterialSubmitForm() {
      this.$refs["uploadMaterialDialogForm"].validate(valid => {
        if (valid) {

          if (this.uploadMaterialDialog.pictureFiles == null) {
            this.msgError("收款凭证不能为空");
            return false;
          }

          if(this.uploadMaterialDialog.form.actualReceivedAmount < this.order.payAmount) {
            this.msgError("实际到账金额不能低于应付款金额");
            return false;
          }

          if(this.uploadMaterialDialog.form.accountId == null || this.uploadMaterialDialog.form.accountId == '') {
            this.msgError("请选择存入账号！");
            return false;
          }

          let formData = new FormData();
          formData.append("id", this.uploadMaterialDialog.form.orderId);
          formData.append("actualReceivedAmount", this.uploadMaterialDialog.form.actualReceivedAmount);
          formData.append("pictureFiles", this.uploadMaterialDialog.pictureFiles);
          formData.append("accountId", this.uploadMaterialDialog.form.accountId);
          uploadReceiptVoucher(formData).then(response => {
            this.msgSuccess("上传成功");
            this.uploadMaterialDialog.dialogVisible = false;
            this.initOrderDetail();
          });

        }
      });
    },
    uploadMaterialCancel() {
      this.uploadMaterialDialog.dialogVisible = false;
    },
    handleUploadMaterial(orderId) {
      this.uploadMaterialDialog.form.orderId = null;
      this.uploadMaterialDialog.form.actualReceivedAmount = null;
      this.uploadMaterialDialog.form.receiptVoucher = null;
      this.uploadMaterialDialog.pictureFiles = null;
      this.uploadMaterialDialog.pictureImg = null;
      this.uploadMaterialDialog.form.accountId = null;
      this.uploadMaterialDialog.form.accountNo = null;
      this.uploadMaterialDialog.form.bankName = null;
      this.uploadMaterialDialog.form.currency = null;

      this.$nextTick(()=>{
        this.$refs.uploadMaterialDialogForm.clearValidate("accountId")
        this.$refs.uploadMaterialDialogForm.clearValidate("actualReceivedAmount")
      })

      this.uploadMaterialDialog.dialogVisible = true;
      this.uploadMaterialDialog.form.orderId = orderId;
    },
    onSelectRegion(data) {
      this.receiverInfo.receiverProvince = data.province.value;
      this.receiverInfo.receiverCity = data.city.value;
      this.receiverInfo.receiverRegion = data.area.value;
    },
    formatTime(time) {
      if (time == null || time === '') {
        return '';
      }
      let date = new Date(time);
      return formatDate(date, 'yyyy-MM-dd hh:mm:ss')
    },
    formatStepStatus(value) {
      if (value === 1) {
        //待发货
        return 2;
      } else if (value === 2) {
        //已发货
        return 3;
      } else if (value === 3) {
        //已完成
        return 4;
      } else {
        //待付款、已关闭、无限订单
        return 1;
      }
    },
    showUpdateReceiverDialog() {
      this.receiverDialogVisible = true;
      this.receiverInfo = {
        orderId: this.order.id,
        receiverName: this.order.receiverName,
        receiverPhone: this.order.receiverPhone,
        receiverPostCode: this.order.receiverPostCode,
        receiverDetailAddress: this.order.receiverDetailAddress,
        receiverProvince: this.order.receiverProvince,
        receiverCity: this.order.receiverCity,
        receiverRegion: this.order.receiverRegion,
        status: this.order.status
      }
    },
    handleUpdateReceiverInfo() {
      this.$confirm('是否要修改收货信息?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        updateReceiverInfo(this.receiverInfo).then(response => {
          this.receiverDialogVisible = false;
          this.$message({
            type: 'success',
            message: '修改成功!'
          });
          getOrderDetail(this.id).then(response => {
            this.order = response.data;
          });
        });
      });
    },
    showUpdateMoneyDialog() {
      this.moneyDialogVisible = true;
      this.moneyInfo.orderId = this.order.id;
      this.moneyInfo.freightAmount = this.order.freightAmount;
      this.moneyInfo.discountAmount = this.order.discountAmount;
      this.moneyInfo.status = this.order.status;
    },
    handleUpdateMoneyInfo() {
      this.$confirm('是否要修改费用信息?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        updateMoneyInfo(this.moneyInfo).then(response => {
          this.moneyDialogVisible = false;
          this.$message({
            type: 'success',
            message: '修改成功!'
          });
          getOrderDetail(this.id).then(response => {
            this.order = response.data;
          });
        });
      });
    },
    toReturnApplyDetail(returnApplyId) {
      this.$router.push({path: '/shop/order/apply/applyOrderDetail', query: {id: returnApplyId}})
    },
    toTakeDetail(takeId){
      this.$router.push({path: '/shop/order/takeDelivery/recordDetail', query: {id: takeId}})
    },
    showMessageDialog() {
      this.messageDialogVisible = true;
      this.message.title = null;
      this.message.content = null;
    },
    handleSendMessage() {
      this.$confirm('是否要发送站内信?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.messageDialogVisible = false;
        this.$message({
          type: 'success',
          message: '发送成功!'
        });
      });
    },
    showCloseOrderDialog() {
      this.closeDialogVisible = true;
      this.closeInfo.note = null;
      this.closeInfo.id = this.id;
    },
    handleCloseOrder() {
      this.$confirm('是否要关闭?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        let params = new URLSearchParams();
        params.append("ids", [this.closeInfo.id]);
        params.append("note", this.closeInfo.note);
        closeOrder(params).then(response => {
          this.closeDialogVisible = false;
          this.$message({
            type: 'success',
            message: '订单关闭成功!'
          });
          getOrderDetail(this.id).then(response => {
            this.order = response.data;
          });
        });
      });
    },
    showMarkOrderDialog() {
      this.markOrderDialogVisible = true;
      this.markInfo.id = this.id;
      this.closeOrder.note = null;
    },
    //敏感信息查看权限
    getCheckInfo(){
      getCheckSensitiveInformation().then(response=>{
        this.isSensitiveInformation=response.data
      })
    },
    handleMarkOrder() {
      this.$confirm('是否要备注订单?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        let params = new URLSearchParams();
        params.append("id", this.markInfo.id);
        params.append("note", this.markInfo.note);
        params.append("status", this.order.status);
        updateOrderNote(params).then(response => {
          this.markOrderDialogVisible = false;
          this.$message({
            type: 'success',
            message: '订单备注成功!'
          });
          getOrderDetail(this.id).then(response => {
            this.order = response.data;
          });
        });
      });
    },
    handleDeleteOrder() {
      this.$confirm('是否要进行该删除操作?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        let params = new URLSearchParams();
        params.append("ids", [this.id]);
        deleteOrder(params).then(response => {
          this.$message({
            message: '删除成功！',
            type: 'success',
            duration: 1000
          });
          this.$router.back();
        });
      })
    },
    showLogisticsDialog(){
      logisticsTracking(this.id).then(response=>{
        console.log("logisticsTracking:",response)
        this.logisticsTrackingList = response.data;
        this.logisticsDialogVisible=true;
      })
    },
    formatWarehouseType(value) {
      var warehouseTypeOptions = this.warehouseTypeOptions;
      if (this.warehouseTypeOptions == null) {
        return value;
      }
      for (var i = 0; i < warehouseTypeOptions.length; i++) {
        if (value === parseInt(warehouseTypeOptions[i].dictValue)) {
          return warehouseTypeOptions[i].dictLabel
        }
      }
      return value;
    },
    getFilePath(data, isPreview) {
      const srcList = [process.env.VUE_APP_BASE_API + data];
      if (isPreview) {
        return srcList[0];
      } else {
        return srcList;
      }
    },
    toViewDetail(id){
      if(id != null){
        this.$router.push({
          path:`/member/details/${id}`,
        })
      }
    },
    getCurrency(){
      return process.env.VUE_APP_BASE_CURRENCY;
    },
    formatApplyToCustomesState(code){
      for (const o of ApplyToCustomsEnum) {
        if (o.code === code) {
          return o.name;
        }
      }

    },

    checkDistributorProfit(distributorProfit,distributorName){
      if(distributorProfit==null && distributorName!=null) {
        return 0;
      }
        return distributorProfit;
    }
  }
}
</script>
<style scoped>
.detail-container {
  width: 80%;
  padding: 20px 20px 20px 20px;
  margin: 20px auto;
}

.operate-container {
  background: #F2F6FC;
  height: 80px;
  margin: -20px -20px 0;
  line-height: 80px;
}

.operate-button-container {
  float: right;
  margin-right: 20px
}

.table-layout {
  margin-top: 20px;
  border-left: 1px solid #DCDFE6;
  border-top: 1px solid #DCDFE6;
}

.table-layout-new {
  margin-top: 20px;
  border-left: 1px solid #DCDFE6;
}

.table-cell {
  height: 60px;
  line-height: 40px;
  border-right: 1px solid #DCDFE6;
  border-bottom: 1px solid #DCDFE6;
  padding: 10px;
  font-size: 14px;
  color: #606266;
  text-align: center;
  overflow: hidden;
}

.product-messgae-table-cell {
  height: 100px;
  line-height: 40px;
  border-right: 1px solid #DCDFE6;
  border-bottom: 1px solid #DCDFE6;
  padding: 10px;
  font-size: 14px;
  color: #606266;
  text-align: center;
  overflow: hidden;
}

.product-address-table-cell {
  height: 100px;
  line-height: 40px;
  border-right: 1px solid #DCDFE6;
  border-bottom: 1px solid #DCDFE6;
  padding: 10px;
  font-size: 14px;
  color: #606266;
  text-align: center;
  overflow: hidden;
}

.table-cell-new {
  height: 120px;
  line-height: 90px;
  border-right: 1px solid #DCDFE6;
  border-bottom: 1px solid #DCDFE6;
  padding: 10px;
  font-size: 14px;
  color: #606266;
  text-align: center;
  overflow: hidden;
}
.table-cell-new2-container{
  display: flex;
}
.table-cell-new2 {
  height: auto;
  line-height: 90px;
  border-right: 1px solid #DCDFE6;
  border-bottom: 1px solid #DCDFE6;
  padding: 10px;
  font-size: 14px;
  color: #606266;
  text-align: center;
  overflow: hidden;
}

.table-cell-title {
  border-right: 1px solid #DCDFE6;
  border-bottom: 1px solid #DCDFE6;
  padding: 10px;
  background: #F2F6FC;
  text-align: center;
  font-size: 14px;
  color: #303133;
}

.span-width {
  width: 14.28%;
}

.over{
  overflow : hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
/deep/ .el-image__preview{
  object-fit: contain;
}
</style>


