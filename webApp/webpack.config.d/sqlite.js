const CopyWebpackPlugin = require('copy-webpack-plugin');

config.plugins.push(new CopyWebpackPlugin({
  patterns: [
    { from: require.resolve('sql.js/dist/sql-wasm.js'), to: 'sqlite/sql-wasm.js' },
    { from: require.resolve('sql.js/dist/sql-wasm.wasm'), to: 'sqlite/sql-wasm.wasm' },
  ],
}));
