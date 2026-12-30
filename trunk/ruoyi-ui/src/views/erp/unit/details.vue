<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>Unit详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">创建时间:</div></td>
                                <td><div class="cell">{{unitData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">单位名称:</div>
                                </td><td><div class="cell">{{unitData.name}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">基础单位:</div>
                                </td><td><div class="cell">{{unitData.basicUnit}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">副单位:</div>
                                </td><td><div class="cell">{{unitData.otherUnit}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">比例:</div>
                                </td><td><div class="cell">{{unitData.ratio}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">删除状态：0->未删除；1->已删除:</div>
                                </td><td><div class="cell">{{unitData.deleteStatus}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getUnitDetailsData } from "@/api/erp/unit";

    export default {
        name: "UnitDetails",
        data() {
            return {
               unitData:{}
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
                getUnitDetailsData(id).then(response => {
                    this.unitData = response.data;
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
