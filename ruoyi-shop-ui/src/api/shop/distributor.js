import axios from '../../utils/request'
import {getEnv, getVersion, uuid} from "../api";

//上传图片
export const uploadPic = (url,formData) =>{
  formData.append("requestId",uuid());
  formData.append("version",getVersion());
  return axios.post(url,formData,{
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

export const saveDistributor = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/distributor/saveDistributor`, params)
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

export const getDistributor = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/distributor/getDistributor`, params)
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

