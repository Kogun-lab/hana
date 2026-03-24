/**
 * 前端埋点 SDK
 * 采集用户行为事件，发送到 Kafka（通过后端 /api/track 接口）
 * 事件格式：{ event, userId, sessionId, timestamp, properties }
 */

const SESSION_KEY = 'hana_session_id'
const USER_KEY = 'hana_track_user'

function getSessionId() {
  let sid = sessionStorage.getItem(SESSION_KEY)
  if (!sid) {
    sid = 'sess_' + Math.random().toString(36).slice(2) + '_' + Date.now()
    sessionStorage.setItem(SESSION_KEY, sid)
  }
  return sid
}

function getUserId() {
  return localStorage.getItem(USER_KEY) || 'anonymous'
}

class Tracker {
  constructor(options = {}) {
    this.endpoint = options.endpoint || 'http://localhost:10010/api/track/event'
    this.sessionId = getSessionId()
    this.userId = getUserId()
    this.queue = []
    this.flushInterval = options.flushInterval || 3000
    this._startFlush()
    this._trackPageView()
    this._trackVisibilityChange()
  }

  setUser(userId) {
    this.userId = userId
    localStorage.setItem(USER_KEY, userId)
  }

  clearUser() {
    this.userId = 'anonymous'
    localStorage.removeItem(USER_KEY)
  }

  track(event, properties = {}) {
    const payload = {
      event,
      userId: this.userId,
      sessionId: this.sessionId,
      timestamp: new Date().toISOString(),
      url: window.location.href,
      userAgent: navigator.userAgent,
      properties
    }
    this.queue.push(payload)
    // 关键事件立即发送
    const immediateEvents = ['login', 'register', 'logout', 'purchase', 'error']
    if (immediateEvents.includes(event)) {
      this._flush()
    }
  }

  _trackPageView() {
    this.track('page_view', {
      title: document.title,
      referrer: document.referrer
    })
    window.addEventListener('popstate', () => {
      this.track('page_view', { title: document.title, referrer: document.referrer })
    })
  }

  _trackVisibilityChange() {
    document.addEventListener('visibilitychange', () => {
      if (document.visibilityState === 'hidden') {
        this.track('page_hide', {})
        this._flush(true)
      } else {
        this.track('page_show', {})
      }
    })
    window.addEventListener('beforeunload', () => {
      this._flush(true)
    })
  }

  _startFlush() {
    setInterval(() => this._flush(), this.flushInterval)
  }

  _flush(sync = false) {
    if (this.queue.length === 0) return
    const batch = this.queue.splice(0, this.queue.length)
    const body = JSON.stringify({ events: batch })
    if (sync && navigator.sendBeacon) {
      navigator.sendBeacon(this.endpoint + '/batch', body)
      return
    }
    fetch(this.endpoint + '/batch', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body,
      keepalive: true
    }).catch(() => {
      this.queue.unshift(...batch)
    })
  }
}

export const tracker = new Tracker()
export default tracker
