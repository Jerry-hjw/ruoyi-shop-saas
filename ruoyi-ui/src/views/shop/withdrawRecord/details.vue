<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>WithdrawRecord详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">ID:</div></td>
                                <td><div class="cell">{{withdrawRecordData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">提现状态:</div>
                                </td><td><div class="cell">{{withdrawRecordData.status}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">提现金额:</div>
                                </td><td><div class="cell">{{withdrawRecordData.withdrawAmount}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">提现时间:</div>
                                </td><td><div class="cell">{{withdrawRecordData.withdrawTime}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">提现手续费:</div>
                                </td><td><div class="cell">{{withdrawRecordData.withdrawCharge}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">身份证:</div>
                                </td><td><div class="cell">{{withdrawRecordData.owerCard}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">银行卡:</div>
                                </td><td><div class="cell">{{withdrawRecordData.bankCard}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">流水编号:</div>
                                </td><td><div class="cell">{{withdrawRecordData.serialNo}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">到账金额:</div>
                                </td><td><div class="cell">{{withdrawRecordData.arrivalAmount}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">分销商ID:</div>
                                </td><td><div class="cell">{{withdrawRecordData.distributorId}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getWithdrawRecordDetailsData } from "@/api/shop/withdrawRecord";

    export default {
        name: "WithdrawRecordDetails",
        data() {
            return {
               withdrawRecordData:{}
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
                getWithdrawRecordDetailsData(id).then(response => {
                    this.withdrawRecordData = response.data;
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
