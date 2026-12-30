<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>Subject详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">主键id:</div></td>
                                <td><div class="cell">{{subjectData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">交易标的名称:</div>
                                </td><td><div class="cell">{{subjectData.name}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">交易标的描述:</div>
                                </td><td><div class="cell">{{subjectData.description}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">所属贸易类型：0、服务贸易 1、货物贸易:</div>
                                </td><td><div class="cell">{{subjectData.commerceType}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">交易标的代码:</div>
                                </td><td><div class="cell">{{subjectData.code}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getSubjectDetailsData } from "@/api/tx/subject";

    export default {
        name: "SubjectDetails",
        data() {
            return {
               subjectData:{}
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
                getSubjectDetailsData(id).then(response => {
                    this.subjectData = response.data;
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
