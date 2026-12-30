<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>SeckillActivity详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">ID:</div></td>
                                <td><div class="cell">{{seckillActivityData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">標題:</div>
                                </td><td><div class="cell">{{seckillActivityData.title}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">開始時間:</div>
                                </td><td><div class="cell">{{seckillActivityData.beginTime}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">結束時間:</div>
                                </td><td><div class="cell">{{seckillActivityData.endTime}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">LOGO:</div>
                                </td><td><div class="cell">{{seckillActivityData.logo}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">活動大圖:</div>
                                </td><td><div class="cell">{{seckillActivityData.bigPic}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">状态:</div>
                                </td><td><div class="cell">{{seckillActivityData.status}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">排序:</div>
                                </td><td><div class="cell">{{seckillActivityData.sort}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getSeckillActivityDetailsData } from "@/api/shop/seckillActivity";

    export default {
        name: "SeckillActivityDetails",
        data() {
            return {
               seckillActivityData:{}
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
                getSeckillActivityDetailsData(id).then(response => {
                    this.seckillActivityData = response.data;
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
