<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>Category详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">主键id:</div></td>
                                <td><div class="cell">{{categoryData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">状态:</div>
                                </td><td><div class="cell">{{categoryData.status}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">查询分类名:</div>
                                </td><td><div class="cell">{{categoryData.name}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getCategoryDetailsData } from "@/api/shop/searchCategory";

    export default {
        name: "CategoryDetails",
        data() {
            return {
               categoryData:{}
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
                getCategoryDetailsData(id).then(response => {
                    this.categoryData = response.data;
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
