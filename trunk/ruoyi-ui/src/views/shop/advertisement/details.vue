<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>Advertisement详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">广告的id:</div></td>
                                <td><div class="cell">{{advertisementData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">名称:</div>
                                </td><td><div class="cell">{{advertisementData.name}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">位置:</div>
                                </td><td><div class="cell">{{advertisementData.position}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">开始时间:</div>
                                </td><td><div class="cell">{{advertisementData.beginTime}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">结束时间:</div>
                                </td><td><div class="cell">{{advertisementData.endTime}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">状态:</div>
                                </td><td><div class="cell">{{advertisementData.status}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">图片:</div>
                                </td><td><div class="cell">{{advertisementData.picture}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">排序:</div>
                                </td><td><div class="cell">{{advertisementData.sort}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">种类:</div>
                                </td><td><div class="cell">{{advertisementData.type}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">内容:</div>
                                </td><td><div class="cell">{{advertisementData.typeContent}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">备注:</div>
                                </td><td><div class="cell">{{advertisementData.remark}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getAdvertisementDetailsData } from "@/api/shop/advertisement";

    export default {
        name: "AdvertisementDetails",
        data() {
            return {
               advertisementData:{}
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
                getAdvertisementDetailsData(id).then(response => {
                    this.advertisementData = response.data;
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
