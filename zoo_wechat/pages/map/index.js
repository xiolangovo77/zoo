// 园区地图：与 zoo_frontend 一致使用腾讯地图（小程序内置 map 组件在国内为腾讯地图）
const { request } = require('../../utils/request')

// 默认中心（与前端 ZoneManage.vue 一致：北京）
const DEFAULT_LATITUDE = 39.908823
const DEFAULT_LONGITUDE = 116.397470
const DEFAULT_SCALE = 14

Page({
  data: {
    latitude: DEFAULT_LATITUDE,
    longitude: DEFAULT_LONGITUDE,
    scale: DEFAULT_SCALE,
    markers: [],
    zoneList: [],
    loading: true,
    errMsg: '',
    selectedZone: null,
  },

  onLoad() {
    this.loadZones()
  },

  onPullDownRefresh() {
    this.loadZones().then(() => wx.stopPullDownRefresh())
  },

  loadZones() {
    this.setData({ loading: true, errMsg: '' })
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
          title: z.zoneName || '未命名',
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
            scale = 16
          } else {
            scale = 14
          }
        }
        this.setData({
          zoneList,
          markers,
          latitude,
          longitude,
          scale,
          loading: false,
        })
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
})
