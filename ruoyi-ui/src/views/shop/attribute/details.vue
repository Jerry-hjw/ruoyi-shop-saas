<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>Attribute详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">ID:</div></td>
                                <td><div class="cell">{{attributeData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">规格名或者参数名:</div>
                                </td><td><div class="cell">{{attributeData.name}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">属性选择类型：0-&gt;唯一；1-&gt;单选；2-&gt;多选:</div>
                                </td><td><div class="cell">{{attributeData.selectType}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">属性录入方式：0-&gt;手工录入；1-&gt;从列表中选取:</div>
                                </td><td><div class="cell">{{attributeData.inputType}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">可选值列表，以逗号隔开:</div>
                                </td><td><div class="cell">{{attributeData.inputList}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">排序字段：最高的可以单独上传图片:</div>
                                </td><td><div class="cell">{{attributeData.sort}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">分类筛选样式：1-&gt;普通；1-&gt;颜色:</div>
                                </td><td><div class="cell">{{attributeData.filterType}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">检索类型；0-&gt;不需要进行检索；1-&gt;关键字检索；2-&gt;范围检索:</div>
                                </td><td><div class="cell">{{attributeData.searchType}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">相同属性产品是否关联；0-&gt;不关联；1-&gt;关联:</div>
                                </td><td><div class="cell">{{attributeData.relatedStatus}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">是否支持手动新增；0-&gt;不支持；1-&gt;支持:</div>
                                </td><td><div class="cell">{{attributeData.handAddStatus}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">属性的类型；0-&gt;规格；1-&gt;参数:</div>
                                </td><td><div class="cell">{{attributeData.type}}</div></td>
                            </tr>
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getAttributeDetailsData } from "@/api/shop/attribute";

    export default {
        name: "AttributeDetails",
        data() {
            return {
               attributeData:{}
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
                getAttributeDetailsData(id).then(response => {
                    this.attributeData = response.data;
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
