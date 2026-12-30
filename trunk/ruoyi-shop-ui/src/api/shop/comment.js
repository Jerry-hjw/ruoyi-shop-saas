import axios from '../../utils/request'
import {getEnv, getVersion, uuid} from "../api";

export const saveComments = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: { comments: data }
  };
  return axios.post(`${getEnv().apiServer}/comment/saveComments`, params)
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

export const getComments = (data) => {
  let params = {
    head: {
      "request_id": uuid(),
      "version": getVersion()
    },
    body: data
  };
  return axios.post(`${getEnv().apiServer}/comment/getCommentsList`, params)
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
