<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getShowNoticePage, getShowNoticeById, createShowNotice, updateShowNotice, deleteShowNotice } from '../../api/show'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({
  pageNum: 1,
  pageSize: 10,
  title: '',
  level: null,
  status: null,
  showCode: '',
  syncStatus: null,
})

const levelOptions = [
  { label: '普通', value: 1 },
  { label: '重要', value: 2 },
  { label: '紧急', value: 3 },
]

const statusOptions = [
  { label: '禁用', value: 0 },
  { label: '启用', value: 1 },
]
const syncOptions = [
  { label: '未同步', value: 0 },
  { label: '已同步', value: 1 },
]

const formRef = ref(null)
const form = reactive({
  id: null,
  title: '',
  content: '',
  level: 1,
  showCode: '',
  startTime: '',
  endTime: '',
  status: 1,
  syncStatus: 0,
})
const formRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择生效时间', trigger: 'change' }],
}
const formLoading = ref(false)
const saveLoading = ref(false)

async function loadList() {
  loading.value = true
  try {
    const params = { ...query }
    if (!params.title) delete params.title
    if (!params.showCode) delete params.showCode
    if (params.level == null) delete params.level
    if (params.status == null) delete params.status
    if (params.syncStatus == null) delete params.syncStatus
    const res = await getShowNoticePage(params)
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
  query.title = ''
  query.showCode = ''
  query.level = null
  query.status = null
  query.syncStatus = null
  query.pageNum = 1
  loadList()
}

function assignForm(row) {
  form.id = row?.id ?? null
  form.title = row?.title ?? ''
  form.content = row?.content ?? ''
  form.level = row?.level ?? 1
  form.showCode = row?.showCode ?? ''
  form.startTime = row?.startTime ?? ''
  form.endTime = row?.endTime ?? ''
  form.status = row?.status ?? 1
  form.syncStatus = row?.syncStatus ?? 0
}

function onAdd() {
  assignForm(null)
}

async function onEdit(row) {
  formLoading.value = true
  try {
    const res = await getShowNoticeById(row.id)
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
      title: form.title,
      content: form.content,
      level: form.level,
      showCode: form.showCode,
      startTime: form.startTime,
      endTime: form.endTime,
      status: form.status,
    }
    if (form.id) {
      payload.id = form.id
      await updateShowNotice(payload)
      ElMessage.success('修改成功')
    } else {
      await createShowNotice(payload)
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
  await ElMessageBox.confirm('确定删除该通知？', '提示', { type: 'warning' }).catch(() => {})
  try {
    await deleteShowNotice(row.id)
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
  <div class="show-notice-manage full-screen">
    <el-row :gutter="16" class="full-height">
      <el-col :span="12" class="panel list-panel">
        <el-card shadow="never" class="card-full">
          <template #header>
            <div class="card-header">
              <span>通知列表</span>
              <el-button type="primary" size="small" @click="onAdd">新增通知</el-button>
            </div>
          </template>
          <div class="toolbar">
            <el-input v-model="query.title" placeholder="标题" clearable style="width: 140px" @keyup.enter="doSearch" />
            <el-input v-model="query.showCode" placeholder="节目编码" clearable style="width: 130px" @keyup.enter="doSearch" />
            <el-select v-model="query.level" placeholder="级别" clearable style="width: 110px">
              <el-option v-for="l in levelOptions" :key="l.value" :label="l.label" :value="l.value" />
            </el-select>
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
            <el-table-column prop="title" label="标题" min-width="160" show-overflow-tooltip />
            <el-table-column prop="level" label="级别" width="70">
              <template #default="{ row }">
                {{ levelOptions.find(l => l.value === row.level)?.label || row.level }}
              </template>
            </el-table-column>
            <el-table-column label="时间范围" min-width="150">
              <template #default="{ row }">
                <div class="time-range-cell">
                  <div>{{ row.startTime }}</div>
                  <div v-if="row.endTime">~ {{ row.endTime }}</div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="50">
              <template #default="{ row }">
                {{ row.status === 1 ? '启用' : '禁用' }}
              </template>
            </el-table-column>
            <el-table-column prop="syncStatus" label="同步" width="60">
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
            <span>通知信息</span>
            <el-button v-if="form.id !== null" type="info" link size="small" @click="onCancelEdit">取消编辑</el-button>
          </template>
          <div v-loading="formLoading" class="form-wrap">
            <el-form ref="formRef" :model="form" :rules="formRules" label-width="100px" class="form">
              <el-form-item label="标题" prop="title">
                <el-input v-model="form.title" placeholder="如：国庆期间海豚馆演出时间调整" />
              </el-form-item>
              <el-form-item label="节目编码" prop="showCode">
                <el-input v-model="form.showCode" placeholder="可选，如：DOLPHIN_SHOW" />
              </el-form-item>
              <el-form-item label="级别" prop="level">
                <el-radio-group v-model="form.level">
                  <el-radio :value="1">普通</el-radio>
                  <el-radio :value="2">重要</el-radio>
                  <el-radio :value="3">紧急</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="生效时间" prop="startTime">
                <el-date-picker
                  v-model="form.startTime"
                  type="datetime"
                  placeholder="选择生效时间"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  style="width: 100%"
                />
              </el-form-item>
              <el-form-item label="失效时间" prop="endTime">
                <el-date-picker
                  v-model="form.endTime"
                  type="datetime"
                  placeholder="可选，留空表示长期有效"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  style="width: 100%"
                />
              </el-form-item>
              <el-form-item label="内容" prop="content">
                <el-input
                  v-model="form.content"
                  type="textarea"
                  :rows="8"
                  placeholder="具体通知内容，如：因节假日客流增大，10月1日海豚表演时间更改..."
                />
              </el-form-item>
              <el-form-item label="状态" prop="status">
                <el-radio-group v-model="form.status">
                  <el-radio :value="1">启用</el-radio>
                  <el-radio :value="0">禁用</el-radio>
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
.show-notice-manage.full-screen {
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
  padding-top: 6px;
  padding-bottom: 6px;
  font-size: 13px;
}
.compact-table :deep(.cell) {
  white-space: nowrap;
}
.time-range-cell {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
}
.pagination {
  margin-top: 12px;
  justify-content: flex-end;
}
.form-wrap {
  min-height: 200px;
}
.form {
  max-width: 540px;
}
.sync-status-readonly {
  color: var(--el-text-color-regular);
}
</style>

