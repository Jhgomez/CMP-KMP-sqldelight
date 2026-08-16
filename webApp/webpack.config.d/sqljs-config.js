// {project}/webpack.config.d/sqljs.js
config.resolve = config.resolve || {};
config.resolve.fallback = {
  ...config.resolve.fallback,
  fs: false,
  path: false,
  crypto: false,
};

const CopyWebpackPlugin = require('copy-webpack-plugin');
config.plugins = config.plugins || [];
config.plugins.push(
  new CopyWebpackPlugin({
    patterns: [
      '../../node_modules/sql.js/dist/sql-wasm.wasm'
    ]
  })
);


// https://gist.github.com/karlrwjohnson/a631cbda6b2fb316bc0a9f37156eae5d about webpack

// found in sqljs git hub example
//config.resolve = {
//  fallback: {
//    fs: false,
//    path: false,
//    crypto: false,
//  }
//};
//
//const CopyWebpackPlugin = require('copy-webpack-plugin');
//config.plugins.push(
//  new CopyWebpackPlugin({
//    patterns: [
//      '../../node_modules/sql.js/dist/sql-wasm.wasm'
//    ]
//  })
//);
