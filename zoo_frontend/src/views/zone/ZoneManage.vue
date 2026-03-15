<script setup>
import { ref, reactive, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getZonePage, getZoneById, getZoneList, createZone, updateZone, deleteZone, mapSuggestion } from '../../api/zone'

const TENCENT_MAP_KEY = 'RTDBZ-EFHHQ-FU65X-BCSUF-DBUI5-4EFSN'
const DEFAULT_CENTER = { lat: 39.908823, lng: 116.397470 } // 北京

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, zoneName: '' })
const formRef = ref(null)
const form = reactive({
  id: null,
  zoneName: '',
  longitude: null,
  latitude: null,
})
const formLoading = ref(false)
const saveLoading = ref(false)

// 地图相关
const mapContainerRef = ref(null)
const mapInstance = ref(null)
const zoneListForMap = ref([])
const editOriginal = ref(null)
const mapReady = ref(false)
const mapLoadError = ref(null)
const mapSearchKeyword = ref('')
const mapSearchLoading = ref(false)
// 地图右键菜单：获取经纬度
const showContextMenu = ref(false)
const contextMenuPosition = ref({ x: 0, y: 0 })
const contextMenuLatLng = ref({ lat: null, lng: null })
// 使用内联 SVG 避免外链图片加载失败（原腾讯 demo 图可能失效）
const DEFAULT_MARKER_ICON = "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 36'%3E%3Cpath fill='%23209eeb' stroke='%23fff' stroke-width='1.5' d='M12 0C5.4 0 0 5.4 0 12c0 9 12 24 12 24s12-15 12-24C24 5.4 18.6 0 12 0zm0 17a5 5 0 1 1 0-10 5 5 0 0 1 0 10z'/%3E%3C/svg%3E"
let zonesMarkerLayer = null
let zoneLabelsLayer = null
let selectedMarkerLayer = null
let originalMarkerLayer = null
let sharedInfoWindow = null

function loadScript(src) {
  return new Promise((resolve, reject) => {
    if (document.querySelector(`script[src*="map.qq.com"]`)) {
      if (window.TMap) return resolve()
      const check = setInterval(() => {
        if (window.TMap) { clearInterval(check); resolve() }
      }, 50)
      return
    }
    const script = document.createElement('script')
    script.src = src
    script.async = true
    script.onload = () => {
      const t = setInterval(() => {
        if (window.TMap) { clearInterval(t); resolve() }
      }, 50)
    }
    script.onerror = () => reject(new Error('腾讯地图脚本加载失败，请检查网络或密钥'))
    document.head.appendChild(script)
  })
}

async function ensureMapScript() {
  await loadScript(`https://map.qq.com/api/gljs?v=1.exp&key=${TENCENT_MAP_KEY}`)
}

function clearAllMarkers() {
  if (zonesMarkerLayer) {
    zonesMarkerLayer.setGeometries([])
  }
  if (zoneLabelsLayer) {
    zoneLabelsLayer.setGeometries([])
  }
  if (selectedMarkerLayer) {
    selectedMarkerLayer.setGeometries([])
  }
  if (originalMarkerLayer) {
    originalMarkerLayer.setGeometries([])
  }
}

/** 地图定位并锁定到指定区域标点（用于点击列表编辑时） */
function focusMapOnZone(zone) {
  if (!mapInstance.value || !window.TMap || !zone || zone.latitude == null || zone.longitude == null) return
  const TMap = window.TMap
  const center = new TMap.LatLng(Number(zone.latitude), Number(zone.longitude))
  mapInstance.value.setCenter(center)
  mapInstance.value.setZoom(16)
}

/** 根据当前所有区域计算视野并让地图显示包含所有区域的最小范围 */
function fitMapToAllZones() {
  if (!mapInstance.value || !window.TMap) return
  const points = zoneListForMap.value
    .filter(z => z.longitude != null && z.latitude != null)
    .map(z => ({ lat: Number(z.latitude), lng: Number(z.longitude) }))
  if (points.length === 0) return
  const TMap = window.TMap
  if (points.length === 1) {
    mapInstance.value.setCenter(new TMap.LatLng(points[0].lat, points[0].lng))
    mapInstance.value.setZoom(14)
    return
  }
  const minLat = Math.min(...points.map(p => p.lat))
  const maxLat = Math.max(...points.map(p => p.lat))
  const minLng = Math.min(...points.map(p => p.lng))
  const maxLng = Math.max(...points.map(p => p.lng))
  const sw = new TMap.LatLng(minLat, minLng)
  const ne = new TMap.LatLng(maxLat, maxLng)
  const bounds = new TMap.LatLngBounds(sw, ne)
  mapInstance.value.fitBounds(bounds, { padding: 50, maxZoom: 16 })
}

function addMarkersForAllZones() {
  if (!mapInstance.value || !window.TMap) return
  const TMap = window.TMap
  const zonesWithPos = zoneListForMap.value.filter(z => z.longitude != null && z.latitude != null)
  const geometries = zonesWithPos.map((zone, i) => ({
    id: 'zone-' + (zone.id ?? i),
    styleId: 'zone',
    position: new TMap.LatLng(Number(zone.latitude), Number(zone.longitude)),
    properties: { name: zone.zoneName || '未命名', zoneId: zone.id },
  }))
  if (!zonesMarkerLayer) {
    zonesMarkerLayer = new TMap.MultiMarker({
      map: mapInstance.value,
      styles: {
        zone: new TMap.MarkerStyle({
          width: 25,
          height: 35,
          anchor: { x: 12, y: 35 },
          src: DEFAULT_MARKER_ICON,
        }),
      },
      geometries,
    })
    zonesMarkerLayer.on('click', (ev) => {
      const props = ev.geometry?.properties || {}
      const zoneId = props.zoneId
      const zone = zoneListForMap.value.find(z => z.id === zoneId)
      if (zone) {
        assignForm(zone)
        editOriginal.value = {
          longitude: zone.longitude,
          latitude: zone.latitude,
          zoneName: zone.zoneName,
        }
        refreshMapMarkers()
      }
      const name = props.name || '未命名'
      const lat = ev.geometry.position.getLat()
      const lng = ev.geometry.position.getLng()
      if (sharedInfoWindow) sharedInfoWindow.close()
      sharedInfoWindow = new TMap.InfoWindow({
        map: mapInstance.value,
        position: ev.geometry.position,
        content: `<div style="padding:4px 8px;min-width:120px;">${escapeHtml(name)}<br/>经度: ${lng.toFixed(6)}<br/>纬度: ${lat.toFixed(6)}</div>`,
      })
      sharedInfoWindow.open()
    })
  } else {
    zonesMarkerLayer.setGeometries(geometries)
  }
  // 区域名称标签层：每个标点下方显示区域名
  const labelGeometries = zonesWithPos.map((zone, i) => ({
    id: 'label-' + (zone.id ?? i),
    styleId: 'zoneLabel',
    position: new TMap.LatLng(Number(zone.latitude), Number(zone.longitude)),
    content: zone.zoneName || '未命名',
  }))
  if (!zoneLabelsLayer) {
    zoneLabelsLayer = new TMap.MultiLabel({
      map: mapInstance.value,
      styles: {
        zoneLabel: new TMap.LabelStyle({
          color: '#333',
          size: 12,
          offset: { x: 0, y: 20 },
          alignment: 'center',
          verticalAlignment: 'top',
        }),
      },
      geometries: labelGeometries,
    })
  } else {
    zoneLabelsLayer.setGeometries(labelGeometries)
  }
}

function escapeHtml(str) {
  const div = document.createElement('div')
  div.textContent = str
  return div.innerHTML
}

const SELECTED_MARKER_ID = 'selected'

function drawSelectedMarker(lng, lat) {
  if (!mapInstance.value || !window.TMap) return
  const TMap = window.TMap
  const pos = new TMap.LatLng(lat, lng)
  // 每次使用新 id 强制 SDK 刷新标点位置，避免同 id 时位置不更新
  const geometry = { id: `${SELECTED_MARKER_ID}-${Date.now()}`, styleId: 'selected', position: pos }
  if (!selectedMarkerLayer) {
    selectedMarkerLayer = new TMap.MultiMarker({
      map: mapInstance.value,
      styles: {
        selected: new TMap.MarkerStyle({
          width: 25,
          height: 35,
          anchor: { x: 12, y: 35 },
          src: DEFAULT_MARKER_ICON,
        }),
      },
      geometries: [geometry],
    })
  } else {
    selectedMarkerLayer.setGeometries([])
    selectedMarkerLayer.setGeometries([geometry])
  }
}

function drawOriginalEditMarker(lng, lat, zoneName) {
  if (!mapInstance.value || !window.TMap) return
  const TMap = window.TMap
  const pos = new TMap.LatLng(lat, lng)
  if (!originalMarkerLayer) {
    originalMarkerLayer = new TMap.MultiMarker({
      map: mapInstance.value,
      styles: {
        original: new TMap.MarkerStyle({
          width: 25,
          height: 35,
          anchor: { x: 12, y: 35 },
          src: DEFAULT_MARKER_ICON,
        }),
      },
      geometries: [{ id: 'original', styleId: 'original', position: pos, properties: { name: zoneName } }],
    })
  } else {
    originalMarkerLayer.setGeometries([{ id: 'original', styleId: 'original', position: pos, properties: { name: zoneName } }])
  }
}

async function loadZoneListForMap() {
  try {
    const res = await getZoneList()
    const data = res?.data ?? res
    const raw = Array.isArray(data) ? data : (data?.list ?? data?.records ?? data?.data ?? [])
    zoneListForMap.value = Array.isArray(raw) ? raw : []
  } catch (e) {
    zoneListForMap.value = []
  }
}

// 地图关键词搜索并定位
async function onMapSearch() {
  const keyword = (mapSearchKeyword.value || '').trim()
  if (!keyword) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  if (!mapInstance.value || !window.TMap) {
    ElMessage.warning('地图未就绪')
    return
  }
  mapSearchLoading.value = true
  try {
    const res = await mapSuggestion({ keyword, region: '全国' })
    const data = res?.data ?? res
    if (data?.status !== 0 && data?.status != null) {
      ElMessage.warning(data?.message || '搜索失败')
      return
    }
    const list = data?.data ?? data?.result ?? []
    if (!list.length) {
      ElMessage.warning('未找到相关地点')
      return
    }
    const first = list[0]
    const lat = first.location?.lat ?? first.latitude
    const lng = first.location?.lng ?? first.longitude
    if (lat == null || lng == null) {
      ElMessage.warning('该地点无坐标信息')
      return
    }
    const TMap = window.TMap
    const center = new TMap.LatLng(Number(lat), Number(lng))
    mapInstance.value.setCenter(center)
    mapInstance.value.setZoom(16)
    form.latitude = Math.round(Number(lat) * 1e6) / 1e6
    form.longitude = Math.round(Number(lng) * 1e6) / 1e6
    drawSelectedMarker(Number(lng), Number(lat))
    ElMessage.success(`已定位到：${first.title ?? first.name ?? keyword}`)
  } catch (e) {
    ElMessage.error(e?.message || '搜索失败')
  } finally {
    mapSearchLoading.value = false
  }
}

function refreshMapMarkers() {
  if (!mapInstance.value) return
  clearAllMarkers()
  addMarkersForAllZones()
  if (form.id != null && editOriginal.value) {
    const o = editOriginal.value
    drawOriginalEditMarker(Number(o.longitude), Number(o.latitude), o.zoneName)
  }
  if (form.longitude != null && form.latitude != null) {
    drawSelectedMarker(Number(form.longitude), Number(form.latitude))
  }
}

async function initMap() {
  if (!mapContainerRef.value) return
  await ensureMapScript()
  const TMap = window.TMap
  if (!TMap) return
  const center = new TMap.LatLng(DEFAULT_CENTER.lat, DEFAULT_CENTER.lng)
  const container = mapContainerRef.value
  const containerId = container.id || 'tmap-zone-container'
  if (!container.id) container.id = containerId
  mapInstance.value = new TMap.Map(containerId, {
    center,
    zoom: 14,
  })
  await nextTick()
  await loadZoneListForMap()
  addMarkersForAllZones()
  fitMapToAllZones()
  mapReady.value = true
}

async function loadList() {
  loading.value = true
  try {
    const res = await getZonePage(query)
    const data = res?.data ?? res
    list.value = data?.records ?? []
    total.value = data?.total ?? 0
  } catch (e) {
    ElMessage.error(e?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

function doSearch() {
  query.pageNum = 1
  loadList()
}

function resetSearch() {
  query.zoneName = ''
  query.pageNum = 1
  loadList()
}

function assignForm(row) {
  form.id = row?.id ?? null
  form.zoneName = row?.zoneName ?? ''
  form.longitude = row?.longitude ?? null
  form.latitude = row?.latitude ?? null
}

function onAdd() {
  assignForm(null)
  clearAllMarkers()
  addMarkersForAllZones()
}

async function onEdit(row) {
  formLoading.value = true
  editOriginal.value = null
  try {
    const res = await getZoneById(row.id)
    const data = res?.data ?? res
    assignForm(data)
    editOriginal.value = {
      longitude: data.longitude,
      latitude: data.latitude,
      zoneName: data.zoneName,
    }
    await loadZoneListForMap()
    refreshMapMarkers()
    focusMapOnZone(data)
  } catch (e) {
    ElMessage.error(e?.message || '加载详情失败')
  } finally {
    formLoading.value = false
  }
}

async function onSave() {
  await formRef.value?.validate().catch(() => {})
  saveLoading.value = true
  try {
    const payload = { zoneName: form.zoneName, longitude: form.longitude, latitude: form.latitude }
    if (form.id) {
      payload.id = form.id
      await updateZone(payload)
      ElMessage.success('修改成功')
    } else {
      await createZone(payload)
      ElMessage.success('新增成功')
    }
    window.location.reload()
  } catch (e) {
    ElMessage.error(e?.message || '保存失败')
  } finally {
    saveLoading.value = false
  }
}

function onCancelEdit() {
  assignForm(null)
  editOriginal.value = null
  refreshMapMarkers()
}

// 右键菜单：获取经纬度（编辑模式更新当前表单；普通模式更新表单后用户输入区域名称可保存）
function onContextMenuGetLatLng() {
  const { lat, lng } = contextMenuLatLng.value
  if (lat == null || lng == null) return
  const latRounded = Math.round(lat * 1e6) / 1e6
  const lngRounded = Math.round(lng * 1e6) / 1e6
  form.latitude = latRounded
  form.longitude = lngRounded
  closeContextMenu()
  // 先移除旧蓝色标点图层再新建，确保第二次点击时标点移动到新位置
  if (selectedMarkerLayer) {
    try {
      if (typeof selectedMarkerLayer.setMap === 'function') {
        selectedMarkerLayer.setMap(null)
      } else {
        selectedMarkerLayer.setGeometries([])
      }
    } catch (_) {}
    selectedMarkerLayer = null
  }
  nextTick(() => {
    drawSelectedMarker(lngRounded, latRounded)
  })
  ElMessage.success('已更新经纬度')
}

function closeContextMenu() {
  showContextMenu.value = false
}

// 地图空白处右键：显示“获取经纬度”菜单（用容器坐标转经纬度，因 GL 版无 rightclick 事件）
function onMapContextMenu(ev) {
  if (!mapInstance.value || !mapContainerRef.value) return
  const rect = mapContainerRef.value.getBoundingClientRect()
  const x = ev.clientX - rect.left
  const y = ev.clientY - rect.top
  const TMap = window.TMap
  if (!TMap) return
  const point = new TMap.Point(x, y)
  const latLng = mapInstance.value.unprojectFromContainer(point)
  if (!latLng) return
  const lat = latLng.getLat()
  const lng = latLng.getLng()
  contextMenuLatLng.value = { lat, lng }
  contextMenuPosition.value = { x: ev.clientX, y: ev.clientY }
  showContextMenu.value = true
}

async function onDelete(row) {
  try {
    await ElMessageBox.confirm('确定删除该区域？', '提示', { type: 'warning' })
  } catch {
    return // 用户点击了取消，不执行删除
  }
  try {
    await deleteZone(row.id)
    window.location.reload()
  } catch (e) {
    ElMessage.error(e?.message || '删除失败')
  }
}

watch(mapReady, (ready) => {
  if (ready) refreshMapMarkers()
})

onMounted(async () => {
  loadList()
  mapLoadError.value = null
  try {
    await initMap()
  } catch (e) {
    console.error('地图初始化失败:', e)
    mapLoadError.value = e?.message || '地图加载失败'
    ElMessage.error(mapLoadError.value)
  }
})

onUnmounted(() => {
  clearAllMarkers()
  mapInstance.value = null
})
</script>

<template>
  <div class="zone-manage full-screen">
    <el-row :gutter="16" class="full-height">
      <el-col :span="12" class="panel list-panel">
        <el-card shadow="never" class="card-full">
          <template #header>
            <span>园区区域列表</span>
          </template>
          <div class="toolbar">
            <el-input v-model="query.zoneName" placeholder="区域名称" clearable style="width: 180px" @keyup.enter="doSearch" />
            <el-button type="primary" @click="doSearch">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </div>
          <el-table :data="list" v-loading="loading" stripe height="calc(100vh - 280px)">
            <el-table-column prop="zoneName" label="区域名称" min-width="120" />
            <el-table-column prop="longitude" label="经度" min-width="120" class-name="col-no-wrap" />
            <el-table-column prop="latitude" label="纬度" min-width="120" class-name="col-no-wrap" />
            <el-table-column label="操作" width="140" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="onEdit(row)">编辑</el-button>
                <el-button type="danger" link size="small" @click="onDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            v-model:current-page="query.pageNum"
            v-model:page-size="query.pageSize"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            class="pagination"
            @current-change="loadList"
            @size-change="loadList"
          />
        </el-card>
      </el-col>
      <el-col :span="12" class="panel form-panel">
        <el-card shadow="never" class="card-full">
          <template #header>
            <span>区域信息</span>
            <el-button v-if="form.id !== null" type="info" link size="small" @click="onCancelEdit">取消编辑</el-button>
          </template>
          <div class="map-search-bar">
            <el-input
              v-model="mapSearchKeyword"
              placeholder="输入地点关键词进行定位，如：北京动物园、天安门"
              clearable
              class="map-search-input"
              @keyup.enter="onMapSearch"
            />
            <el-button type="primary" :loading="mapSearchLoading" @click="onMapSearch">搜索定位</el-button>
          </div>
          <div class="map-wrap">
            <div
              ref="mapContainerRef"
              id="tmap-zone-container"
              class="map-container"
              @contextmenu.prevent="onMapContextMenu"
            />
            <div v-if="!mapReady" class="map-mask">{{ mapLoadError || '地图加载中...' }}</div>
          </div>
          <!-- 地图右键菜单：获取经纬度 -->
          <Teleport to="body">
            <div
              v-if="showContextMenu"
              class="map-context-menu-overlay"
              @click="closeContextMenu"
            >
              <div
                class="map-context-menu"
                :style="{ left: contextMenuPosition.x + 'px', top: contextMenuPosition.y + 'px' }"
                @click.stop
              >
                <div class="map-context-menu-item" @click="onContextMenuGetLatLng">获取经纬度</div>
              </div>
            </div>
          </Teleport>
          <div v-loading="formLoading" class="form-wrap">
            <el-form ref="formRef" :model="form" label-width="90px" class="form">
              <el-form-item label="区域名称" prop="zoneName" required>
                <el-input v-model="form.zoneName" placeholder="如：猛兽区、极地馆" />
              </el-form-item>
              <el-form-item label="经度" prop="longitude">
                <el-input-number v-model="form.longitude" :precision="6" :step="0.01" placeholder="可搜索定位或手动输入" style="width: 100%" />
              </el-form-item>
              <el-form-item label="纬度" prop="latitude">
                <el-input-number v-model="form.latitude" :precision="6" :step="0.01" placeholder="可搜索定位或手动输入" style="width: 100%" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="saveLoading" @click="onSave">保存</el-button>
                <el-button @click="onCancelEdit">取消</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.zone-manage.full-screen {
  height: calc(100vh - 100px);
  margin: -16px;
  padding: 16px;
}
.full-height {
  height: 100%;
}
.panel {
  height: 100%;
}
.card-full {
  height: 100%;
  display: flex;
  flex-direction: column;
}
.card-full :deep(.el-card__body) {
  flex: 1;
  overflow: auto;
  display: flex;
  flex-direction: column;
}
.toolbar {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}
.pagination {
  margin-top: 12px;
  justify-content: flex-end;
}
.map-search-bar {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
  align-items: center;
}
.map-search-input {
  flex: 1;
  min-width: 0;
}
.map-wrap {
  position: relative;
  width: 100%;
  height: 320px;
  min-height: 320px;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 16px;
}
.map-container {
  width: 100%;
  height: 100%;
  background: #f0f0f0;
}
.map-mask {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  color: #999;
}
.form-wrap {
  min-height: 120px;
}
.form {
  max-width: 420px;
}

/* 经度/纬度列不换行 */
:deep(.col-no-wrap) {
  white-space: nowrap;
}

/* 地图右键菜单 */
.map-context-menu-overlay {
  position: fixed;
  inset: 0;
  z-index: 9999;
}
.map-context-menu {
  position: fixed;
  min-width: 120px;
  padding: 4px 0;
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.15);
  transform: translate(4px, 4px);
}
.map-context-menu-item {
  padding: 8px 16px;
  font-size: 14px;
  color: #303133;
  cursor: pointer;
}
.map-context-menu-item:hover {
  background: #f5f7fa;
  color: #409eff;
}
</style>
