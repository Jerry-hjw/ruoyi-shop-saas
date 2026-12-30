<template>
  <div class="navbar">
    <span
      class="breadcrumb-container hamburger-container"
      style="font-size: 30px"
      ><i class="el-icon-back" @click="goBack"></i
    ></span>
    <hamburger
      id="hamburger-container"
      :is-active="sidebar.opened"
      class="hamburger-container"
      @toggleClick="toggleSideBar"
    />
    <breadcrumb id="breadcrumb-container" class="breadcrumb-container" />

    <div class="right-menu">
      <template v-if="device !== 'mobile'">
        <!-- <search id="header-search" class="right-menu-item" /> -->
        <!--
        <el-tooltip :content="$t('tablecol.common_sourceCode')" effect="dark" placement="bottom">
          <ruo-yi-git id="ruoyi-git" class="right-menu-item hover-effect" />
        </el-tooltip>
        -->
        <!--
        <el-tooltip :content="$t('tablecol.common_documentAddress')" effect="dark" placement="bottom">
          <ruo-yi-doc id="ruoyi-doc" class="right-menu-item hover-effect" />
        </el-tooltip>
        -->
        <!--        <screenfull id="screenfull" class="right-menu-item hover-effect" />-->

        <!--        <el-tooltip :content="$t('tablecol.common_layoutSize')" effect="dark" placement="bottom">-->
        <!--          <size-select id="size-select" class="right-menu-item hover-effect" />-->
        <!--        </el-tooltip>-->

        <el-dropdown
          class="avatar-container right-menu-item hover-effect"
          trigger="click"
          v-if="isShowGlobalization === '1'"
        >
          <div class="avatar-wrapper">
            <span>{{ language }}</span>
            <i class="el-icon-caret-bottom" />
          </div>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item @click.native="changeLanguage('cn')"
              >简体</el-dropdown-item
            >
            <el-dropdown-item @click.native="changeLanguage('zh')"
              >繁體</el-dropdown-item
            >
            <el-dropdown-item @click.native="changeLanguage('en')"
              >English</el-dropdown-item
            >
            <el-dropdown-item @click.native="changeLanguage('pt')"
              >Português</el-dropdown-item
            >
          </el-dropdown-menu>
        </el-dropdown>
      </template>

      <el-dropdown
        class="avatar-container right-menu-item hover-effect"
        trigger="click"
      >
        <div class="avatar-wrapper">
          <!-- <img :src="avatar" class="user-avatar"> -->
          <img src="@/assets/image/set.png" class="user-avatar" />
          <i class="el-icon-caret-bottom" />
        </div>
        <el-dropdown-menu slot="dropdown">
          <router-link to="/user/profile">
            <el-dropdown-item>{{
              $t("tablecol.common_personCenter")
            }}</el-dropdown-item>
          </router-link>
          <!--          <el-dropdown-item @click.native="setting = true">-->
          <!--            <span>{{$t('tablecol.common_layoutSetting')}}</span>-->
          <!--          </el-dropdown-item>-->
          <el-dropdown-item divided @click.native="logout">
            <span>{{ $t("tablecol.common_exitLogin") }}</span>
          </el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
    </div>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import { setLanguage } from "@/api/login";
import Breadcrumb from "@/components/Breadcrumb";
import Hamburger from "@/components/Hamburger";
import Screenfull from "@/components/Screenfull";
import SizeSelect from "@/components/SizeSelect";
import Search from "@/components/HeaderSearch";
import RuoYiGit from "@/components/RuoYi/Git";
import RuoYiDoc from "@/components/RuoYi/Doc";
import { getPage } from "@/api/cms/morePageMaintain";
import { getCurrencies } from "@/api/tx/currency";

export default {
  data() {
    return {
      language: "cn",
      isShowGlobalization: "0",
    };
  },
  components: {
    Breadcrumb,
    Hamburger,
    Screenfull,
    SizeSelect,
    Search,
    RuoYiGit,
    RuoYiDoc,
  },
  computed: {
    ...mapGetters(["sidebar", "avatar", "device"]),
    setting: {
      get() {
        return this.$store.state.settings.showSettings;
      },
      set(val) {
        this.$store.dispatch("settings/changeSetting", {
          key: "showSettings",
          value: val,
        });
      },
    },
  },
  created() {
    this.$i18n.locale = this.language;
    this.getConfigKey("is.show.globalization").then((response) => {
      this.isShowGlobalization = response.msg;
    });
    this.getCurrencyName();
  },
  methods: {
    goBack() {
      this.$router.back();
    },
    changeLanguage(language) {
      this.language = language;
      setLanguage(language).then((response) => {
        this.language = language;
      });
    },
    getUrl() {
      var PathName = window.location.pathname.substring(1);
      console.log(PathName);
      var ProjectName = PathName.substring(0, PathName.indexOf("/"));
      var URL =
        window.location.protocol +
        "//" +
        window.location.host +
        "/" +
        ProjectName;
      return URL;
    },
    getCurrencyName() {
      getCurrencies().then((response) => {
        let data = response.data;
        const currency = process.env.VUE_APP_BASE_CURRENCY;
        const obj = data.filter((v) => v.currencyCode == currency)[0];
        const currencyName =
          obj && obj.currencyName ? obj.currencyName : currency;
        localStorage.setItem("currencyName", currencyName);
      });
    },

    toggleSideBar() {
      this.$store.dispatch("app/toggleSideBar");
    },

    async logout() {
      this.$confirm(
        this.$t("tablecol.common_exitTips"),
        this.$t("tablecol.common_tips"),
        {
          confirmButtonText: this.$t("tablecol.common_sure"),
          cancelButtonText: this.$t("tablecol.common_cancel"),
          type: "warning",
        }
      ).then(() => {
        this.$store.dispatch("LogOut").then(() => {
          this.$router.push(this.$store.getters.loginUrl);
          // location.href = this.$store.getters.loginUrl;
        });
      });
    },
  },
  watch: {
    language() {
      this.$i18n.locale = this.language;
    },
  },
};
</script>

<style lang="scss" scoped>
.navbar {
  height: 50px;
  overflow: hidden;
  position: relative;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);

  .hamburger-container {
    line-height: 46px;
    height: 100%;
    float: left;
    cursor: pointer;
    transition: background 0.3s;
    -webkit-tap-highlight-color: transparent;

    &:hover {
      background: rgba(0, 0, 0, 0.025);
    }
  }

  .breadcrumb-container {
    float: left;
  }

  .errLog-container {
    display: inline-block;
    vertical-align: top;
  }

  .right-menu {
    float: right;
    height: 100%;
    line-height: 50px;

    &:focus {
      outline: none;
    }

    .right-menu-item {
      display: inline-block;
      padding: 0 8px;
      height: 100%;
      font-size: 18px;
      color: #5a5e66;
      vertical-align: text-bottom;

      &.hover-effect {
        cursor: pointer;
        transition: background 0.3s;

        &:hover {
          background: rgba(0, 0, 0, 0.025);
        }
      }
    }

    .language-menu-item {
      display: inline-block;
      padding: 0 8px;
      height: 50%;
      font-size: 18px;
      color: #5a5e66;
      vertical-align: text-bottom;

      &.hover-effect {
        cursor: pointer;
        transition: background 0.3s;

        &:hover {
          background: rgba(0, 0, 0, 0.025);
        }
      }
    }

    .avatar-container {
      margin-right: 30px;

      .avatar-wrapper {
        margin-top: 5px;
        position: relative;

        .user-avatar {
          cursor: pointer;
          width: 40px;
          height: 40px;
          border-radius: 10px;
        }

        .el-icon-caret-bottom {
          cursor: pointer;
          position: absolute;
          right: -20px;
          top: 25px;
          font-size: 12px;
        }
      }
    }
  }
}
</style>
