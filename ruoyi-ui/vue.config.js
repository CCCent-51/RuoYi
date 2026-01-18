'use strict'
const path = require('path')
const WebpackObfuscator = require('webpack-obfuscator');
const CompressionPlugin = require('compression-webpack-plugin')

function resolve(dir) {
  return path.join(__dirname, dir)
}

const name = process.env.VUE_APP_TITLE || '薯条'
const baseUrl = 'http://localhost:8080'
const port = process.env.port || process.env.npm_config_port || 80

module.exports = {
  publicPath: "/",
  outputDir: 'dist',
  assetsDir: 'static',
  productionSourceMap: false,
  transpileDependencies: ['quill'],
  devServer: {
    host: '0.0.0.0',
    port: port,
    open: true,
    proxy: {
      [process.env.VUE_APP_BASE_API]: {
        target: baseUrl,
        changeOrigin: true,
        pathRewrite: { ['^' + process.env.VUE_APP_BASE_API]: '' }
      },
      '^/v3/api-docs/(.*)': { target: baseUrl, changeOrigin: true }
    },
    disableHostCheck: true
  },
  css: {
    loaderOptions: {
      sass: { sassOptions: { outputStyle: "expanded" } }
    }
  },
  // 核心修改部分
  configureWebpack: config => {
    const configRaw = {
      name: name,
      resolve: {
        alias: { '@': resolve('src') }
      },
      plugins: [
        // 1. Gzip 压缩
        new CompressionPlugin({
          cache: false,
          test: /\.(js|css|html|jpe?g|png|gif|svg)?$/i,
          filename: '[path][base].gz[query]',
          algorithm: 'gzip',
          minRatio: 0.8,
          deleteOriginalAssets: false
        })
      ]
    }

    // 2. 仅在生产环境增加混淆插件
    // 这种写法在 Webpack 4 中最稳定，避开了 chainWebpack 的初始化问题
    if (process.env.NODE_ENV === 'production') {
      configRaw.plugins.push(
        new WebpackObfuscator({
          rotate: true,
          compact: true,
          controlFlowFlattening: true,
          controlFlowFlatteningThreshold: 0.75,
          deadCodeInjection: true,
          deadCodeInjectionThreshold: 0.4,
          stringArray: true,
          stringArrayEncoding: ['base64'],
          stringArrayThreshold: 0.75,
          renameGlobals: false,
          unicodeEscapeSequence: false
        }, []) // 排除列表
      )
    }
    return configRaw
  },

  chainWebpack(config) {
    config.plugins.delete('preload')
    config.plugins.delete('prefetch')

    // svg-sprite-loader 配置保留
    config.module
      .rule('svg')
      .exclude.add(resolve('src/assets/icons'))
      .end()
    config.module
      .rule('icons')
      .test(/\.svg$/)
      .include.add(resolve('src/assets/icons'))
      .end()
      .use('svg-sprite-loader')
      .loader('svg-sprite-loader')
      .options({ symbolId: 'icon-[name]' })
      .end()

    config.when(process.env.NODE_ENV !== 'development', config => {
      config
        .plugin('ScriptExtHtmlWebpackPlugin')
        .after('html')
        .use('script-ext-html-webpack-plugin', [{ inline: /runtime\..*\.js$/ }])
        .end()

      config.optimization.splitChunks({
        chunks: 'all',
        cacheGroups: {
          libs: { name: 'chunk-libs', test: /[\\/]node_modules[\\/]/, priority: 10, chunks: 'initial' },
          elementUI: { name: 'chunk-elementUI', test: /[\\/]node_modules[\\/]_?element-ui(.*)/, priority: 20 },
          commons: { name: 'chunk-commons', test: resolve('src/components'), minChunks: 3, priority: 5, reuseExistingChunk: true }
        }
      })
      config.optimization.runtimeChunk('single')
    })
  }
}
