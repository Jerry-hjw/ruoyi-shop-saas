<template>
  <div class="app-container">
    <el-row >
      <el-col :span="24" class="card-box">
        <el-card>
          <div slot="header">
            <span>参数详情</span>
          </div>
          <div class="el-table el-table--enable-row-hover el-table--medium">
            <table cellspacing="0" style="width: 100%;">
              <tr v-if="false">
                <td><div class="cell">参数主键:</div></td>
                <td><div class="cell">{{configData.id}}</div></td>
              </tr>
              <tr>
                <td width="180px"><div class="cell">参数名称:</div>
                </td><td><div class="cell">{{configData.configName}}</div></td>
              </tr>
              <tr>
                <td width="180px"><div class="cell">参数键名:</div>
                </td><td><div class="cell">{{configData.configKey}}</div></td>
              </tr>
              <tr>
                <td width="180px"><div class="cell">参数键值:</div>
                </td><td><div class="cell">{{configData.configValue}}</div></td>
              </tr>
              <tr>
                <td width="180px"><div class="cell">系统内置:</div>
                </td><td><div class="cell">{{configData.configType}}</div></td>
              </tr>
              <tr>
                <td width="180px"><div class="cell">备注:</div>
                </td><td><div class="cell">{{configData.remark}}</div></td>
              </tr>
              <tr>
                <td width="180px"><div class="cell">备注:</div>
                </td><td><div class="cell">{{configData.sysConfigTypeId}}</div></td>
              </tr>
              <tr>
                <td width="180px"><div class="cell">语言:</div>
                </td><td><div class="cell">{{configData.language}}</div></td>
              </tr>
            </table>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>


<script>
  import { getConfigDetailsData } from "@/api/system/config";

  export default {
    name: "ConfigDetails",
    data() {
      return {
        configData:{}
      };
    },

    beforeRouteLeave (to, from, next) {
      if (to.name === 'Config') {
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
      getList(id) {
        getConfigDetailsData(id).then(response => {
          this.configData = response.data;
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
