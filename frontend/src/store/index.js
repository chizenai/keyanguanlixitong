import Vue from 'vue'
import Vuex from 'vuex'
import request from '@/utils/request'

Vue.use(Vuex)

export default new Vuex.Store({
  state: {
    token: localStorage.getItem('token') || '',
    userInfo: null,
    roles: [],
    permissions: []
  },
  getters: {
    token: state => state.token,
    userInfo: state => state.userInfo,
    roles: state => state.roles,
    permissions: state => state.permissions
  },
  mutations: {
    SET_TOKEN(state, token) {
      state.token = token
      localStorage.setItem('token', token)
    },
    SET_USER_INFO(state, userInfo) {
      state.userInfo = userInfo
    },
    SET_ROLES(state, roles) {
      state.roles = roles
    },
    SET_PERMISSIONS(state, permissions) {
      state.permissions = permissions
    },
    LOGOUT(state) {
      state.token = ''
      state.userInfo = null
      state.roles = []
      state.permissions = []
      localStorage.removeItem('token')
    }
  },
  actions: {
    login({ commit }, loginForm) {
      return new Promise((resolve, reject) => {
        request.post('/api/auth/login', loginForm)
          .then(res => {
            if (res.code === 200) {
              commit('SET_TOKEN', res.data.token)
              commit('SET_USER_INFO', res.data.user)
              commit('SET_ROLES', res.data.roles)
              commit('SET_PERMISSIONS', res.data.permissions)
              resolve(res)
            } else {
              reject(res)
            }
          })
          .catch(err => {
            reject(err)
          })
      })
    },
    getUserInfo({ commit, state }) {
      return new Promise((resolve, reject) => {
        request.get('/api/auth/info')
          .then(res => {
            if (res.code === 200) {
              commit('SET_USER_INFO', res.data.user)
              commit('SET_ROLES', res.data.roles)
              commit('SET_PERMISSIONS', res.data.permissions)
              resolve(res)
            } else {
              reject(res)
            }
          })
          .catch(err => {
            reject(err)
          })
      })
    },
    logout({ commit }) {
      commit('LOGOUT')
      return Promise.resolve()
    }
  }
})