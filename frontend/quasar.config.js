/* eslint-env node */
const { configure } = require('quasar/wrappers')

module.exports = configure(function (ctx) {
  return {
    // Boot files run before app mounts
    boot: [
      'pinia',   // must be first so stores work in router guards
      'axios',
    ],

    css: ['app.scss'],

    extras: [
      'roboto-font',
      'material-icons',
      'mdi-v7',
    ],

    build: {
      target: {
        browser: ['es2019', 'edge88', 'firefox78', 'chrome87', 'safari13.1'],
        node: 'node20',
      },
      vueRouterMode: 'history',
      vueRouterBase: '/',
      // In Docker production build, API calls go through Nginx proxy (relative URL)
      // In local dev, proxy is handled by Quasar devServer below
      env: {
        DEV: ctx.dev ? 'true' : '',
        API_URL: process.env.API_URL || 'http://localhost:8080',
      },
    },

    devServer: {
      open: false,
      port: 9000,
      proxy: {
        '/api': {
          target: process.env.API_URL || 'http://localhost:8080',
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

    animations: 'all',
  }
})
