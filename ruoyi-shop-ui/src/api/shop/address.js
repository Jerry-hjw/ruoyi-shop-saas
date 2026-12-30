import axios from '../../utils/request'
import {getEnv, getVersion, uuid} from "../api";

// 获取收货地址列表
export const getReceiveAddressList = () => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: {}
  };
  return axios.post(`${getEnv().apiServer}/member/getReceiveAddressList`, params)
    .then(response => {
      return response.data
    })
    .catch(function (error) {
      console.log("error:", error);
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};

// 添加收货地址
export const addReceiveAddress = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/member/addReceiveAddress`, params)
    .then(response => {
      return response.data
    })
    .catch(function (error) {
      console.log("error:", error);
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};

// 修改收货地址
export const modifyReceiveAddress = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/member/modifyReceiveAddress`, params)
    .then(response => {
      return response.data
    })
    .catch(function (error) {
      console.log("error:", error);
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};

// 将指定地址设置成默认
export const modifyReceiveAddressDefaultSetting = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/member/modifyReceiveAddressDefaultSetting`, params)
    .then(response => {
      return response.data
    })
    .catch(function (error) {
      console.log("error:", error);
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};

// 删除收货地址
export const deleteReceiveAddress = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/member/deleteReceiveAddress`, params)
    .then(response => {
      return response.data
    })
    .catch(function (error) {
      console.log("error:", error);
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};

// 通过ID获取收货地址信息
export const getReceiveAddress = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/member/getReceiveAddress`, params)
    .then(response => {
      return response.data
    })
    .catch(function (error) {
      console.log("error:", error);
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};

// 通过ID获取收货地址信息
export const getReceiveAddressEdit = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/member/getReceiveAddressEdit`, params)
    .then(response => {
      return response.data
    })
    .catch(function (error) {
      console.log("error:", error);
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};

