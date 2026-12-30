<template>
  <div class="brand-main" :class="[{'brand-small': size},'brand-main']">
    <template>
      <div
        class="brand-list"
        v-for="item in data.slice(0,number)"
        :key="item.id"
      >
        <div class="brand-img">
          <el-image :src="item.logo | getImg" fit="contain">
            <div slot="error" class="image-slot">
              <img src="~@/assets/icons/noPicture.png" alt="" >
            </div>
          </el-image>
          <p class="p1">{{item.name}}</p>
          <p class="p2"><span class="span">{{item.product_count}}</span>款商品</p>
          <div class="zm">
            <div class="btn" @click="go('/brand/'+item.id)">进入品牌</div>
            <!-- <div class="brand-in" @click="go('/brand/'+item.id)">进入品牌</div> -->
          </div>
          
        </div>
      </div>
    </template>
  </div>
</template>

<script>

export default {
  name: 'brandList',
  props: ['data', 'number', 'size'],
  components: {
  },
  computed: {
  },
  data() {
    return {
    }
  },
  async mounted() {
  },
  methods: {
    go(page) {
      this.$router.push(page);
    },
  },

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.brand-main {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  grid-row-gap: 10px;
  grid-column-gap: 10px;
  margin-bottom: 10px;
}

.brand-list {
  position: relative;
  overflow: hidden;
  .brand-img {
    background: #fff;
    padding: 30px 0;
    padding-bottom: 15px;
    text-align: center;
    position: relative;
    .p1{
      color: #333;
      margin-bottom: 5px;
      overflow: hidden;
      text-overflow:ellipsis;
      white-space: nowrap;
    }
    .p2{
      color: #666;
      font-size: 12px;
      span{
        color: $redColor;
      }
    }
    .zm{
      background: rgba($color: #000000, $alpha: 0.5);
      position: absolute;
      left: 0;
      top: 0;
      width: 100%;
      height: 100%;
      opacity: 0;
      transition: all .15s linear;
      .btn{
        position: absolute;
        bottom: 30px;
        left: 50%;
        transform: translateX(-50%);
        height: 25px;
        line-height: 25px;
        text-align: center;
        color: #fff;
        padding: 0 10px;
        border-radius: 20px;
        background: #f7575e;
        cursor: pointer;
      }
    }
  }
  .brand-img:hover{
    .zm{
      opacity: 1;
    }
  }
  
  img {
    width: 120px;
    height: 120px;
    object-fit: contain;
  }
  .el-image{
    width: 120px;
    height: 120px;
  }
  
}
.brand-small{
  .brand-img{
    padding: 5px 30px;
  }
  img{
    width: 120px;
    height: 100px;
  }
}
</style>
