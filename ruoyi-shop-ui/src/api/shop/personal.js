import axios from '../../utils/request'
import {getEnv, getVersion, uuid} from "../api";

// 获取会员简介
export const getMemberProfile = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: {

    }
  };
  return axios.post(`${getEnv().apiServer}/member/profile`, params)
    .then(response => {
      return response
    })
    .catch(function (error) {
      console.log("error:", error);
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};

//修改会员信息
export const modifyMember = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  console.log(params)
  return axios.post(`${getEnv().apiServer}/member/modifyMember`, params)
    .then(response => {
      console.log("res" + response)
      return response
    })
    .catch(function (error) {
      console.log("error:", error);
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};

//修改会员实名认证
export const modifyVerified = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  console.log(params)
  return axios.post(`${getEnv().apiServer}/member/modifyVerified`, params)
    .then(response => {
      console.log("res" + response)
      return response
    })
    .catch(function (error) {
      console.log("error:", error);
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};

//修改会员信息
export const modifyTakePasswordSelect = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  console.log(params)
  return axios.post(`${getEnv().apiServer}/member/modifyTakePasswordSelect`, params)
    .then(response => {
      console.log("res" + response)
      return response
    })
    .catch(function (error) {
      console.log("error:", error);
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};

export const modifyIcon = (formData) =>{
  formData.append("requestId",uuid());
  formData.append("version",getVersion());
  return axios.post(`${getEnv().apiServer}/member/modifyIcon`,formData,{
    headers: { //添加请求头
      "Content-Type": "multipart/form-data",
    }
  }).then(response => {
    return response
  }).catch(function (error) {
    console.log("error:", error);
    return {
      data: error.response.data,
      status: error.response.status
    }
  })
}

// 获取会员信息
export const getMemberInfo = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion(),
      "isNoloading":true
    },
    body: {

    }
  };
  return axios.post(`${getEnv().apiServer}/member/getMemberInfo`, params)
    .then(response => {
      return response
    })
    .catch(function (error) {
      console.log("error:", error);
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};
