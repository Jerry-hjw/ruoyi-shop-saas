<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>InventoryWarehouseType详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">库存单价:</div></td>
                                <td><div class="cell">{{inventoryWarehouseTypeData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">仓库类型:</div>
                                </td><td><div class="cell">{{inventoryWarehouseTypeData.warehouseType}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">产品ID:</div>
                                </td><td><div class="cell">{{inventoryWarehouseTypeData.procudtId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">规格ID:</div>
                                </td><td><div class="cell">{{inventoryWarehouseTypeData.skuStockId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">库存数量:</div>
                                </td><td><div class="cell">{{inventoryWarehouseTypeData.stockQty}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">库存单价:</div>
                                </td><td><div class="cell">{{inventoryWarehouseTypeData.unitCost}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getInventoryWarehouseTypeDetailsData } from "@/api/erp/inventoryWarehouseType";

    export default {
        name: "InventoryWarehouseTypeDetails",
        data() {
            return {
               inventoryWarehouseTypeData:{}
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
                getInventoryWarehouseTypeDetailsData(id).then(response => {
                    this.inventoryWarehouseTypeData = response.data;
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
