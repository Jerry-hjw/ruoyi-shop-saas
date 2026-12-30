<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>Warehouse详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">创建时间:</div></td>
                                <td><div class="cell">{{warehouseData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">仓库名称:</div>
                                </td><td><div class="cell">{{warehouseData.name}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">仓库地址:</div>
                                </td><td><div class="cell">{{warehouseData.address}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">仓库描述:</div>
                                </td><td><div class="cell">{{warehouseData.remark}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">仓库类型：0->国内仓；1->保税仓；2->海外仓:</div>
                                </td><td><div class="cell">{{warehouseData.type}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">状态：0->停用；1->有效:</div>
                                </td><td><div class="cell">{{warehouseData.status}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getWarehouseDetailsData } from "@/api/erp/warehouse";

    export default {
        name: "WarehouseDetails",
        data() {
            return {
               warehouseData:{}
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
                getWarehouseDetailsData(id).then(response => {
                    this.warehouseData = response.data;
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
