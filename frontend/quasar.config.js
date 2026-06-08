/* eslint-env node */
const { configure } = require('quasar/wrappers')

module.exports = configure(function (ctx) {
  return {
    boot: ['pinia', 'axios'],
    css: ['app.scss'],
    extras: ['material-icons', 'mdi-v7'],

    build: {
      target: {
        browser: ['es2019', 'edge88', 'firefox78', 'chrome87', 'safari13.1'],
        node: 'node20',
      },
      vueRouterMode: 'history',
      vueRouterBase: '/',
      env: {
        DEV: ctx.dev ? 'true' : '',
        API_URL: process.env.API_URL || 'http://localhost:8090',
      },
      extendViteConf (viteConf) {
        viteConf.build = viteConf.build || {}
        viteConf.build.cssCodeSplit = true
        viteConf.build.rollupOptions = {
          output: {
            manualChunks (id) {
              if (id.includes('node_modules/axios'))  return 'axios'
              if (id.includes('node_modules/pinia'))  return 'pinia'
              if (id.includes('node_modules/quasar')) return 'quasar'
              if (id.includes('node_modules/vue'))    return 'vue'
            }
          }
        }
      },
    },

    devServer: {
      open: false,
      port: 9000,
      proxy: {
        '/api': {
          target: process.env.API_URL || 'http://localhost:8090',
          changeOrigin: true,
        },
      },
    },

    framework: {
      config: {
        notify: { position: 'top-right', timeout: 3000 },
        loading: { spinnerColor: 'primary' },
        dark: false,
      },
      plugins: ['Notify', 'Loading', 'Dialog', 'LocalStorage'],
    },

    animations: [],
  }
})
