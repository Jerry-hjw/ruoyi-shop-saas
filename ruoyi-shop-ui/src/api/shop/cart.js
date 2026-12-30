import axios from '../../utils/request'
import {getEnv, getVersion, uuid} from "../api";

// 获取购物车列表
export const getMemberCartItem = () => {
  console.log("getEnv().apiServer:::",`${getEnv().apiServer}`);
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: {}
  };
  return axios.post(`${getEnv().apiServer}/order/getMemberCartItem`, params)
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

// 更新购物车
export const updateCart = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/order/updateCart`, params)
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

// 删除购物车
export const deleteCart = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/order/deleteCart`, params)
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

// 检查库存
export const checkInventory = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/order/checkInventory`, params)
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
