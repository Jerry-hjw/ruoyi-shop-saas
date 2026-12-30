<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>OrderReturnReason详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">添加时间:</div></td>
                                <td><div class="cell">{{orderReturnReasonData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">退货类型:</div>
                                </td><td><div class="cell">{{orderReturnReasonData.name}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">退货类型:</div>
                                </td><td><div class="cell">{{orderReturnReasonData.sort}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">状态：0-&gt;不启用；1-&gt;启用:</div>
                                </td><td><div class="cell">{{orderReturnReasonData.status}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getOrderReturnReasonDetailsData } from "@/api/shop/orderReturnReason";

    export default {
        name: "OrderReturnReasonDetails",
        data() {
            return {
               orderReturnReasonData:{}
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
                getOrderReturnReasonDetailsData(id).then(response => {
                    this.orderReturnReasonData = response.data;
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
