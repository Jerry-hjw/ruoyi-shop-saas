import enquireJs from 'enquire.js'

export const enquireScreen = function (callback) {
  enquireJs.register('only screen and (max-width: 767.99px)', {
    match: function () {
      callback && callback(true)
    },
    unmatch: function () {
      callback && callback(false)
    }
  })

  enquireJs.register('only screen and (min-width: 768.00px)', {
      match: function () {
        callback && callback(false)
      },
      unmatch: function () {
        callback && callback(true)
      }
  })
}

export const awkwardScreen = function (callback) {
  enquireJs.register('only screen and (min-width: 768px) and (max-width: 910px)', {
    match: function () {
      callback && callback(true)
    },
    unmatch: function () {
      callback && callback(false)
    }
  })
}