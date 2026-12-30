<template>
  <div class="app-container">
    <el-row>
      <el-col :span="24" class="card-box">
        <el-card>
          <div slot="header">
            <span>Article详情</span>
          </div>
          <div class="el-table el-table--enable-row-hover el-table--medium">
            <table cellspacing="0" style="width: 100%;">
              <tr v-if="false">
                <td>
                  <div class="cell">主键id:</div>
                </td>
                <td>
                  <div class="cell">{{articleData.id}}</div>
                </td>
              </tr>
              <tr>
                <td width="180px">
                  <div class="cell">状态:</div>
                </td>
                <td>
                  <div class="cell">{{articleData.status}}</div>
                </td>
              </tr>
              <tr>
                <td width="180px">
                  <div class="cell">类型:</div>
                </td>
                <td>
                  <div class="cell">{{articleData.type}}</div>
                </td>
              </tr>
              <tr>
                <td width="180px">
                  <div class="cell">文章分类id:</div>
                </td>
                <td>
                  <div class="cell">{{articleData.articleCategoryId}}</div>
                </td>
              </tr>
              <tr>
                <td width="180px">
                  <div class="cell">标题:</div>
                </td>
                <td>
                  <div class="cell">{{articleData.title}}</div>
                </td>
              </tr>
              <tr>
                <td width="180px">
                  <div class="cell">标题:</div>
                </td>
                <td>
                  <div class="cell">{{articleData.titleEn}}</div>
                </td>
              </tr>
              <tr>
                <td width="180px">
                  <div class="cell">内容:</div>
                </td>
                <td>
                  <div class="cell">{{articleData.content}}</div>
                </td>
              </tr>
              <tr>
                <td width="180px">
                  <div class="cell">内容:</div>
                </td>
                <td>
                  <div class="cell">{{articleData.contentEn}}</div>
                </td>
              </tr>
            </table>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>


<script>
  import {getArticleDetailsData} from "@/api/cms/article";

  export default {
    name: "ArticleDetails",
    data() {
      return {
        articleData: {}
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
        getArticleDetailsData(id).then(response => {
          this.articleData = response.data;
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
