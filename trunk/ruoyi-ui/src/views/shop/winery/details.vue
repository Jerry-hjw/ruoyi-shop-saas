<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>Winery详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">商品类别id:</div></td>
                                <td><div class="cell">{{wineryData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">代碼:</div>
                                </td><td><div class="cell">{{wineryData.code}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">商品类别名称:</div>
                                </td><td><div class="cell">{{wineryData.name}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">上级分类的编号：0表示一级分类:</div>
                                </td><td><div class="cell">{{wineryData.parentId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">分类级别：1-&gt;1级；2-&gt;2级:</div>
                                </td><td><div class="cell">{{wineryData.level}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">rfid代码:</div>
                                </td><td><div class="cell">{{wineryData.rfidCode}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getWineryDetailsData } from "@/api/shop/winery";

    export default {
        name: "WineryDetails",
        data() {
            return {
               wineryData:{}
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
                getWineryDetailsData(id).then(response => {
                    this.wineryData = response.data;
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
