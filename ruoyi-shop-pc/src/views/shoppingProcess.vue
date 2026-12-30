<template>
  <div class="layout shoppingProcess">
    <div class="shoppingProcess_top">
      <span @click="go('/index')">首页</span> > <span class="span1">购物流程</span>
    </div>
    <div class="shoppingProcess_main">
      <div class="left">
        <el-tree class="shoppingProcess_tree" ref="my-tree" node-key="id" :data="data" @node-click="handleNodeClick" :props="defaultProps" :default-expand-all="true" ></el-tree>
      </div>
      <div class="right">
        <h1 class="h1">
          {{title}}
        </h1>
        <div class="content" v-html="content"> 
          
        </div>
      </div>
    </div>
    
  </div>
</template>

<script>
import {getInfo} from "@/api/shop/login"
import { mapState, mapActions, store } from "vuex";
export default {
  name: 'shoppingProcess',
  props: [],
  components: {
  },
  computed: {
  },
  data() {
    return {
      data: [
        {
          label: '关于我们',
          children: [
            {label: '关于酒微仓',id: 'contact.us.content'}
          ]
        },
        {
          label: '相关协议',
          children: [
            {label: '服务协议及隐私政策',id: 'privacy.policy.content',},
            {label: '会员章程协议',id: 'usage.rules.content',},
            {label: '平台分销协议',id: 'distributor.rules.content',},
            {label: '免责声明',id: 'disclaimer',}
          ]
        }, 
        {
          label: '帮助信息',
          children: [
            {label: '购物帮助',id: 'shopping.help'},
            {label: '支付方式',id: 'pay.type'},
            {label: '存仓与提货',id: 'warehousing.and.delivery'},
            {label: '会员专区',id: 'members.only'},
          ]
        }
      ],
      defaultProps: {
        children: 'children',
        label: 'label'
      },
      contentType:'',
      title:'',
      content:'',
      xixi:null
    }
  },
  watch:{
    $route(to,from){
      this.getContentType()
      this.init()
    }
  },
  async mounted() {
    this.getContentType()
    this.init()
  },
  methods: {
    ...mapActions([
      "loadingOpen",
      "loadingStop",
      "loadingHide",
    ]),
    back () {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page);
    },
    handleNodeClick(data) {
      if(data.id){
        this.go('/shoppingProcess?contentType='+data.id)
      }
    },
    getContentType(){
      this.contentType = this.$route.query.contentType;
      this.$refs["my-tree"].setCurrentKey(this.contentType);
    },
    async init(){
      this.getInfo()
      
    },
    async getInfo(){
      this.loadingOpen();
      const params = {
        content_type:this.contentType
      };
      var response = await getInfo(params)
      this.loadingStop();
      if (response.head.code == '00') {
        var title = response.body.title
        for(let i of this.data){
          for(let item of i.children){
            if(item.id == title){
              this.title = item.label
            }
          }
        }
        this.content = response.body.content;
      }
    },

    
  },
  
}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.shoppingProcess::v-deep{
  padding: 20px 0 40px;
  .shoppingProcess_top{
    font-size: 15px;
    color: #999;
    letter-spacing: .5px;
    margin-bottom: 15px;
    span{
      cursor: pointer;
    }
    .span1{
      color: $redColor;
      display: inline-block;
    }
  }
  .shoppingProcess_main{
    display: flex;
    justify-content: space-between;
    .left{
      width: 240px;
      background: #fff;
      border-radius: 10px;
      padding:20px 15px;
      .shoppingProcess_tree{
        > .el-tree-node{
          margin-bottom: 20px;
        }
        .el-tree-node__content{
          height: 30px;
        }
        .el-tree-node__label{
          font-size: 16px;
          color: #000;
        }
        .el-tree-node__children{
          .el-tree-node__label{
            font-size: 14px;
            color: #222;
          }
        }
        .is-focusable{
          .is-current{
            .el-tree-node__content{
              background: #F5F7FA;
              .el-tree-node__label{
                color: $redColor;
              }
            } 
          }
        }
      }
    }
    .right{
      flex:1;
      margin-left: 20px;
      background: #fff;
      border-radius: 10px;
      padding:30px;
      .h1{
        font-size: 22px;
        color: #000;

      }
      .content{
        padding: 20px;
        p{
          margin-bottom: 25px;
          font-size: 14px;
          color: #333;
          line-height: 25px;
        }
      }
    }
  }
}

</style>
