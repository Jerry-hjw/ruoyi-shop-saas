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
                                <td><div class="cell">ID:</div></td>
                                <td><div class="cell">{{historyData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">仓库:</div>
                                </td><td><div class="cell">{{historyData.warehouseType}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">商品:</div>
                                </td><td><div class="cell">{{historyData.productId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">规格:</div>
                                </td><td><div class="cell">{{historyData.skuStockId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">会员价:</div>
                                </td><td><div class="cell">{{historyData.priceBefore}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">会员价:</div>
                                </td><td><div class="cell">{{historyData.priceAfter}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">初级加盟价:</div>
                                </td><td><div class="cell">{{historyData.agentPriceBefore}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">初级加盟价:</div>
                                </td><td><div class="cell">{{historyData.agentPriceAfter}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">高级加盟价:</div>
                                </td><td><div class="cell">{{historyData.secAgentPriceBefore}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">高级加盟价:</div>
                                </td><td><div class="cell">{{historyData.secAgentPriceAfter}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">区域加盟价:</div>
                                </td><td><div class="cell">{{historyData.regionalAgentPriceBefore}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">区域加盟价:</div>
                                </td><td><div class="cell">{{historyData.regionalAgentPriceAfter}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">省级加盟价:</div>
                                </td><td><div class="cell">{{historyData.provincialAgentPriceBefore}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">省级加盟价:</div>
                                </td><td><div class="cell">{{historyData.provincialAgentPriceAfter}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">市场价:</div>
                                </td><td><div class="cell">{{historyData.originalPriceBefore}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">市场价:</div>
                                </td><td><div class="cell">{{historyData.originalPriceAfter}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">操作人:</div>
                                </td><td><div class="cell">{{historyData.creator}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">审核人:</div>
                                </td><td><div class="cell">{{historyData.approver}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">审核时间:</div>
                                </td><td><div class="cell">{{historyData.approveTime}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getHistoryDetailsData } from "@/api/shop/history";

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
