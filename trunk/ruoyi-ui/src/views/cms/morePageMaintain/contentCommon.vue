<template>
  <div class="app-container">
    <div v-if="isShowGlobalization === '1'">
      <el-radio-group v-model="currLanguage" size="medium" @change="changeLanguage()">
        <el-radio v-for="(item, index) in languageOptions" :key="index" :label="item.code"
                  :disabled="item.disabled">{{item.name}}
        </el-radio>
      </el-radio-group>
    </div>
    <div>
      <!--      <el-row>-->
      <!--        <el-col :span="24">-->
      <!--          <p v-html="showContent" class="w-e-text hideOverflow"></p>-->
      <!--        </el-col>-->
      <!--      </el-row>-->
      <el-row>
        <el-col :span="24">
          <editor-bar :showContent="showContent" @change="contentChange"/>
        </el-col>
      </el-row>
      <el-row>
        <el-col><br></el-col>
      </el-row>
      <el-row>
        <el-col>
          <el-button type="primary" @click="submitForm" v-preventReClick>{{$t('tablecol.common_sure')}}</el-button>
          <el-button type="primary" @click="showContentDialog" v-preventReClick>预览</el-button>
        </el-col>
      </el-row>
    </div>

    <!-- 文章内容预览 -->
    <el-dialog
      title=""
      :visible.sync="dialogVisible"
      :fullscreen="true"
    >
      <p v-html="showContent" class="w-e-text hideOverflow"/>
    </el-dialog>
  </div>
</template>

<script>
import {commitPage, getPage} from '@/api/cms/morePageMaintain'
import EditorBar from '../../components/richEditor/wangEditor'
import { getConfigKey } from "@/api/system/config";
import { ContentEnum } from "@/enums/cms/contentEnum";

export default {
  components: {EditorBar},
  name: 'ContentCommon',
  data() {
    return {
      isClear: false,
      showContent: '',
      rules: {
        language: [{
          required: true,
          message: this.$t('tablecol.common_choiceLanguage'),
          trigger: 'change'
        }],
      },
      languageOptions: [],
      currLanguage: '',
      isShowGlobalization:'0',
      dialogVisible: false,
      contentObj:null
    }
  },
  created() {
    this.$router.push({path:"/cms/cms/morePageMaintain/contentCommonDetail",query:{type:this.$route.query.type}})
    console.log(this.$router);
    // this.initEnum();
    // getConfigKey("is.show.globalization").then(response => {
    //   this.isShowGlobalization = response.msg;
    // });
    // this.initPage();
  },
  methods: {
    initEnum(){
      var type = this.$route.query.type;
      for(var i = 0 ;i<ContentEnum.length;i++){
        if(type == ContentEnum[i].code){
          this.contentObj = ContentEnum[i];
        }
      }
    },
    // 接收子組件同步的內容
    contentChange(val) {
      this.showContent = val
    },
    showContentDialog() {
      this.dialogVisible = true;
    },
    changeLanguage() {
      this.initPage();
    },
    // 提交按钮
    submitForm: function () {
      this.loading = true;
      let params = {
        configValue : this.showContent,
        language : this.currLanguage
      };
      commitPage(params, this.contentObj.key).then(response => {
        if (response.code === 200) {
          this.msgSuccess(this.$t('tablecol.common_editSuc'));
          this.loading = false
        }
      })
    },
    // 初始化頁面
    initPage: function () {
      this.loading = true;
      getPage(this.currLanguage, this.contentObj.key).then(response => {
        this.showContent = response.data.htmlContent;
        this.languageOptions = response.data.languageMapList;
        this.currLanguage = response.data.currLanguage;
      })
    }
  }
}
</script>

<style scoped>
.hideOverflow {
  overflow-y: hidden;
}
</style>
