<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getShowSchedulePage, getShowScheduleById, createShowSchedule, updateShowSchedule, deleteShowSchedule } from '../../api/show'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({
  pageNum: 1,
  pageSize: 10,
  showCode: '',
  showName: '',
  showDate: '',
  status: null,
  syncStatus: null,
})

const statusOptions = [
  { label: '正常', value: 0 },
  { label: '取消', value: 1 },
  { label: '调整', value: 2 },
]
const syncOptions = [
  { label: '未同步', value: 0 },
  { label: '已同步', value: 1 },
]

const formRef = ref(null)
const form = reactive({
  id: null,
  showCode: '',
  showName: '',
  showDate: '',
  startTime: '',
  endTime: '',
  status: 0,
  syncStatus: 0,
})
const formRules = {
  showCode: [{ required: true, message: '请输入节目编码', trigger: 'blur' }],
  showName: [{ required: true, message: '请输入节目名称', trigger: 'blur' }],
  showDate: [{ required: true, message: '请选择演出日期', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
}
const formLoading = ref(false)
const saveLoading = ref(false)

async function loadList() {
  loading.value = true
  try {
    const params = { ...query }
    if (!params.showCode) delete params.showCode
    if (!params.showName) delete params.showName
    if (!params.showDate) delete params.showDate
    if (params.status == null) delete params.status
    if (params.syncStatus == null) delete params.syncStatus
    const res = await getShowSchedulePage(params)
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
  query.showCode = ''
  query.showName = ''
  query.showDate = ''
  query.status = null
  query.syncStatus = null
  query.pageNum = 1
  loadList()
}

function assignForm(row) {
  form.id = row?.id ?? null
  form.showCode = row?.showCode ?? ''
  form.showName = row?.showName ?? ''
  form.showDate = row?.showDate ?? ''
  form.startTime = row?.startTime ?? ''
  form.endTime = row?.endTime ?? ''
  form.status = row?.status ?? 0
  form.syncStatus = row?.syncStatus ?? 0
}

function onAdd() {
  assignForm(null)
}

async function onEdit(row) {
  formLoading.value = true
  try {
    const res = await getShowScheduleById(row.id)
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
    const payload = {
      showCode: form.showCode,
      showName: form.showName,
      showDate: form.showDate,
      startTime: form.startTime,
      endTime: form.endTime,
      status: form.status,
    }
    if (form.id) {
      payload.id = form.id
      await updateShowSchedule(payload)
      ElMessage.success('修改成功')
    } else {
      await createShowSchedule(payload)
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
  await ElMessageBox.confirm('确定删除该日程？', '提示', { type: 'warning' }).catch(() => {})
  try {
    await deleteShowSchedule(row.id)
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
  <div class="show-schedule-manage full-screen">
    <el-row :gutter="16" class="full-height">
      <el-col :span="12" class="panel list-panel">
        <el-card shadow="never" class="card-full">
          <template #header>
            <div class="card-header">
              <span>演出日程列表</span>
              <el-button type="primary" size="small" @click="onAdd">新增日程</el-button>
            </div>
          </template>
          <div class="toolbar">
            <el-input v-model="query.showCode" placeholder="节目编码" clearable style="width: 130px" @keyup.enter="doSearch" />
            <el-input v-model="query.showName" placeholder="节目名称" clearable style="width: 130px" @keyup.enter="doSearch" />
            <el-date-picker
              v-model="query.showDate"
              type="date"
              placeholder="演出日期"
              value-format="YYYY-MM-DD"
              style="width: 140px"
            />
            <el-select v-model="query.status" placeholder="状态" clearable style="width: 110px">
              <el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" />
            </el-select>
            <el-select v-model="query.syncStatus" placeholder="同步状态" clearable style="width: 110px">
              <el-option v-for="s in syncOptions" :key="s.value" :label="s.label" :value="s.value" />
            </el-select>
            <el-button type="primary" @click="doSearch">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </div>
          <el-table
            :data="list"
            v-loading="loading"
            stripe
            size="small"
            height="calc(100vh - 280px)"
            class="compact-table"
          >
            <el-table-column prop="showName" label="节目名称" width="110" show-overflow-tooltip />
            <el-table-column prop="showDate" label="日期" width="110" />
            <el-table-column label="时间" width="150">
              <template #default="{ row }">
                <span>{{ row.startTime }} <span v-if="row.endTime">~ {{ row.endTime }}</span></span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="50">
              <template #default="{ row }">
                {{ statusOptions.find(s => s.value === row.status)?.label || row.status }}
              </template>
            </el-table-column>
            <el-table-column prop="syncStatus" label="同步" width="80">
              <template #default="{ row }">
                {{ row.syncStatus === 1 ? '已同步' : '未同步' }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right">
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
            <span>日程信息</span>
            <el-button v-if="form.id !== null" type="info" link size="small" @click="onCancelEdit">取消编辑</el-button>
          </template>
          <div v-loading="formLoading" class="form-wrap">
            <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px" class="form">
              <el-form-item label="节目编码" prop="showCode">
                <el-input v-model="form.showCode" placeholder="如：DOLPHIN_SHOW" />
              </el-form-item>
              <el-form-item label="节目名称" prop="showName">
                <el-input v-model="form.showName" placeholder="如：海豚馆" />
              </el-form-item>
              <el-form-item label="演出日期" prop="showDate">
                <el-date-picker
                  v-model="form.showDate"
                  type="date"
                  placeholder="选择日期"
                  value-format="YYYY-MM-DD"
                  style="width: 100%"
                />
              </el-form-item>
              <el-form-item label="开始时间" prop="startTime">
                <el-time-picker
                  v-model="form.startTime"
                  placeholder="选择开始时间"
                  value-format="HH:mm:ss"
                  style="width: 100%"
                />
              </el-form-item>
              <el-form-item label="结束时间" prop="endTime">
                <el-time-picker
                  v-model="form.endTime"
                  placeholder="可选"
                  value-format="HH:mm:ss"
                  style="width: 100%"
                />
              </el-form-item>
              <el-form-item label="状态" prop="status">
                <el-radio-group v-model="form.status">
                  <el-radio :value="0">正常</el-radio>
                  <el-radio :value="1">取消</el-radio>
                  <el-radio :value="2">调整</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="同步状态" prop="syncStatus">
                <span class="sync-status-readonly">{{ form.syncStatus === 1 ? '已同步' : '未同步' }}</span>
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
.show-schedule-manage.full-screen {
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
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.toolbar {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}
.compact-table :deep(.el-table__cell) {
  padding-top: 8px;
  padding-bottom: 8px;
  font-size: 13px;
}
.compact-table :deep(.cell) {
  white-space: nowrap;
}
.pagination {
  margin-top: 12px;
  justify-content: flex-end;
}
.form-wrap {
  min-height: 200px;
}
.form {
  max-width: 520px;
}
.sync-status-readonly {
  color: var(--el-text-color-regular);
}
</style>

