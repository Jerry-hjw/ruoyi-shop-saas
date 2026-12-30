<template> 
  <div>
    <el-upload
      :action=minioUploadUrl
      list-type="picture-card"
      :file-list="imgList"
      :before-upload="beforeUpload"
      :on-remove="handleRemove"
      :on-success="handleUploadSuccess"
      :on-preview="handlePreview"
      :limit="maxCount"
      :on-exceed="handleExceed"
      :headers="headers"
    >
      <i class="el-icon-plus"></i>
      <div slot="file" slot-scope="{file}" class="file">
        <img
          class="el-upload-list__item-thumbnail"
          :src="file.url" alt=""
        >
        <span class="el-upload-list__item-actions">
          <span
            v-show="file.index != 0"
            class="el-upload-list__item-delete"
            @click="up(file.index)"
          >
            <i class="el-icon-back"></i>
          </span>
          <span
            v-show="file.index < (imgList.length - 1)"
            class="el-upload-list__item-delete"
            @click="down(file.index)"
          >
            <i class="el-icon-right"></i>
          </span>
          <span
            class="el-upload-list__item-preview"
            @click="handlePreview(file)"
          >
            <i class="el-icon-zoom-in"></i>
          </span>

          <span
            class="el-upload-list__item-delete"
            @click="handleRemove(file,fileList,file.index)"
          >
            <i class="el-icon-delete"></i>
          </span>
        </span>
      </div>
      <div slot="tip" class="el-upload__tip">建议尺寸 800 x 800</div>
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
  import Compressor from "compressorjs";

  export default {
    name: 'multiUpload',
    props: {
      //图片属性数组
      value: Array,
      //最大上传图片数量
      maxCount:{
        type:Number,
        default:3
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
          host: ''
        },
        dialogVisible: false,
        dialogImageUrl:null,
        useOss:true, //使用oss->true;使用MinIO->false
        ossUploadUrl:'http://__REDACTED_HOST__',
        minioUploadUrl:process.env.VUE_APP_BASE_API +'/shop/upload/img',
        headers: { Authorization: "Bearer " + getToken() },
        fileMaxSize:"1",
        fileNameMaxLength:100,
        compressRadio: "0.6",
        imgList:[]
      };
    },
    watch:{
      value(val){
        this.getImgList()
      }
    },
    computed: {
      fileList() {
        let fileList=[];
        for(let i=0;i<this.value.length;i++){
          fileList.push({url:this.value[i]});
        }
        return fileList;
      }
    },
    created() {
      this.getSysConfigByConfigKey({"configType":"file.config","configKey":"file.max.size"});
      // this.getSysConfigByConfigKey({"configType":"file.config","configKey":"file.compress.radio"});
      getSysConfigByConfigKey({"configType":"file.config","configKey":"file.compress.radio"}).then(response => {
        this.compressRadio = response.msg;
      })
      getSysConfigByConfigKey({"configType":"shop.product.config","configKey":"product.img.max.count"}).then(response => {
        this.maxCount = parseInt(response.msg);
      })
      getSysConfigByConfigKey({"configType":"file.config","configKey":"file.name.max.length"}).then(response => {
        this.fileNameMaxLength = parseInt(response.msg);
      })
      this.getImgList()
    },
    methods: {
      dataURItoBlob(dataURI, type) {
        var binary = atob(dataURI.split(",")[1]);
        var array = [];
        for (var i = 0; i < binary.length; i++) {
          array.push(binary.charCodeAt(i));
        }
        return new Blob([new Uint8Array(array)], { type: type });
      },
      emitInput(fileList) {
        let value=[];
        for(let i=0;i<this.imgList.length;i++){
          value.push(this.imgList[i].url);
        }
        this.$emit('input', value)
        console.log("fileList:::::",this.fileList)
      },
      handleRemove(file, fileList,index) {
		    index = Number(index)
        this.imgList.splice(index, 1)
        this.emitInput(fileList);
      },
      handlePreview(file) {
        this.dialogVisible = true;
        this.dialogImageUrl=file.url;
      },
      beforeUpload(file) {
        let _self = this;
        console.log(file)
        var fileMaxSize = parseFloat(this.fileMaxSize);
        const compressRadio = parseFloat(this.compressRadio);
        console.log("filesize:",this.fileMaxSize)
        console.log("compressRadio:",compressRadio)
        if (file.type.indexOf("image/") == -1) {
          this.msgError(this.$t('tablecol.cms_posterNews_uploadError'));
          return false;
        }else if(file.size > fileMaxSize * 1024 * 1024){
          this.msgError(this.$t('tablecol.cms_posterNews_uploadTip')+fileMaxSize.toString() + "M");
          return false;
        }
        if(file.name.length > this.fileNameMaxLength){
          this.msgError("上传文件名字不能超出" + this.fileNameMaxLength + "个字");
          return false;
        }
        // if(!this.useOss){
        //   //不使用oss不需要获取策略
        //   return true;
        // }


        //压缩图片
        // const _this = this;
        // console.log("file:" + file.size)
        // return new Promise((resolve) => {
        //   const reader = new FileReader();
        //   const image = new Image();
        //   image.onload = (imageEvent) => {
        //     const canvas = document.createElement("canvas");
        //     const context = canvas.getContext("2d");
        //     const width = image.width * 0.5; //宽缩一半
        //     const height = image.height * 0.5;//高缩一半
        //     canvas.width = width;
        //     canvas.height = height;
        //     context.clearRect(0, 0, width, height);
        //     context.drawImage(image, 0, 0, width, height);
        //     const dataUrl = canvas.toDataURL(file.type);
        //     const blobData = _this.dataURItoBlob(dataUrl, file.type);
        //     resolve(blobData);
        //   };
        //   reader.onload = (e) => {
        //     image.src = e.target.result;
        //   };
        //
        //   reader.readAsDataURL(file);
        // });
        return new Promise((resolve,reject) => {
          new Compressor(file,{
            quality: compressRadio,success(f) {
              file = f;
              resolve(file);
            }
          })
        })


        // return new Promise((resolve, reject) => {
        //   policy().then(response => {
        //     _self.dataObj.policy = response.data.policy;
        //     _self.dataObj.signature = response.data.signature;
        //     _self.dataObj.ossaccessKeyId = response.data.accessKeyId;
        //     _self.dataObj.key = __REDACTED_SECRET__ + '/${filename}';
        //     _self.dataObj.dir = response.data.dir;
        //     _self.dataObj.host = response.data.host;
        //     resolve(true)
        //   }).catch(err => {
        //     console.log(err)
        //     reject(false)
        //   })
        // })
      },
      handleUploadSuccess(res, file) {
        let url = process.env.VUE_APP_BASE_API + res.msg;
        // this.fileList.push({name: file.name,url:url});
        this.imgList.push({name: file.name,url:url});
        this.emitInput(this.fileList);
      },
      handleExceed(files, fileList) {
        this.$message({
          message: '最多只能上传'+this.maxCount+'张图片',
          type: 'warning',
          duration:1000
        });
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
      getImgList(){
        let fileList=[];
        for(let i=0;i<this.value.length;i++){
          fileList.push({url:this.value[i],index:i});
        }
        this.imgList = fileList
      },
      updateImgList(){
        for(let i in this.imgList){
          this.imgList[i].index = i
        }
      },
      up(index){
        index = Number(index)
        if(index === 0) {
          return
        }
        this.imgList.splice(index - 1, 0, (this.imgList[index]))
        this.imgList.splice(index + 1, 1)
        this.updateImgList()
        this.emitInput()
      },
      down(index) {
        index = Number(index)
        if (index === (this.imgList.length-1)) {
          return
        }
        this.imgList.splice(index + 2, 0, (this.imgList[index]))
        this.imgList.splice(index, 1)
        this.updateImgList()
        this.emitInput()
      }
    }
  }
</script>
<style scoped lang="scss">
  .file{
    width: 100%;
    height: 100%;
    img{
      object-fit: contain;
    }
  }
  ::v-deep .focusing{
    opacity: 0;
  }
  ::v-deep .el-upload-list__item{
    transition:none
  }
</style>


