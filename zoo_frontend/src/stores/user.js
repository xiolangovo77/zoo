import { reactive } from 'vue'

const STORAGE_USER = 'user'
const STORAGE_TOKEN = 'token'

function loadUser() {
  try {
    const raw = localStorage.getItem(STORAGE_USER)
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}

export const userStore = reactive({
  token: localStorage.getItem(STORAGE_TOKEN),
  user: loadUser(),

  setLogin(data) {
    this.token = data.token
    this.user = {
      id: data.id,
      username: data.username,
      realName: data.realName,
      avatar_url: data.avatar_url ?? data.avatarUrl ?? null,
    }
    localStorage.setItem(STORAGE_TOKEN, data.token)
    localStorage.setItem(STORAGE_USER, JSON.stringify(this.user))
  },

  logout() {
    this.token = null
    this.user = null
    localStorage.removeItem(STORAGE_TOKEN)
    localStorage.removeItem(STORAGE_USER)
  },

  get isAdmin() {
    return this.user?.username === 'admin'
  },

  get isLoggedIn() {
    return !!this.token
  },
})
