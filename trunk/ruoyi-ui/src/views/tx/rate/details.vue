<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>Rate详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">ID:</div></td>
                                <td><div class="cell">{{rateData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">卖出货币id:</div>
                                </td><td><div class="cell">{{rateData.sellCurrencyId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">买入货币id:</div>
                                </td><td><div class="cell">{{rateData.buyCurrencyId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">交换汇率:</div>
                                </td><td><div class="cell">{{rateData.exchangeRate}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">用户ID:</div>
                                </td><td><div class="cell">{{rateData.auditBy}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">创建时间:</div>
                                </td><td><div class="cell">{{rateData.createTime}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">审核时间:</div>
                                </td><td><div class="cell">{{rateData.auditTime}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">审核状态:</div>
                                </td><td><div class="cell">{{rateData.auditStatus}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getRateDetailsData } from "@/api/tx/rate";

    export default {
        name: "RateDetails",
        data() {
            return {
               rateData:{}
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
                getRateDetailsData(id).then(response => {
                    this.rateData = response.data;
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
