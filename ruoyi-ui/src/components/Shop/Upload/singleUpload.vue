<template> 
  <div>
    <el-upload
      :action=minioUploadUrl
      list-type="picture"
      :multiple="false"
      :file-list="fileList"
      :before-upload="beforeUpload"
      :on-remove="handleRemove"
      :on-success="handleUploadSuccess"
      :limit="1"
      :on-preview="handlePreview"
      :headers="headers"
      :on-exceed="checkFileNum"
    >
      <el-button size="small" type="primary">点击上传</el-button>
      <div slot="tip" class="el-upload__tip">只能上传jpg/png文件，且不超过{{fileMaxSize}}MB</div>
    </el-upload>
    <el-dialog :visible.sync="dialogVisible">
      <img width="100%" :src="dialogImageUrl" alt="">
    </el-dialog>
  </div>
</template>
<script>
  // import {policy} from '@/api/oss'

  import store from "@/store";
  import {getToken} from "@/utils/auth";
  import {getSysConfigByConfigKey} from "@/api/system/config";

  export default {
    name: 'singleUpload',
    props: {
      value: String
    },
    computed: {
      imageUrl() {
        return this.value;
      },
      imageName() {
        if (this.value != null && this.value !== '') {
          return this.value.substr(this.value.lastIndexOf("/") + 1);
        } else {
          return null;
        }
      },
      fileList() {
        let fileList=[];
        if(this.imageUrl){
          fileList = [{
            name: this.imageName,
            url: this.imageUrl
          }]
        }
        return fileList
      },
      showFileList: {
        get: function () {
          return this.value !== null && this.value !== ''&& this.value!==undefined;
        },
        set: function (newValue) {
        }
      }
    },
    data() {
      return {
        dataObj: {
          policy: '',
          signature: '',
          key: '',
          ossaccessKeyId: '',
          dir: '',
          host: '',
          // callback:'',
        },
        dialogVisible: false,
        useOss:true, //使用oss->true;使用MinIO->false
        ossUploadUrl:'http://__REDACTED_HOST__',
        minioUploadUrl:process.env.VUE_APP_BASE_API +'/shop/upload/img',
        headers: { Authorization: "Bearer " + getToken() },
        fileMaxSize:"1",
        dialogImageUrl:null
      };
    },
    created() {
      this.getSysConfigByConfigKey({"configType":"file.config","configKey":"file.max.size"});
    },
    methods: {
      emitInput(val) {
        this.$emit('input', val)
      },
      handleRemove(file, fileList) {
        this.emitInput('');
      },
      handlePreview(file) {
        this.dialogVisible = true;
        this.dialogImageUrl=file.url;
      },
      beforeUpload(file) {
        let _self = this;
        // this.openLoading();
        console.log(file)
        var fileMaxSize = parseFloat(this.fileMaxSize);
        console.log("filesize:",this.fileMaxSize)
        if (file.type.indexOf("image/") == -1) {
          this.msgError(this.$t('tablecol.cms_posterNews_uploadError'));
          return false;
        }else if(file.size > fileMaxSize * 1024 * 1024){
          this.msgError(this.$t('tablecol.cms_posterNews_uploadTip')+fileMaxSize.toString() + "M");
          return false;
        }
        // this.loadingImg.close();
        // if(!this.useOss){
        //   //不使用oss不需要获取策略
        //   return true;
        // }
        return true;
        // return new Promise((resolve, reject) => {
        //   policy().then(response => {
        //     _self.dataObj.policy = response.data.policy;
        //     _self.dataObj.signature = response.data.signature;
        //     _self.dataObj.ossaccessKeyId = response.data.accessKeyId;
        //     _self.dataObj.key = __REDACTED_SECRET__ + '/${filename}';
        //     _self.dataObj.dir = response.data.dir;
        //     _self.dataObj.host = response.data.host;
        //     // _self.dataObj.callback = response.data.callback;
        //     resolve(true)
        //   }).catch(err => {
        //     console.log(err)
        //     reject(false)
        //   })
        // })
      },
      handleUploadSuccess(res, file) {
        this.showFileList = true;
        this.fileList.pop();
        let url = process.env.VUE_APP_BASE_API + res.msg;
        // }
        this.fileList.push({name: file.name, url: url});
        this.emitInput(this.fileList[0].url);
      },
      getSysConfigByConfigKey(query){
        getSysConfigByConfigKey(query).then(response => {
            if(response.msg != ""){
              console.log(response.msg)
              this.fileMaxSize = response.msg
            }
          }
        );
      },
      checkFileNum(){
        this.msgError("只能添加一张图片");
      }
    }
  }
</script>
<style scoped>

</style>


