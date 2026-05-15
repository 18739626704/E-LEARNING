import axios from "axios";

const http = axios.create({
  baseURL: "/",
  timeout: 10000
});

http.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token) {
    config.headers.Authorization = token;
  }
  return config;
});

http.interceptors.response.use(
  (response) => {
    const result = response.data;
    if (result.code !== 0) {
      return Promise.reject(new Error(result.message || "请求失败"));
    }
    return result.data;
  },
  (error) => Promise.reject(error)
);

export default http;
