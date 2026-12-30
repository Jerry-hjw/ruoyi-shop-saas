import Vue from 'vue'
import Vuex from 'vuex'
import createPersistedState from "vuex-persistedstate";

Vue.use(Vuex)

let state = {
  loading: false,
  loadingState: 0,
  isMobile: false,
  mobileOpen: false,
  lang: localStorage.getItem('prefer_language') || 'en-US',
  firstEntry: false
}
let mutations = {
  loadingOpenM: (state, data) => {
    if (++state.loadingState) {
      state.loading = true
    }
  },
  loadingStopM: (state, data) => {
    let num = --state.loadingState
    if (num <= 0) {
      state.loading = false
    }
    if (num < 0) {
      state.loadingState = 0
    }
  },
  loadingHideM: (state, data) => {
    state.loading = false
    state.loadingState = 0
  },
  updateIsMobileM: (state, data) => {
    state.isMobile = data
  },
  updateMobileOpenM: (state, data) => {
    state.mobileOpen = data
  },
  updateLangM: (state, data) => {
    state.lang = data
  },
  updateFirstEntryM: (state, data) => {
    state.firstEntry = data
  },

}
let actions = {
  loadingOpen: (context) => {
    context.commit('loadingOpenM')
  },
  loadingStop: (context) => {
    context.commit('loadingStopM')
  },
  loadingHide: (context) => {
    context.commit('loadingHideM')
  },
  updateMobileOpen: (context, value) => {
    context.commit('updateMobileOpenM', value)
  },
  updateLang: (context, value) => {
    context.commit('updateLangM', value)
  },
  updateFirstEntry: (context, value) => {
    context.commit('updateFirstEntryM', value)
  },

}
let getters = {
  getLoading: (state, getters) => {
    return state.loading
  },
  getisMobile: (state, getters) => {
    return state.isMobile
  },
  getMobileOpen: (state, getters) => {
    return state.mobileOpen
  },
  getLang: (state, getters) => {
    return state.lang
  },
  getFirstEntry: (state, getters) => {
    return state.firstEntry
  },

}
const store = new Vuex.Store({
  state,
  mutations,
  actions,
  getters,
  plugins: [createPersistedState({
    reducer: (persistedState) => {
      const stateFilter = Object.assign({}, persistedState)
      if (stateFilter['loadingState'] >= 1) {
        stateFilter['loadingState'] = 0;
      }
      return stateFilter;
    }
    // paths: ['exchange']
  })]
})
// use: this.$store.dispatch('setToken', 'xxxxx')
export default store
