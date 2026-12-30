<template>
  <div class="app-container">
    <el-row>
      <el-col :span="24" class="card-box">
        <el-card>
          <div slot="header">
            <span>Attribute详情</span>
          </div>
          <div class="el-table el-table--enable-row-hover el-table--medium">
            <table cellspacing="0" style="width: 100%;">
              <tr v-if="false">
                <td>
                  <div class="cell">主键id:</div>
                </td>
                <td>
                  <div class="cell">{{attributeData.id}}</div>
                </td>
              </tr>
              <tr>
                <td width="180px">
                  <div class="cell">状态:</div>
                </td>
                <td>
                  <div class="cell">{{attributeData.status}}</div>
                </td>
              </tr>
              <tr>
                <td width="180px">
                  <div class="cell">查询分类属性名:</div>
                </td>
                <td>
                  <div class="cell">{{attributeData.name}}</div>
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
  import {getAttributeDetailsData} from "@/api/shop/searchCategoryAttribute";

  export default {
    name: "AttributeDetails",
    data() {
      return {
        attributeData: {}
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
