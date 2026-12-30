import axios from '../../utils/request'
import {getEnv, getVersion, uuid} from "../api";

// 查询优惠券列表
export const getCouponList = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/coupon/getCouponList`, params)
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

// 领取优惠券
export const receiveCoupon = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/coupon/receiveCoupon`, params)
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

// 查询优惠券數
export const getCouponCount = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/coupon/getCouponCount`, params)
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

// 获取详情中的的优惠券列表
export const getCouponByProductId = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/coupon/getCouponByProductId`, params)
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

// 获取详情中的的优惠券列表
export const selectCoupon = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/coupon/selectCoupon`, params)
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


