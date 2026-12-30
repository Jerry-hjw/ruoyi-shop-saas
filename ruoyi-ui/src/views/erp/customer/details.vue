<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>Customer详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">主键id:</div></td>
                                <td><div class="cell">{{customerData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">客户名称:</div>
                                </td><td><div class="cell">{{customerData.name}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">联系电话:</div>
                                </td><td><div class="cell">{{customerData.phone}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">状态(0:禁用，1:启用):</div>
                                </td><td><div class="cell">{{customerData.status}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getCustomerDetailsData } from "@/api/erp/customer";

    export default {
        name: "CustomerDetails",
        data() {
            return {
               customerData:{}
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
                getCustomerDetailsData(id).then(response => {
                    this.customerData = response.data;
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
