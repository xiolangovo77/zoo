<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getKnowledgePage, getKnowledgeById, createKnowledge, updateKnowledge, deleteKnowledge } from '../../api/knowledge'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, title: '', docType: null, syncStatus: null })
const formRef = ref(null)
const form = reactive({
  id: null,
  title: '',
  content: '',
  docType: 1,
  syncStatus: 0,
})
const formLoading = ref(false)
const saveLoading = ref(false)

const docTypeOptions = [
  { label: '园区规则', value: 1 },
  { label: '动物科普', value: 2 },
  { label: '常驻规定', value: 3 },
  { label: '其他', value: 4 },
]
const syncOptions = [
  { label: '未同步', value: 0 },
  { label: '已同步', value: 1 },
]

async function loadList() {
  loading.value = true
  try {
    const params = { ...query }
    if (params.docType == null) delete params.docType
    if (params.syncStatus == null) delete params.syncStatus
    const res = await getKnowledgePage(params)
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
  query.docType = null
  query.syncStatus = null
  query.pageNum = 1
  loadList()
}

function assignForm(row) {
  form.id = row?.id ?? null
  form.title = row?.title ?? ''
  form.content = row?.content ?? ''
  form.docType = row?.docType ?? 1
  form.syncStatus = row?.syncStatus ?? 0
}

function onAdd() {
  assignForm(null)
}

async function onEdit(row) {
  formLoading.value = true
  try {
    const res = await getKnowledgeById(row.id)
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
    const payload = { title: form.title, content: form.content, docType: form.docType }
    if (form.id) {
      payload.id = form.id
      await updateKnowledge(payload)
      ElMessage.success('修改成功')
    } else {
      payload.syncStatus = 0
      await createKnowledge(payload)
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
  await ElMessageBox.confirm('确定删除该文档？', '提示', { type: 'warning' }).catch(() => {})
  try {
    await deleteKnowledge(row.id)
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
  <div class="knowledge-manage full-screen">
    <el-row :gutter="16" class="full-height">
      <el-col :span="12" class="panel list-panel">
        <el-card shadow="never" class="card-full">
          <template #header>
            <div class="card-header">
              <span>知识库文档列表</span>
              <el-button type="primary" size="small" @click="onAdd">新增文档</el-button>
            </div>
          </template>
          <div class="toolbar">
            <el-input v-model="query.title" placeholder="标题" clearable style="width: 160px" @keyup.enter="doSearch" />
            <el-select v-model="query.docType" placeholder="类型" clearable style="width: 120px">
              <el-option v-for="d in docTypeOptions" :key="d.value" :label="d.label" :value="d.value" />
            </el-select>
            <el-select v-model="query.syncStatus" placeholder="同步状态" clearable style="width: 110px">
              <el-option v-for="s in syncOptions" :key="s.value" :label="s.label" :value="s.value" />
            </el-select>
            <el-button type="primary" @click="doSearch">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </div>
          <el-table :data="list" v-loading="loading" stripe height="calc(100vh - 280px)">
            <el-table-column prop="title" label="标题" min-width="140" show-overflow-tooltip />
            <el-table-column prop="docType" label="类型" width="100">
              <template #default="{ row }">
                {{ docTypeOptions.find(d => d.value === row.docType)?.label || row.docType }}
              </template>
            </el-table-column>
            <el-table-column prop="syncStatus" label="同步" width="80">
              <template #default="{ row }">
                {{ row.syncStatus === 1 ? '已同步' : '未同步' }}
              </template>
            </el-table-column>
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
            <span>文档信息</span>
            <el-button v-if="form.id !== null" type="info" link size="small" @click="onCancelEdit">取消编辑</el-button>
          </template>
          <div v-loading="formLoading" class="form-wrap">
            <el-form ref="formRef" :model="form" label-width="90px" class="form">
              <el-form-item label="标题" prop="title" required>
                <el-input v-model="form.title" placeholder="如：10月1日海豚表演时间更改" />
              </el-form-item>
              <el-form-item label="类型" prop="docType">
                <el-select v-model="form.docType" placeholder="请选择" style="width: 100%">
                  <el-option v-for="d in docTypeOptions" :key="d.value" :label="d.label" :value="d.value" />
                </el-select>
              </el-form-item>
              <el-form-item label="同步状态" prop="syncStatus">
                <span class="sync-status-readonly">{{ form.syncStatus === 1 ? '已同步' : '未同步' }}</span>
              </el-form-item>
              <el-form-item label="内容" prop="content">
                <el-input v-model="form.content" type="textarea" :rows="12" placeholder="具体的规则或通知文本" />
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
.knowledge-manage.full-screen {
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
