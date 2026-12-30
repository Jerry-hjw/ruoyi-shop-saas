<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>Out详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">创建时间:</div></td>
                                <td><div class="cell">{{outData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">仓库ID:</div>
                                </td><td><div class="cell">{{outData.warehouseId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">出仓时间:</div>
                                </td><td><div class="cell">{{outData.outTime}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">操作人:</div>
                                </td><td><div class="cell">{{outData.creator}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">审核时间:</div>
                                </td><td><div class="cell">{{outData.approveTime}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">审核人:</div>
                                </td><td><div class="cell">{{outData.approver}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">状态：0->创建；1->已批准；2->拒绝；:</div>
                                </td><td><div class="cell">{{outData.status}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">拒绝理由:</div>
                                </td><td><div class="cell">{{outData.rejectReason}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">附言:</div>
                                </td><td><div class="cell">{{outData.remark}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">出仓送货单号:</div>
                                </td><td><div class="cell">{{outData.deliveryOutBillNumber}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">进仓类型:</div>
                                </td><td><div class="cell">{{outData.stockInType}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">进仓ID:</div>
                                </td><td><div class="cell">{{outData.stockInId}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getOutDetailsData } from "@/api/erp/stockOut";

    export default {
        name: "OutDetails",
        data() {
            return {
               outData:{}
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
                getOutDetailsData(id).then(response => {
                    this.outData = response.data;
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
