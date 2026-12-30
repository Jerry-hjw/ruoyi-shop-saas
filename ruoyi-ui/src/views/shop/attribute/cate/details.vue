<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>Type详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">ID:</div></td>
                                <td><div class="cell">{{typeData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">类别名称:</div>
                                </td><td><div class="cell">{{typeData.name}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">属性数量:</div>
                                </td><td><div class="cell">{{typeData.attributeCount}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">参数数量:</div>
                                </td><td><div class="cell">{{typeData.paramCount}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getTypeDetailsData } from "@/api/shop/attributeCate";

    export default {
        name: "TypeDetails",
        data() {
            return {
               typeData:{}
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
                getTypeDetailsData(id).then(response => {
                    this.typeData = response.data;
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
