<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>Order详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">主键id:</div></td>
                                <td><div class="cell">{{orderData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">仓库id:</div>
                                </td><td><div class="cell">{{orderData.warehouseId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">客户id:</div>
                                </td><td><div class="cell">{{orderData.customerId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">操作人(sys_user):</div>
                                </td><td><div class="cell">{{orderData.creator}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">审核人(sys_user):</div>
                                </td><td><div class="cell">{{orderData.approve}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">审核时间:</div>
                                </td><td><div class="cell">{{orderData.approveTime}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">支付方式:</div>
                                </td><td><div class="cell">{{orderData.paymentType}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">状态(0:已创建，1:已审批，2:已拒绝，3:已完成):</div>
                                </td><td><div class="cell">{{orderData.status}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">备注:</div>
                                </td><td><div class="cell">{{orderData.remark}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">拒绝理由:</div>
                                </td><td><div class="cell">{{orderData.rejectReason}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">完成时间:</div>
                                </td><td><div class="cell">{{orderData.completeTime}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">操作员id:</div>
                                </td><td><div class="cell">{{orderData.operator}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">终端编号id:</div>
                                </td><td><div class="cell">{{orderData.terminalNumberId}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getOrderDetailsData } from "@/api/erp/b2bOrder";

    export default {
        name: "B2bOrderDetails",
        data() {
            return {
               orderData:{}
            };
        },

        created() {
            var id = this.$route.params.id;
            this.openLoading();
            this.getList(id);
        },
        methods: {
            /** 查询服务器信息 */
            getList(id) {
                getOrderDetailsData(id).then(response => {
                    this.orderData = response.data;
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
