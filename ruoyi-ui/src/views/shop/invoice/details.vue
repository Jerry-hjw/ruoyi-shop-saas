<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>Invoice详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">订单id:</div></td>
                                <td><div class="cell">{{invoiceData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">订单编号:</div>
                                </td><td><div class="cell">{{invoiceData.orderSn}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">下单时间:</div>
                                </td><td><div class="cell">{{invoiceData.createTime}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">订单总额:</div>
                                </td><td><div class="cell">{{invoiceData.totalAmount}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">支付方式：0-&gt;未支付；1-&gt;支付宝；2-&gt;微信:</div>
                                </td><td><div class="cell">{{invoiceData.payType}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">订单来源：0-&gt;PC订单；1-&gt;app订单:</div>
                                </td><td><div class="cell">{{invoiceData.sourceType}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">订单状态：0-&gt;待付款；1-&gt;待发货；2-&gt;已发货；3-&gt;已完成；4-&gt;已关闭；5-&gt;无效订单:</div>
                                </td><td><div class="cell">{{invoiceData.status}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">订单类型：0-&gt;正常订单；1-&gt;秒杀订单:</div>
                                </td><td><div class="cell">{{invoiceData.orderType}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">发票类型：0-&gt;不开发票；1-&gt;电子发票；2-&gt;纸质发票:</div>
                                </td><td><div class="cell">{{invoiceData.billType}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">发票抬头:</div>
                                </td><td><div class="cell">{{invoiceData.billHeader}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getInvoiceDetailsData } from "@/api/shop/invoice";

    export default {
        name: "InvoiceDetails",
        data() {
            return {
               invoiceData:{}
            };
        },
      beforeRouteLeave(to, from, next) {
        if (to.name === 'Invoice') {
          to.meta.isUseCache = true;
        }
        next();
      },
        created() {
            var id = this.$route.params.id;
            this.openLoading();
            this.getList(id);
        },
        methods: {
            /** 查询服务器信息 */
            getList(id) {
                getInvoiceDetailsData(id).then(response => {
                    this.invoiceData = response.data;
                    this.loading.close();
                });
            },
            // 打开加载层
            openLoading() {
                this.loading = this.$loading({
                    lock: true,
                    text: "拼命读取中",
                    spinner: "el-icon-loading",
                    background: "rgba(0, 0, 0, 0.7)"
                });
            }
        }
    };
</script>
