<template>
  <div class="search">
    <van-nav-bar
      title="标题"
      left-text=""
      right-text="搜索"
      left-arrow
      @click-left="back"
      @click-right="searchBtn"
    >
      <template #title>
        <van-search v-model="searchValue" placeholder="请输入搜索关键词"/>
      </template>
    </van-nav-bar>
    <div class="search_main">
      <template v-if="historyList.length>0">
        <h1 class="h1">
          历史记录
          <i class="del" @click="delHistory"></i>
        </h1>
        <ul class="search_ul">
          <li v-for="item in showHandleHistoryList" :key="item" @click="updateSearch(item)">{{ item }}</li>
        </ul>
        <!-- 展开  与 收起 -->
        <div class="control-row" v-if="this.historyList.length > 3">
            <div class="control-btn" @click="showAll = !showAll"><van-icon :name="`${showAll ? 'arrow-up' : 'arrow-down'}`" /></div>
        </div>
      </template>
      <h1 class="h1">热门搜索</h1>
      <ul class="search_ul">
        <li v-for="item in hotList" :key="item" @click="updateSearch(item)">{{ item }}</li>
      </ul>
      

    </div>
  </div>
</template>

<script>
import {getCurrency} from "@/api/api";
import {getHotKeyword} from "@/api/shop/search"

export default {
  name: 'Search',
  mixins: [],
  components: {},
  props: {},
  data() {
    return {
      searchValue: null,
      hotList: [],
      historyList: [],
      memberId: null,
      showAll: false
    }
  },
  computed: {
    showHandleHistoryList() {
      if(this.showAll == false) {  //目前为收起状态
        let showList = [];
        if(this.historyList.length > 3) {
          // 长度大于3， 进行截取
          for(let i = 0; i < 3; i++) {
            showList.push(this.historyList[i])
          }
        }else{
          // 长度小于或等于3， 无需截取
            showList = this.historyList
        }
        return showList
      }
      else{  //目前为 展开状态
        return this.historyList
      }
    }
  },

  watch: {},

  beforeRouteLeave (to, from, next) {
    if (to.name === 'searchResult') {
      to.meta.isUseCache = false;
    }
    if (to.name === 'index') {
      to.meta.isUseCache = true;
    }
    next();
  },

  created() {
    this.initKeywords();
  },

  mounted() {
  },

  destroyed() {
  },

  methods: {
     getCurrencyType(){
        return getCurrency();
      },
    back() {
      if(this.$store.getters.getFirstEntry){
        this.$router.push({name: 'index'})
        return
      }
      this.$router.back()
    },
    updateSearch(val) {
      this.searchValue = val
    },
    searchBtn() {
      if (this.searchValue) {
        this.searchValue = this.searchValue.trim();
        if (!this.historyList.includes(this.searchValue)) {
          this.historyList.push(this.searchValue)
        }
        if (this.memberId && this.memberId != null) {
          localStorage.setItem('searchHistory' + this.memberId, this.historyList);
        } else {
          localStorage.setItem('searchHistory', this.historyList);
        }
      }
      // this.go('/searchResult?type=4&search=' + this.searchValue)
      this.$router.push({
        name: 'searchResult',
        params: {
          searchValue: this.searchValue,
          isAllSearch: true
        }
      });
      // this.$router.push({path: '/searchResult/true/' + this.searchValue});
    },
    delHistory() {
      if (this.memberId && this.memberId != null) {
        localStorage.removeItem('searchHistory' + this.memberId);
      } else {
        localStorage.removeItem('searchHistory');
      }
      this.historyList = []
    },
    initKeywords() {
      getHotKeyword().then(response => {
        this.hotList = response.body.keywords;
        this.memberId = response.body.member_id;
        console.log("this.memberId:", this.memberId)
        this.initHistory();
      });
    },
    initHistory() {
      var historyList = localStorage.getItem('searchHistory')
      console.log("sad", this.memberId);
      if (this.memberId && this.memberId != null) {
        historyList = localStorage.getItem('searchHistory' + this.memberId);
      }
      if (historyList) {
        this.historyList = historyList.split(',')
      }
    }

  },
};
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
@import url("~@/mytheme");

.search {
  min-height: 100vh;
  background: #fff;
}

.van-nav-bar {
  background: #fff;

  /deep/ .van-icon {
    color: #333;
  }

  /deep/ .van-nav-bar__text {
    color: #333;
  }

  /deep/ .van-nav-bar__title {
    max-width: calc(100% - 110px);
    width: 100%;
  }

  /deep/ .van-search {
    padding: 0;
    border: 1px solid @red-color;
    border-radius: 20px;
    overflow: hidden;

    .van-cell {
      padding: 3px 8px 3px 0px;
    }

    /deep/ .van-icon {
      color: @red-color;
      font-size: 20px;
    }
  }

  /deep/ .van-field__control {
    color: @red-color;
    font-size: 12px
  }

}

.search_main {
  padding: 15px;

  /deep/.control-row {
    display: flex;
    justify-content: center;
    align-items: center;
    width: 100%;
    position: relative;
    margin-bottom: 10px;

    .control-btn {
      position: absolute;
      width: 40px;
      height: 40px;
      border-radius: 50%;
      display: flex;
      justify-content: center;
      align-items: center;
      background-color: rgb(248,248,248);

      .van-icon {
        font-size: 20px;
        color: #ccc;
      }
    }
  }
}

.search_main .h1 {
  font-size: 14px;
  color: #333;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;

  .del {
    width: 20px;
    height: 20px;
    display: inline-block;
    background-image: url('~@/assets/icon/icon_del.png');
    background-size: 80% auto;
    background-position: center center;
    background-repeat: no-repeat;
  }
}

.search_ul {
  margin-bottom: 20px
}

.search_ul li {
  display: inline-block;
  color: #333;
  background: #f5f5f5;
  padding: 5px 15px;
  border-radius: 5px;
  margin-bottom: 7px;
  font-size: 14px;
  margin-right: 5px
}

</style>

