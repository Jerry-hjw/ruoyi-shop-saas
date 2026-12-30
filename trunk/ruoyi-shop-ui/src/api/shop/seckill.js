// 获取订单详情信息
import {getEnv, getVersion, uuid} from "../api";
import axios from "../../utils/request";

export const getSeckillProductList = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion(),
      "isNoloading":true
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/seckill/getSeckillProductList`, params)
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

export const getSeckillTimeList = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/seckill/getSeckillTimeList`, params)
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

export const getSeckillProductDetail = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/seckill/getProductDetail`, params)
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

