<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>Adjust详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">附言:</div></td>
                                <td><div class="cell">{{adjustData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">仓库ID:</div>
                                </td><td><div class="cell">{{adjustData.warehouseId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">调节时间:</div>
                                </td><td><div class="cell">{{adjustData.transferTime}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">操作人:</div>
                                </td><td><div class="cell">{{adjustData.creator}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">审核时间:</div>
                                </td><td><div class="cell">{{adjustData.approveTime}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">审核人:</div>
                                </td><td><div class="cell">{{adjustData.approver}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">状态：0->创建；1->已批准；2->拒绝；:</div>
                                </td><td><div class="cell">{{adjustData.status}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">拒绝理由:</div>
                                </td><td><div class="cell">{{adjustData.rejectReason}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">附言:</div>
                                </td><td><div class="cell">{{adjustData.remark}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getAdjustDetailsData } from "@/api/erp/adjust";

    export default {
        name: "AdjustDetails",
        data() {
            return {
               adjustData:{}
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
                getAdjustDetailsData(id).then(response => {
                    this.adjustData = response.data;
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
