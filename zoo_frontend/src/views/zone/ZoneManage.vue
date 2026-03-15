<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getZonePage, getZoneById, createZone, updateZone, deleteZone } from '../../api/zone'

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
}

async function onEdit(row) {
  formLoading.value = true
  try {
    const res = await getZoneById(row.id)
    const data = res?.data ?? res
    assignForm(data)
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
    loadList()
    assignForm(null)
  } catch (e) {
    ElMessage.error(e?.message || '保存失败')
  } finally {
    saveLoading.value = false
  }
}

function onCancelEdit() {
  assignForm(null)
}

async function onDelete(row) {
  await ElMessageBox.confirm('确定删除该区域？', '提示', { type: 'warning' }).catch(() => {})
  try {
    await deleteZone(row.id)
    ElMessage.success('删除成功')
    if (form.id === row.id) assignForm(null)
    loadList()
  } catch (e) {
    ElMessage.error(e?.message || '删除失败')
  }
}

onMounted(loadList)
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
            <el-table-column prop="longitude" label="经度" width="100" />
            <el-table-column prop="latitude" label="纬度" width="100" />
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
          <div v-loading="formLoading" class="form-wrap">
            <el-form ref="formRef" :model="form" label-width="90px" class="form">
              <el-form-item label="区域名称" prop="zoneName" required>
                <el-input v-model="form.zoneName" placeholder="如：猛兽区、极地馆" />
              </el-form-item>
              <el-form-item label="经度" prop="longitude">
                <el-input-number v-model="form.longitude" :precision="6" :step="0.01" placeholder="区域中心经度" style="width: 100%" />
              </el-form-item>
              <el-form-item label="纬度" prop="latitude">
                <el-input-number v-model="form.latitude" :precision="6" :step="0.01" placeholder="区域中心纬度" style="width: 100%" />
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
.form-wrap {
  min-height: 200px;
}
.form {
  max-width: 420px;
}
</style>
