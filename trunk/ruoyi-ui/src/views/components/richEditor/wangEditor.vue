<template lang="html">
  <div class="editor">
    <div ref="toolbar" class="toolbar"></div>
    <div ref="editor" class="text"></div>
  </div>
</template>

<script>
  // 引用
  import E from 'wangeditor'  // 使用 npm 安裝後可以這樣引用
  import { getToken } from '@/utils/auth'

  export default {
    name: 'editoritem',
    data() {
      return {
        // uploadPath,
        editor: null,
        editContent: ''
      }
    },
    model: {
      event: 'change'  // 可通過  this.$emit('change', '內容') 將'內容'傳給父類
    },
    props: {
      // 接收父組件 :showContent 傳送的值
      showContent: {
        type: String,
        default: ''
      }
    },
    watch: {
      // 此處監聽了父組件中 showContent 的值（:showContent="showContent"）
      // 實際作用就是在 rich editor 里回顯數據庫中的內容
      showContent: function(value) { // value 為父組件中 :showContent="showContent" 雙引號內的值
        if (value !== this.editor.txt.html()) {
          this.editor.txt.html(value)
        }
      }
    },
    mounted() {
      this.initEditor();
      console.log('Bearer ' + getToken())
    },
    methods: {
      initEditor() {
        let $that = this;

        $that.editor = new E($that.$refs.toolbar, $that.$refs.editor);
        $that.editor.customConfig.uploadImgShowBase64 = false;                                      // 關閉 base 64 存储图片
        $that.editor.customConfig.showLinkImg = false;                                              // 关闭网络路径图片方式
        $that.editor.customConfig.uploadImgServer = process.env.VUE_APP_BASE_API + '/cms/morePageMaintain/uploadImg';  // 配置服务器端地址（後端方法路徑）
        $that.editor.customConfig.uploadFileName = 'imgFile';                                       // 后端接受上传文件的参数名 formdata.append(imgFile, file)
        $that.editor.customConfig.uploadImgMaxSize = 2 * 1024 * 1024;                               // 将图片大小限制为 2M( 2 * 1024 * 1024)
        $that.editor.customConfig.uploadImgMaxLength = 6;                                           // 限制一次最多上传 3 张图片
        $that.editor.customConfig.uploadImgTimeout = 3 * 60 * 1000;                                 // 设置超时时间
        $that.editor.customConfig.debug = false;                                                    // debug模式（開啟了 error只會在 console裡出現，不會彈框）
        // 自定义 header
        $that.editor.customConfig.uploadImgHeaders = {
          'Authorization': 'Bearer ' + getToken()  // 必須設置 token
        };

        // 配置菜单
        $that.editor.customConfig.menus = [
          'head',           // 标题
          'bold',           // 粗体
          'fontSize',       // 字号
          'fontName',       // 字体
          'italic',         // 斜体
          'underline',      // 下划线
          'strikeThrough',  // 刪除线
          'foreColor',      // 文字颜色
          'backColor',      // 背景颜色
          // 'link',           // 插入链接
          'list',           // 列表
          'justify',        // 对齐方式
          // 'quote',          // 引用
          // 'emoticon',       // 表情
          'image',          // 插入图片
          'table',          // 表格
          // 'video',          // 插入视频
          // 'code',           // 插入代码
          'undo',           // 撤销
          'redo'           // 重复
          // 'fullscreen'      // 全屏
        ];

        $that.editor.customConfig.uploadImgHooks = {
          fail: (xhr, editor, result) => {
            console.log('fail ------------------------------ BEGIN');
            // 插入图片失败回调
            console.log('fail ------------------------------ END')
          },
          success: (xhr, editor, result) => {
            console.log('success ------------------------------ BEGIN');
            // 图片上传成功回调
            console.log('success ------------------------------ END')
          },
          timeout: (xhr, editor) => {
            console.log('timeout ------------------------------ BEGIN');
            // 网络超时的回调
            console.log('timeout ------------------------------ END')
          },
          error: (xhr, editor) => {
            console.log('error ------------------------------ BEGIN');
            // 图片上传错误的回调
            console.log('error ------------------------------ END')
          },
          customInsert: (insertImg, result, editor) => {
            console.log('customInsert ------------------------------ BEGIN');
            console.log(result);
            // 循环插入图片
            for (let i = 0; i < result.data.length; i++) {
              let url = process.env.VUE_APP_BASE_API + result.data[i]; // 圖片路徑
              let num = i + 1;
              console.log('第' + num + '張圖片url：' + url);
              insertImg(url)
            }
            console.log('customInsert ------------------------------ END')
          }
        };
        $that.editor.customConfig.onchange = (html) => {
          $that.editContent = html; // 绑定当前逐渐地值
          $that.$emit('change', $that.editContent)  // 将内容同步到父组件中
        };

        // 自定義提示效果
        $that.editor.customConfig.customAlert = function (info) {
          // info 是需要提示的内容
          $that.msgError(info);
        };

        $that.editor.customConfig.height = 500;

        // 创建富文本编辑器
        $that.editor.create()
      }
    }
  }
</script>

<style scoped lang="css">
  .editor {
    width: 100%;
    margin: 0 auto;
    position: relative;
    z-index: 0;
  }

  .toolbar {
    border: 1px solid #ccc;
  }

  .text {
    border: 1px solid #ccc;
    min-height: 500px;
  }

  .w-e-text-container {
    height: 750px !important;
  }
</style>
