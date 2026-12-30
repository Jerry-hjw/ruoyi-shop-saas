<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>AccountChangeHistory详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">ID:</div></td>
                                <td><div class="cell">{{accountChangeHistoryData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">账号ID:</div>
                                </td><td><div class="cell">{{accountChangeHistoryData.accountId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">流水编号:</div>
                                </td><td><div class="cell">{{accountChangeHistoryData.serialNo}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">子账户类型:</div>
                                </td><td><div class="cell">{{accountChangeHistoryData.subAccountType}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">项目:</div>
                                </td><td><div class="cell">{{accountChangeHistoryData.project}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">变动前金额:</div>
                                </td><td><div class="cell">{{accountChangeHistoryData.beforeChangeAmount}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">存入金额:</div>
                                </td><td><div class="cell">{{accountChangeHistoryData.depositedAmount}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">支出金额:</div>
                                </td><td><div class="cell">{{accountChangeHistoryData.withdrawalAmount}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">变动后金额:</div>
                                </td><td><div class="cell">{{accountChangeHistoryData.afterChangeAmount}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">原始单据类型:</div>
                                </td><td><div class="cell">{{accountChangeHistoryData.originalOrderType}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">原始单编号:</div>
                                </td><td><div class="cell">{{accountChangeHistoryData.originalNo}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">创建时间:</div>
                                </td><td><div class="cell">{{accountChangeHistoryData.createTime}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getAccountChangeHistoryDetailsData } from "@/api/erp/accountChangeHistory";

    export default {
        name: "AccountChangeHistoryDetails",
        data() {
            return {
               accountChangeHistoryData:{}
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
                getAccountChangeHistoryDetailsData(id).then(response => {
                    this.accountChangeHistoryData = response.data;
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
