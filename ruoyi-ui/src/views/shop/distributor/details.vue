<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>分销商详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">分销商编码:</div></td>
                                <td><div class="cell">{{distributorData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">分销商名称:</div>
                                </td><td><div class="cell">{{distributorData.name}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">经销商类型</div>
                                </td><td><div class="cell">{{distributorData.type}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">分销商状态:</div>
                                </td><td><div class="cell">{{distributorData.status}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">审批人ID:</div>
                                </td><td><div class="cell">{{distributorData.approvedBy}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">佣金分成比例:</div>
                                </td><td><div class="cell">{{distributorData.shareRatio}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">分销商编码:</div>
                                </td><td><div class="cell">{{distributorData.distributorCode}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getDistributorDetailsData } from "@/api/shop/distributor";

    export default {
        name: "DistributorDetails",
        data() {
            return {
               distributorData:{}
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
                getDistributorDetailsData(id).then(response => {
                    this.distributorData = response.data;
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
