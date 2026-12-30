<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>Products详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">更新时间:</div></td>
                                <td><div class="cell">{{productsData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">仓库ID:</div>
                                </td><td><div class="cell">{{productsData.warehouseId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">入仓单完成时间:</div>
                                </td><td><div class="cell">{{productsData.stockInTime}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">进仓单id:</div>
                                </td><td><div class="cell">{{productsData.stockInId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">商品id:</div>
                                </td><td><div class="cell">{{productsData.productId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">规格id:</div>
                                </td><td><div class="cell">{{productsData.skuStockId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">计量单位id:</div>
                                </td><td><div class="cell">{{productsData.unitId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">RFID:</div>
                                </td><td><div class="cell">{{productsData.rfid}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">RFID:</div>
                                </td><td><div class="cell">{{productsData.memberId}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getProductsDetailsData } from "@/api/erp/warehouseProducts";

    export default {
        name: "WarehouseProductsDetails",
        data() {
            return {
               productsData:{}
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
                getProductsDetailsData(id).then(response => {
                    this.productsData = response.data;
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
