<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>Transfer详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">新仓库ID:</div></td>
                                <td><div class="cell">{{transferData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">调拨时间:</div>
                                </td><td><div class="cell">{{transferData.transferTime}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">操作人:</div>
                                </td><td><div class="cell">{{transferData.creator}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">审核时间:</div>
                                </td><td><div class="cell">{{transferData.approveTime}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">审核人:</div>
                                </td><td><div class="cell">{{transferData.approver}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">状态：0->创建；1->已批准；2->拒绝；:</div>
                                </td><td><div class="cell">{{transferData.status}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">拒绝理由:</div>
                                </td><td><div class="cell">{{transferData.rejectReason}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">附言:</div>
                                </td><td><div class="cell">{{transferData.remark}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">原仓库ID:</div>
                                </td><td><div class="cell">{{transferData.fromWarehouseId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">新仓库ID:</div>
                                </td><td><div class="cell">{{transferData.toWarehouseId}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getTransferDetailsData } from "@/api/erp/transfer";

    export default {
        name: "TransferDetails",
        data() {
            return {
               transferData:{}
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
                getTransferDetailsData(id).then(response => {
                    this.transferData = response.data;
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
