/**
 *  解决 vue import @路径无法关联问题
 *
 *  IDEA 配置方法：setting -> Language & Frameworks -> JavaScript -> Webpack 中 webpack configuration file 配置為該文件路徑
 *
 */
const path = require('path');
module.exports = {
  resolve: {
    alias: {
      '@': path.resolve(__dirname, "src"),
      '_c': path.resolve(__dirname, "src/components"),
    }
  }
};
