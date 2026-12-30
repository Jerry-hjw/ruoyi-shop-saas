<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>Account详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">ID:</div></td>
                                <td><div class="cell">{{accountData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">账号名称:</div>
                                </td><td><div class="cell">{{accountData.name}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">账号编号:</div>
                                </td><td><div class="cell">{{accountData.accountNo}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">账号类型:</div>
                                </td><td><div class="cell">{{accountData.type}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">可用余额:</div>
                                </td><td><div class="cell">{{accountData.availableBalance}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">冻结金额:</div>
                                </td><td><div class="cell">{{accountData.frozenBalance}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getAccountDetailsData } from "@/api/erp/account";

    export default {
        name: "AccountDetails",
        data() {
            return {
               accountData:{}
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
                getAccountDetailsData(id).then(response => {
                    this.accountData = response.data;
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
