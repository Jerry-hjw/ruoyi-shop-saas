import axios from '../../utils/request'
import {getEnv, getVersion, uuid} from "../api";

// 首页广告轮播图
export const getAdList = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion(),
      "isNoloading":true
    },
    body: {}
  };
  return axios.post(`${getEnv().apiServer}/home/getAdList`, params)
    .then(response => {
      return response
    })
    .catch(function (error) {
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};

// PC首页广告轮播图
export const getPcAdList = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion(),
      "isNoloading":true
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/home/getPcAdList`, params)
    .then(response => {
      return response
    })
    .catch(function (error) {
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};

// 精选活动列表
export const getActivityList = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion(),
      "isNoloading":true
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/activity/getActivityList`, params)
    .then(response => {
      return response
    })
    .catch(function (error) {
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};

// 热销排行榜（人气推荐）
export const getRecommendList = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion(),
      "isNoloading":true
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/home/getRecommendList`, params)
    .then(response => {
      return response
    })
    .catch(function (error) {
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};

// 为您推荐（人气推荐）
export const getNewProductList = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion(),
      "isNoloading":true
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/home/getNewProductList`, params)
    .then(response => {
      return response
    })
    .catch(function (error) {
      return {
        data: error.response.data,
        status: error.response.status
      }
    })
};
