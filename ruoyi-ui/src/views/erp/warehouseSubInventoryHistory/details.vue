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
                                <td><div class="cell">备注:</div></td>
                                <td><div class="cell">{{historyData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">仓库id:</div>
                                </td><td><div class="cell">{{historyData.warehouseId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">商品id:</div>
                                </td><td><div class="cell">{{historyData.productId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">规格id:</div>
                                </td><td><div class="cell">{{historyData.skuStockId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">原始单类型:</div>
                                </td><td><div class="cell">{{historyData.sourceType}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">原始单id:</div>
                                </td><td><div class="cell">{{historyData.sourceId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">变动前数量:</div>
                                </td><td><div class="cell">{{historyData.beforeQuantity}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">变动数量:</div>
                                </td><td><div class="cell">{{historyData.changeQuantity}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">变动后数量:</div>
                                </td><td><div class="cell">{{historyData.afterQuantity}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">单位id:</div>
                                </td><td><div class="cell">{{historyData.unitId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">备注:</div>
                                </td><td><div class="cell">{{historyData.remark}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getHistoryDetailsData } from "@/api/erp/inventoryHistory";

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
