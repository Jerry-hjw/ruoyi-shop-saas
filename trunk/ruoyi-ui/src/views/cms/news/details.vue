<template>
    <div class="app-container">
        <el-row >
            <el-col :span="24" class="card-box">
                <el-card>
                    <div slot="header">
                        <span>{{$t('tablecol.cms_news_detail')}}</span>
                    </div>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" style="width: 100%;">
<!--                            <tr v-if="false">-->
<!--                                <td ><div class="cell">主鍵id:</div></td>-->
<!--                                <td><div class="cell">{{newsData.id}}</div></td>-->
<!--                            </tr>-->
                          <tr>
                            <td width="180px"><div class="cell">{{$t('tablecol.cms_news_titleZh')}}:</div>
                            </td><td><div class="cell">{{newsData.title}}</div></td>
                          </tr>
                          <tr>
                            <td><div class="cell">{{$t('tablecol.cms_news_titleEn')}}:</div>
                            </td><td><div class="cell">{{newsData.titleEn}}</div></td>
                          </tr>
                          <tr>
                            <td><div class="cell">{{$t('tablecol.cms_news_titlePt')}}:</div>
                            </td><td><div class="cell">{{newsData.titlePt}}</div></td>
                          </tr>
                          <tr>
                            <td><div class="cell">{{$t('tablecol.market_street_name')}}:</div>
                            </td><td><div class="cell">{{newsData.streetId}}</div></td>
                          </tr>
                          <tr>
                            <td><div class="cell">{{$t('tablecol.cms_news_contentZh')}}:</div>
                            </td><td><div class="cell">{{newsData.message}}</div></td>
                          </tr>
                          <tr>
                            <td><div class="cell">{{$t('tablecol.cms_news_contentEn')}}:</div>
                            </td><td><div class="cell">{{newsData.messageEn}}</div></td>
                          </tr>
                          <tr>
                            <td><div class="cell">{{$t('tablecol.cms_news_contentPt')}}:</div>
                            </td><td><div class="cell">{{newsData.messagePt}}</div></td>
                          </tr>
                            <tr>
                                <td><div class="cell">{{$t('tablecol.cms_news_status')}}:</div>
                                </td><td><div class="cell">{{newsData.status}}</div></td>
                            </tr>
                            <tr>
                                <td><div class="cell">{{$t('tablecol.cms_news_on')}}:</div>
                                </td><td><div class="cell">{{newsData.beginTime}}</div></td>
                            </tr>
                            <tr>
                                <td><div class="cell">{{$t('tablecol.cms_news_off')}}:</div>
                                </td><td><div class="cell">{{newsData.endTime}}</div></td>
                            </tr>
                          <tr>
                            <td><div class="cell">{{$t('tablecol.cms_news_updateTime')}}:</div>
                            </td><td><div class="cell">{{newsData.updateTime}}</div></td>
                          </tr>
                          <tr>
                            <td><div class="cell">{{$t('tablecol.cms_news_updateBy')}}:</div>
                            </td><td><div class="cell">{{newsData.updateBy}}</div></td>
                          </tr>


                        </table>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>


<script>
    import { getDetailsData } from "@/api/cms/news";

    export default {
        name: "NewsDetails",
        data() {
            return {
               newsData:{}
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
              getDetailsData(id).then(response => {
                    this.newsData = response.data;
                    this.loading.close();
                });
            },
            // 打开加载层
            openLoading() {
                this.loading = this.$loading({
                    lock: true,
                    text: this.$t('tablecol.common_load'),
                    spinner: "el-icon-loading",
                    background: "rgba(0, 0, 0, 0.7)"
                });
            }
        }
    };
</script>
