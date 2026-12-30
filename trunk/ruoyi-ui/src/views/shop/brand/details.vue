<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>品牌详情</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
                            <tr v-if="false">
                                <td><div class="cell">ID:</div></td>
                                <td><div class="cell">{{brandData.id}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">首字母:</div>
                                </td><td><div class="cell">{{brandData.firstLetter}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">LOGO:</div>
                                </td><td><div class="cell"><img style="width:180px;height:100px;" :src=getFilePath(brandData.logo) fit="scale-down"></div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">专区大图:</div>
                                </td><td><div class="cell"><img style="width:180px;height:100px;" :src=getFilePath(brandData.bigPic) fit="scale-down"></div></td>
                            </tr>
                            <tr>
                              <td width="180px"><div class="cell">PC图片:</div>
                              </td><td><div class="cell"><img style="width:180px;height:100px;" :src=getFilePath(brandData.pcBigPic) fit="scale-down"></div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">简介:</div>
                                </td><td><div><Xqs class="details_box"  v-html="description"></Xqs></div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">排序:</div>
                                </td><td><div class="cell">{{brandData.sort}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px">
                                  <div class="cell">展示:</div>
                                </td>
                                <td>
                                  <template>
                                    <el-radio v-model="showStatus" label="1" disabled>是</el-radio>
                                    <el-radio v-model="showStatus" label="0" disabled>否</el-radio>
                                  </template>
                                </td>
                            </tr>
<!--                            <tr>-->
<!--                                <td width="180px"><div class="cell">制造商:</div>-->
<!--                                </td>-->
<!--                                <td>-->
<!--                                  <template>-->
<!--                                    <el-radio v-model="factoryStatus" label="1">是</el-radio>-->
<!--                                    <el-radio v-model="factoryStatus" label="0">否</el-radio>-->
<!--                                  </template>-->
<!--                                </td>-->
<!--                            </tr>-->
                            <tr>
                                <td width="180px"><div class="cell">名字:</div>
                                </td><td><div class="cell">{{brandData.name}}</div></td>
                            </tr>
                            <tr>
                                <td width="180px"><div class="cell">数量:</div>
                                </td><td><div class="cell">{{brandData.productCount}}</div></td>
                            </tr>
<!--                            <tr>-->
<!--                                <td width="180px"><div class="cell">评价数:</div>-->
<!--                                </td><td><div class="cell">{{brandData.productCommentCount}}</div></td>-->
<!--                            </tr>-->
                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getBrandDetailsData } from "@/api/shop/brand";

    export default {
        name: "BrandDetails",
        data() {
            return {
               brandData:{},
               description:"",
               showStatus:0,
              factoryStatus:0
            };
        },
      beforeRouteLeave(to, from, next) {
        if (to.name === 'Brand') {
          to.meta.isUseCache = true;
        }
        next();
      },
        created() {
            var id = this.$route.params.id;
            this.openLoading();
            this.getList(id);
        },
        methods: {
            /** 查询服务器信息 */
            getList(id) {;
                getBrandDetailsData(id).then(response => {
                    this.brandData = response.data;
                    this.description = this.brandData.brandStory;
                    if (this.brandData.brandStory == 'null'){
                      this.description = '';
                    }
                    this.showStatus = this.brandData.showStatus;
                    this.factoryStatus = this.brandData.factoryStatus;
                    this.loading.close();
                });
            },
            getFilePath(data){
              return data?process.env.VUE_APP_BASE_API + data:null;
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
