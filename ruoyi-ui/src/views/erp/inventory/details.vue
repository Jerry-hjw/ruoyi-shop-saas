<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>Inventory详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">单位id:</div></td>
                                <td><div class="cell">{{inventoryData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">仓库id:</div>
                                </td><td><div class="cell">{{inventoryData.warehouseId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">商品id:</div>
                                </td><td><div class="cell">{{inventoryData.productId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">规格id:</div>
                                </td><td><div class="cell">{{inventoryData.skuStockId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">库存数:</div>
                                </td><td><div class="cell">{{inventoryData.stockQuantity}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">冻结数:</div>
                                </td><td><div class="cell">{{inventoryData.lockQuantity}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">上次盘点数:</div>
                                </td><td><div class="cell">{{inventoryData.lastCheckQuantity}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">单位id:</div>
                                </td><td><div class="cell">{{inventoryData.unitId}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getInventoryDetailsData } from "@/api/erp/inventory";

    export default {
        name: "InventoryDetails",
        data() {
            return {
               inventoryData:{}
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
                getInventoryDetailsData(id).then(response => {
                    this.inventoryData = response.data;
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
