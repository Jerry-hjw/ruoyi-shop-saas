<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>Home_brand详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">ID:</div></td>
                                <td><div class="cell">{{home_brandData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">品牌id:</div>
                                </td><td><div class="cell">{{home_brandData.brandId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">品牌名称:</div>
                                </td><td><div class="cell">{{home_brandData.brandName}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">推荐状态:</div>
                                </td><td><div class="cell">{{home_brandData.recommendStatus}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">排序:</div>
                                </td><td><div class="cell">{{home_brandData.sort}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getHome_brandDetailsData } from "@/api/shop/home_brand";

    export default {
        name: "Home_brandDetails",
        data() {
            return {
               home_brandData:{}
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
                getHome_brandDetailsData(id).then(response => {
                    this.home_brandData = response.data;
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
