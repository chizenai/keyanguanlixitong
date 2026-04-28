module.exports = {
  devServer: {
    port: 3000,
    host: 'localhost',
    public: 'localhost:3000',
    disableHostCheck: true,
    proxy: {
      '/api': {
        target: 'http://localhost:8081',
        changeOrigin: true
      }
    }
  },
  publicPath: '/',
  outputDir: 'dist',
  assetsDir: 'static',
  lintOnSave: false,
  productionSourceMap: false
}