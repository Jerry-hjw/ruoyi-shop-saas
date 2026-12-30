<template>
  <div class="login">
    <!-- 原始登錄方式 -->
    <el-form
      :style="showNormalLogin"
      ref="loginForm"
      :model="loginForm"
      :rules="loginRules"
      class="login-form"
    >
      <h3 class="title">
        {{ $t("tablecol.login_title") + " - " + warehouseTypeName }}
      </h3>
      <el-form-item prop="username">
        <el-input
          v-model="loginForm.username"
          type="text"
          auto-complete="off"
          :placeholder="$t('tablecol.login_account')"
        >
          <svg-icon
            slot="prefix"
            icon-class="user"
            class="el-input__icon input-icon"
          />
        </el-input>
      </el-form-item>
      <el-form-item prop="password">
        <el-input
          v-model="loginForm.password"
          type="password"
          auto-complete="off"
          :placeholder="$t('tablecol.login_password')"
          @keyup.enter.native="handleLogin"
        >
          <svg-icon
            slot="prefix"
            icon-class="password"
            class="el-input__icon input-icon"
          />
        </el-input>
      </el-form-item>
      <!-- 二維碼 -->
      <el-form-item
        prop="code"
        :style="this.qrcodeConfig.style"
        :rules="[
          {
            required: this.isOpenQrcode,
            trigger: 'change',
            message: this.$t('tablecol.login_captchaNoEmpty'),
          },
        ]"
      >
        <el-input
          v-model="loginForm.code"
          auto-complete="off"
          :placeholder="$t('tablecol.login_captcha')"
          style="width: 63%"
          @keyup.enter.native="handleLogin"
        >
          <svg-icon
            slot="prefix"
            icon-class="validCode"
            class="el-input__icon input-icon"
          />
        </el-input>
        <div class="login-code">
          <img :src="codeUrl" @click="getCode" />
        </div>
      </el-form-item>
      <span v-show="false">
        <el-checkbox
          v-model="loginForm.rememberMe"
          style="margin: 0px 0px 25px 0px"
        >
          {{ $t("tablecol.login_rememberPassword") }}
        </el-checkbox>
      </span>
      <el-dropdown
        trigger="click"
        style="float: right"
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
      <el-form-item style="width: 100%">
        <el-button
          :loading="loading"
          size="medium"
          type="primary"
          style="width: 100%"
          @click.native.prevent="handleLogin"
        >
          <span v-if="!loading">{{ $t("tablecol.login") }}</span>
          <span v-else>{{ $t("tablecol.logging") }}</span>
        </el-button>
      </el-form-item>
    </el-form>

    <!-- kerberos 方式登錄 -->
    <el-form
      :style="showKerberosLogin"
      ref="kerberosLoginForm"
      :model="kerberosLoginForm"
      :rules="loginRules"
      class="login-form"
    >
      <h3 class="title">{{ $t("tablecol.login_title") }}</h3>

      <el-form-item prop="username">
        <el-input
          v-model="kerberosLoginForm.username"
          type="text"
          auto-complete="off"
          :placeholder="$t('tablecol.login_account')"
        >
          <svg-icon
            slot="prefix"
            icon-class="user"
            class="el-input__icon input-icon"
          />
        </el-input>
      </el-form-item>

      <el-form-item prop="password">
        <el-input
          v-model="kerberosLoginForm.password"
          type="password"
          auto-complete="off"
          :placeholder="$t('tablecol.login_password')"
          @keyup.enter.native="handleKerberosLogin(false)"
        >
          <svg-icon
            slot="prefix"
            icon-class="password"
            class="el-input__icon input-icon"
          />
        </el-input>
      </el-form-item>

      <el-form-item
        prop="code"
        :style="this.qrcodeConfig.style"
        :rules="[
          {
            required: this.isOpenQrcode,
            trigger: 'change',
            message: this.$t('tablecol.login_captchaNoEmpty'),
          },
        ]"
      >
        <el-input
          v-model="kerberosLoginForm.code"
          auto-complete="off"
          :placeholder="$t('tablecol.login_captcha')"
          style="width: 63%"
          @keyup.enter.native="handleKerberosLogin(false)"
        >
          <svg-icon
            slot="prefix"
            icon-class="validCode"
            class="el-input__icon input-icon"
          />
        </el-input>
        <div class="login-code">
          <img :src="codeUrl" @click="getCode" />
        </div>
      </el-form-item>
      <span v-show="false">
        <el-checkbox
          v-model="kerberosLoginForm.rememberMe"
          style="margin: 0px 0px 25px 0px"
        >
          {{ $t("tablecol.login_rememberPassword") }}
        </el-checkbox>
      </span>
      <el-dropdown
        trigger="click"
        style="float: right"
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

      <el-form-item style="width: 100%">
        <el-button
          :loading="loading"
          size="medium"
          type="primary"
          style="width: 100%"
          @click="handleKerberosLogin(false)"
        >
          <span v-if="!loading">{{ $t("tablecol.login") }}</span>
          <span v-else>{{ $t("tablecol.logging") }}</span>
        </el-button>
      </el-form-item>
      <el-form-item style="width: 100%">
        <el-button
          id="autoLogin"
          :loading="loading"
          size="medium"
          type="primary"
          style="width: 100%"
          @click="handleKerberosLogin(true)"
        >
          <span v-if="!loading">{{ $t("tablecol.login_sso") }}</span>
          <span v-else>{{ $t("tablecol.logging") }}</span>
        </el-button>
      </el-form-item>
    </el-form>
    <!--  底部  -->
    <div class="el-login-footer">
      <span>Copyright © 2018-2021 EasyTone. All Rights Reserved.</span>
    </div>
  </div>
</template>

<script>
import { getCodeImg, getLoginWay } from "@/api/login";
import Cookies from "js-cookie";
import { encrypt, decrypt } from "@/utils/jsencrypt";
import { getConfigKeyUnverified } from "@/api/system/config";
import { checkDomainName } from "@/api/system/merchantConfig";

export default {
  name: "Login",
  data() {
    return {
      warehouseType: process.env.VUE_APP_PLATFORM_TYPE,
      warehouseTypeName: "",
      isOpenQrcode: true,
      qrcodeConfig: {
        style: "",
      },
      test: "test",
      language: "cn",
      codeUrl: "",
      cookiePassword: "",
      loginForm: {
        username: "",
        password: "",
        rememberMe: false,
        code: "",
        uuid: "",
      },
      kerberosLoginForm: {
        username: "",
        password: "",
        rememberMe: false,
        code: "",
        uuid: "",
      },
      loginRules: {
        username: [
          {
            required: true,
            trigger: "blur",
            message: this.$t("tablecol.login_accountNoEmpty"),
          },
        ],
        password: [
          {
            required: true,
            trigger: "blur",
            message: this.$t("tablecol.login_passwordNoEmpty"),
          },
        ],
        // code: [
        //   {required: this.isOpenQrcode, trigger: "blur", message: this.$t('tablecol.login_captchaNoEmpty')}
        // ],
        // servicePrincipal: [
        //   {required: true, trigger: "blur", message: '不能為空'}
        // ],
        // keytabLocation: [
        //   {required: true, trigger: "blur", message: '不能為空'}
        // ]
      },
      loading: false,
      redirect: undefined,
      showNormalLogin: "display:none",
      showKerberosLogin: "display:none",
      isShowGlobalization: "0",
    };
  },
  // created(){
  //   this.language = this.$i18n.locale;
  // },
  watch: {
    $route: {
      handler: function (route) {
        this.redirect = route.query && route.query.redirect;
      },
      immediate: true,
    },
    language() {
      this.$i18n.locale = this.language;
      this.loginRules.username[0].message = this.$t(
        "tablecol.login_accountNoEmpty"
      );
      this.loginRules.password[0].message = this.$t(
        "tablecol.login_passwordNoEmpty"
      );
      this.loginRules.code[0].message = this.$t(
        "tablecol.login_captchaNoEmpty"
      );
    },
  },
  created() {
    this.selectMerchantConfigByDomainName(); //检查域名是否合法
    this.setShopName(); //设置商城名称
    getConfigKeyUnverified("is.show.globalization").then((response) => {
      console.log("this.isShowGlobalization:", response);
      this.isShowGlobalization = response.msg;
    });
    this.$i18n.locale = this.language;
    this.getCode();
    this.getCookie();
    this.initLoginWay();
  },
  methods: {
    kerberosLogin() {
      this.loading = true;
      this.$store
        .dispatch("KerberosLogin")
        .then(() => {
          this.$router.push({ path: this.redirect || "/" });
        })
        .catch(() => {
          this.loading = false;
        });
    },
    getCode() {
      getCodeImg().then((res) => {
        this.codeUrl = "data:image/gif;base64," + res.img;
        this.loginForm.uuid = res.uuid;
        this.kerberosLoginForm.uuid = res.uuid;
        this.isOpenQrcode = res.isOpenQrcode;

        if (this.isOpenQrcode) {
          this.qrcodeConfig.style = "";
        } else {
          this.qrcodeConfig.style = "display:none";
        }
      });
    },

    initLoginWay() {
      getLoginWay().then((res) => {
        console.log("login way", res);
        if (res.loginWay === "normal") {
          this.showNormalLogin = "";
          this.showKerberosLogin = "display:none";
        } else {
          document.getElementById("autoLogin").click();
        }
      });
    },
    changeLanguage(language) {
      this.language = language;
    },
    setShopName() {
      switch (this.warehouseType) {
        case "SG":
          this.warehouseTypeName = "新加坡商城";
          break;
        case "CN":
          this.warehouseTypeName = "国内商城";
          break;
        case "PNH":
          this.warehouseTypeName = "金边商城";
          break;
        default:
          this.warehouseTypeName = "海外商城";
          break;
      }
    },
    getCookie() {
      const username = Cookies.get("username");
      const password = Cookies.get("password");
      const rememberMe = Cookies.get("rememberMe");
      this.loginForm = {
        username: username === undefined ? this.loginForm.username : username,
        password:
          password === undefined ? this.loginForm.password : decrypt(password),
        rememberMe: rememberMe === undefined ? false : Boolean(rememberMe),
      };
    },
    handleLogin() {
      this.$refs.loginForm.validate((valid) => {
        if (valid) {
          this.loading = true;
          if (this.loginForm.rememberMe) {
            Cookies.set("username", this.loginForm.username, { expires: 30 });
            Cookies.set("password", encrypt(this.loginForm.password), {
              expires: 30,
            });
            Cookies.set("rememberMe", this.loginForm.rememberMe, {
              expires: 30,
            });
          } else {
            Cookies.remove("username");
            Cookies.remove("password");
            Cookies.remove("rememberMe");
          }
          this.$store
            .dispatch(
              this.loginForm.domainName ? "MerchantLogin" : "Login",
              this.loginForm
            )
            .then(() => {
              this.$router.push({ path: this.redirect || "/" });
            })
            .catch(() => {
              this.loading = false;
              this.getCode();
            });
        }
      });
    },
    handleKerberosLogin(flag) {
      let $that = this;
      // 是否一鍵登錄
      if (flag) {
        this.loading = true;
        this.$store
          .dispatch("KerberosLogin", this.kerberosLoginForm)
          .then(() => {
            console.log("login success");
            this.$router.push({ path: this.redirect || "/" });
          })
          .catch(() => {
            console.log("login fail");
            // this.loading = true;
            $that.showNormalLogin = "display:none";
            $that.showKerberosLogin = "";
            window.location.reload();
          });
      } else {
        this.$refs.kerberosLoginForm.validate((valid) => {
          if (valid) {
            this.loading = true;
            if (this.loginForm.rememberMe) {
              Cookies.set("username", this.loginForm.username, { expires: 30 });
              Cookies.set("password", encrypt(this.loginForm.password), {
                expires: 30,
              });
              Cookies.set("rememberMe", this.loginForm.rememberMe, {
                expires: 30,
              });
            } else {
              Cookies.remove("username");
              Cookies.remove("password");
              Cookies.remove("rememberMe");
            }
            this.$store
              .dispatch("KerberosBackupLogin", this.kerberosLoginForm)
              .then(() => {
                this.$router.push({ path: this.redirect || "/" });
              })
              .catch(() => {
                this.loading = false;
                $that.showNormalLogin = "display:none";
                $that.showKerberosLogin = "";
                this.getCode();
              });
          }
        });
      }
    },
    selectMerchantConfigByDomainName() {
      const domainName = this.$route.params.domainName;
      if (!domainName) {
        return;
      }
      checkDomainName(domainName)
        .then((response) => {
          if (response.code === 200) {
            this.loginForm = Object.assign({}, this.loginForm, response.data);
          } else {
            this.$router.push({ path: this.redirect || "/" });
            this.$message.error(this.$t("tablecol.login_domainError"));
          }
        })
        .catch((error) => {
          this.$message.error(this.$t("tablecol.login_domainError"));
        });
    },
  },
};
</script>

<style rel="stylesheet/scss" lang="scss" scoped>
.login {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  background-image: url("../assets/image/login-background.jpg");
  background-size: cover;
}

.title {
  margin: 0px auto 30px auto;
  text-align: center;
  color: #707070;
}

.login-form {
  border-radius: 6px;
  background: #ffffff;
  width: 400px;
  padding: 25px 25px 5px 25px;

  .el-input {
    height: 38px;

    input {
      height: 38px;
    }
  }

  .input-icon {
    height: 39px;
    width: 14px;
    margin-left: 2px;
  }
}

.login-tip {
  font-size: 13px;
  text-align: center;
  color: #bfbfbf;
}

.login-code {
  width: 33%;
  height: 38px;
  float: right;

  img {
    cursor: pointer;
    vertical-align: middle;
  }
}

.el-login-footer {
  height: 40px;
  line-height: 40px;
  position: fixed;
  bottom: 0;
  width: 100%;
  text-align: center;
  color: #fff;
  font-family: Arial;
  font-size: 12px;
  letter-spacing: 1px;
}

.login-code-img {
  height: 38px;
}

.avatar-wrapper-language {
  cursor: pointer;
  position: absolute;
  right: -400px;
  top: 6px;
  font-size: 12px;
}
</style>
