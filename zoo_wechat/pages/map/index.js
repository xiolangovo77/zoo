// 园区地图：与 zoo_frontend 一致使用腾讯地图（小程序内置 map 组件在国内为腾讯地图）
const { request } = require('../../utils/request')

// 默认中心（与前端 ZoneManage.vue 一致：北京）
const DEFAULT_LATITUDE = 39.908823
const DEFAULT_LONGITUDE = 116.397470
const DEFAULT_SCALE = 18

Page({
  data: {
    navBarHeight: 0,
    latitude: DEFAULT_LATITUDE,
    longitude: DEFAULT_LONGITUDE,
    scale: DEFAULT_SCALE,
    markers: [],
    zoneList: [],
    searchKeyword: '',
    filteredZones: [],
    showSuggest: false,
    loading: true,
    errMsg: '',
    selectedZone: null,
  },

  onLoad() {
    this.initNavBarHeight()
    this.loadZones()
  },

  onReady() {
    this.mapCtx = wx.createMapContext('zooMap', this)
  },

  initNavBarHeight() {
    // 目标：得到自定义 navigation-bar 在当前机型实际占用的总高度（含状态栏）
    // 常用算法：navBarHeight = menuRect.bottom + menuRect.top - statusBarHeight
    // 失败时回退到 88（iOS 常见 44+44）/ 96（安卓常见 48+48）之间的折中值
    try {
      const sys = wx.getSystemInfoSync ? wx.getSystemInfoSync() : null
      const statusBarHeight = (sys && sys.statusBarHeight) ? Number(sys.statusBarHeight) : 0
      const menuRect = wx.getMenuButtonBoundingClientRect ? wx.getMenuButtonBoundingClientRect() : null

      let navBarHeight = 0
      if (menuRect && menuRect.bottom && menuRect.top) {
        navBarHeight = Number(menuRect.bottom) + Number(menuRect.top) - statusBarHeight
      } else if (statusBarHeight) {
        navBarHeight = statusBarHeight + 48
      } else {
        navBarHeight = 96
      }

      // 合理范围保护
      if (!Number.isFinite(navBarHeight) || navBarHeight < 40) navBarHeight = 96
      this.setData({ navBarHeight: Math.round(navBarHeight) })
    } catch (_) {
      this.setData({ navBarHeight: 96 })
    }
  },

  onPullDownRefresh() {
    this.loadZones().then(() => wx.stopPullDownRefresh())
  },

  loadZones() {
    this.setData({ loading: true, errMsg: '' })
    wx.showLoading({ title: '加载中', mask: true })
    return request({
      url: '/user/map/zones',
      method: 'GET',
      showLoading: false,
    })
      .then((list) => {
        const raw = Array.isArray(list) ? list : []
        const zoneList = raw.filter((z) => z.latitude != null && z.longitude != null)
        const markers = zoneList.map((z, i) => ({
          id: z.id ?? i,
          latitude: Number(z.latitude),
          longitude: Number(z.longitude),
          callout: {
            content: z.zoneName || '未命名',
            display: 'ALWAYS',
            padding: 6,
            borderRadius: 6,
            bgColor: '#ffffff',
            color: '#111111',
            fontSize: 12,
            textAlign: 'center',
          },
          width: 24,
          height: 32,
        }))
        let latitude = this.data.latitude
        let longitude = this.data.longitude
        let scale = this.data.scale
        if (markers.length > 0) {
          const lats = markers.map((m) => m.latitude)
          const lngs = markers.map((m) => m.longitude)
          latitude = (Math.min(...lats) + Math.max(...lats)) / 2
          longitude = (Math.min(...lngs) + Math.max(...lngs)) / 2
          if (markers.length === 1) {
            scale = 20
          } else {
            scale = 18
          }
        }
        this.setData({
          zoneList,
          markers,
          latitude,
          longitude,
          scale,
          filteredZones: [],
          showSuggest: false,
          loading: false,
        })
        wx.hideLoading()
      })
      .catch((e) => {
        const msg = (e && e.msg) || (e && e.message) || '加载失败'
        const raw = e && e.raw
        const code = raw && (raw.errno ?? raw.errCode ?? raw.errcode)
        const hint = code === -102
          ? '（-102：请将 baseUrl 改为电脑局域网 IP 并勾选不校验合法域名，或配置 request 合法域名）'
          : ''
        this.setData({
          loading: false,
          errMsg: msg + hint,
          markers: [],
          zoneList: [],
        })
        wx.hideLoading()
      })
  },

  onMarkerTap(e) {
    const id = e.detail && e.detail.markerId
    const zone = this.data.zoneList.find((z) => String(z.id) === String(id))
    if (zone) {
      this.setData({ selectedZone: zone })
      wx.showToast({
        title: zone.zoneName || '未命名',
        icon: 'none',
      })
    }
  },

  onMapTap() {
    this.setData({ selectedZone: null })
  },

  onSearchInput(e) {
    const keyword = (e && e.detail && e.detail.value) ? String(e.detail.value) : ''
    const trimmed = keyword.trim()
    const normalized = trimmed.toLowerCase()
    const filteredZones = normalized
      ? this.data.zoneList.filter((z) => {
        const name = (z.zoneName || '').toString().toLowerCase()
        return name.includes(normalized)
      }).slice(0, 10)
      : []

    this.setData({
      searchKeyword: keyword,
      filteredZones,
      showSuggest: Boolean(normalized),
    })
  },

  onSearchConfirm() {
    if (this.data.filteredZones.length === 1) {
      this.locateZoneById(this.data.filteredZones[0].id)
    }
  },

  onSearchClear() {
    this.setData({
      searchKeyword: '',
      filteredZones: [],
      showSuggest: false,
    })
  },

  onSelectZone(e) {
    const id = e && e.currentTarget && e.currentTarget.dataset && e.currentTarget.dataset.id
    this.locateZoneById(id)
  },

  locateZoneById(id) {
    const zone = this.data.zoneList.find((z) => String(z.id) === String(id))
    if (!zone) return

    const latitude = Number(zone.latitude)
    const longitude = Number(zone.longitude)
    this.setData({
      latitude,
      longitude,
      scale: 20,
      selectedZone: zone,
      showSuggest: false,
    })

    if (this.mapCtx && this.mapCtx.includePoints) {
      this.mapCtx.includePoints({
        points: [{ latitude, longitude }],
        padding: [120, 60, 120, 60],
      })
    }
  },
})
