<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>History详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">主键id:</div></td>
                                <td><div class="cell">{{historyData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">供应商账户id:</div>
                                </td><td><div class="cell">{{historyData.supplierAccountId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">流水编号:</div>
                                </td><td><div class="cell">{{historyData.serialNo}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">0 => 可用余额:</div>
                                </td><td><div class="cell">{{historyData.subAccountType}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">项目:</div>
                                </td><td><div class="cell">{{historyData.project}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">变动前金额:</div>
                                </td><td><div class="cell">{{historyData.beforeChangeAmount}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">存入金额:</div>
                                </td><td><div class="cell">{{historyData.depositedAmount}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">支出金额:</div>
                                </td><td><div class="cell">{{historyData.withdrawalAmount}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">变动后金额:</div>
                                </td><td><div class="cell">{{historyData.afterChangeAmount}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">原始单据类型:</div>
                                </td><td><div class="cell">{{historyData.originalOrderType}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">原始单编号:</div>
                                </td><td><div class="cell">{{historyData.originalNo}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getHistoryDetailsData } from "@/api/erp/supplierAccountChangeHistory";

    export default {
        name: "HistoryDetails",
        data() {
            return {
               historyData:{}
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
                getHistoryDetailsData(id).then(response => {
                    this.historyData = response.data;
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
