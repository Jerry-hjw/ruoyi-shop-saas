<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>Comment详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">评论时间:</div></td>
                                <td><div class="cell">{{commentData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">商品ID:</div>
                                </td><td><div class="cell">{{commentData.productId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">用户ID:</div>
                                </td><td><div class="cell">{{commentData.memberId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">活动类型:</div>
                                </td><td><div class="cell">{{commentData.type}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">仓库类型:</div>
                                </td><td><div class="cell">{{commentData.warehouseType}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">精选活动商品ID:</div>
                                </td><td><div class="cell">{{commentData.activityProductId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">秒杀活动商品ID:</div>
                                </td><td><div class="cell">{{commentData.seckillProductId}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">评论内容:</div>
                                </td><td><div class="cell">{{commentData.commentContent}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">评论星级:</div>
                                </td><td><div class="cell">{{commentData.commentStar}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">审核状态:</div>
                                </td><td><div class="cell">{{commentData.auditStatus}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getCommentDetailsData } from "@/api/shop/comment";

    export default {
        name: "CommentDetails",
        data() {
            return {
               commentData:{}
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
                getCommentDetailsData(id).then(response => {
                    this.commentData = response.data;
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
