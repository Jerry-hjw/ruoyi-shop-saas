<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>AdjustingUserAmount详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">ID:</div></td>
                                <td><div class="cell">{{adjustingUserAmountData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">分销商:</div>
                                </td><td><div class="cell">{{adjustingUserAmountData.accountId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">账户金额类型:</div>
                                </td><td><div class="cell">{{adjustingUserAmountData.subAccountType}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">调整金额:</div>
                                </td><td><div class="cell">{{adjustingUserAmountData.amount}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">状态：0待审批；1已拒绝；2已完成:</div>
                                </td><td><div class="cell">{{adjustingUserAmountData.status}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">拒绝理由:</div>
                                </td><td><div class="cell">{{adjustingUserAmountData.rejectReason}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">附言:</div>
                                </td><td><div class="cell">{{adjustingUserAmountData.remark}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">操作人:</div>
                                </td><td><div class="cell">{{adjustingUserAmountData.creator}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">审核时间:</div>
                                </td><td><div class="cell">{{adjustingUserAmountData.approveTime}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">审核人:</div>
                                </td><td><div class="cell">{{adjustingUserAmountData.approver}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getAdjustingUserAmountDetailsData } from "@/api/shop/adjustingUserAmount";

    export default {
        name: "AdjustingUserAmountDetails",
        data() {
            return {
               adjustingUserAmountData:{}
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
                getAdjustingUserAmountDetailsData(id).then(response => {
                    this.adjustingUserAmountData = response.data;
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
