<script setup>
import { ref, reactive, computed, onMounted, watch, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { marked } from 'marked'
import { getAnimalPage, getAnimalById, createAnimal, updateAnimal, deleteAnimal } from '../../api/animal'
import { getZoneList } from '../../api/zone'
import { uploadFile } from '../../api/upload'
import { streamAnimalScience } from '../../api/ai'

// 科普简介的 Markdown 渲染结果（用于预览）
const descriptionHtml = computed(() => {
  const raw = (form.description || '').trim()
  if (!raw) return ''
  try {
    return marked.parse(raw)
  } catch {
    return raw
  }
})

const zoneOptions = ref([])
const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, name: '', species: '', zoneId: null, status: null })
const formRef = ref(null)
const descEditActive = ref(false) // 聚焦时显示科普原文，失焦时显示预览
const descInputRef = ref(null)

const form = reactive({
  id: null,
  name: '',
  species: '',
  zoneId: null,
  status: 1,
  feedingTime: '',
  description: '',
  imageUrl: '',
})
const formLoading = ref(false)
const saveLoading = ref(false)
const aiLoading = ref(false)
const aiCancel = ref(null)
const formRules = {
  name: [{ required: true, message: '请输入动物名称', trigger: 'blur' }],
}

const statusOptions = [
  { label: '正常展出', value: 1 },
  { label: '休息/闭馆', value: 0 },
]

async function loadZones() {
  try {
    const res = await getZoneList()
    zoneOptions.value = (res?.data ?? res) || []
  } catch (_) {}
}

async function loadList() {
  loading.value = true
  try {
    const params = { ...query }
    if (params.zoneId == null) delete params.zoneId
    if (params.status == null) delete params.status
    const res = await getAnimalPage(params)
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
  query.name = ''
  query.species = ''
  query.zoneId = null
  query.status = null
  query.pageNum = 1
  loadList()
}

function assignForm(row) {
  form.id = row?.id ?? null
  form.name = row?.name ?? ''
  form.species = row?.species ?? ''
  form.zoneId = row?.zoneId ?? null
  form.status = row?.status ?? 1
  form.feedingTime = row?.feedingTime ?? ''
  form.description = row?.description ?? ''
  form.imageUrl = row?.imageUrl ?? ''
}

function onAdd() {
  assignForm(null)
}

async function onEdit(row) {
  formLoading.value = true
  try {
    const res = await getAnimalById(row.id)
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
      name: form.name,
      species: form.species,
      zoneId: form.zoneId,
      status: form.status,
      feedingTime: form.feedingTime,
      description: form.description,
      imageUrl: form.imageUrl,
    }
    if (form.id) {
      payload.id = form.id
      await updateAnimal(payload)
      ElMessage.success('修改成功')
    } else {
      await createAnimal(payload)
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
  await ElMessageBox.confirm('确定删除该动物？', '提示', { type: 'warning' }).catch(() => {})
  try {
    await deleteAnimal(row.id)
    ElMessage.success('删除成功')
    if (form.id === row.id) assignForm(null)
    loadList()
  } catch (e) {
    ElMessage.error(e?.message || '删除失败')
  }
}

async function onUpload({ file }) {
  try {
    const res = await uploadFile(file)
    const url = res?.data ?? res
    form.imageUrl = url || ''
    ElMessage.success('上传成功')
  } catch (e) {
    ElMessage.error(e?.message || '上传失败')
  }
}

function onAiGenerate() {
  const name = (form.name || '').trim()
  if (!name) {
    ElMessage.warning('请先填写动物名称')
    return
  }
  if (aiCancel.value) aiCancel.value()
  aiLoading.value = true
  form.description = ''
  aiCancel.value = streamAnimalScience(
    name,
    (chunk) => {
      form.description = (form.description || '') + chunk
    },
    () => {
      aiLoading.value = false
      aiCancel.value = null
    }
  )
}

function stopAi() {
  if (aiCancel.value) {
    aiCancel.value()
    aiCancel.value = null
  }
  aiLoading.value = false
}

function focusDescInput() {
  descEditActive.value = true
}

watch(descEditActive, (v) => {
  if (v) nextTick(() => {
    const el = descInputRef.value?.$el?.querySelector('textarea') ?? descInputRef.value?.$el
    el?.focus()
  })
})

onMounted(() => {
  loadZones()
  loadList()
})
</script>

<template>
  <div class="animal-manage full-screen">
    <el-row :gutter="16" class="full-height">
      <el-col :span="12" class="panel list-panel">
        <el-card shadow="never" class="card-full">
          <template #header>
            <div class="card-header">
              <span>动物列表</span>
              <el-button type="primary" size="small" @click="onAdd">新增动物</el-button>
            </div>
          </template>
          <div class="toolbar">
            <el-input v-model="query.name" placeholder="动物名称" clearable style="width: 140px" @keyup.enter="doSearch" />
            <el-input v-model="query.species" placeholder="科属" clearable style="width: 140px" @keyup.enter="doSearch" />
            <el-select v-model="query.zoneId" placeholder="区域" clearable style="width: 120px">
              <el-option v-for="z in zoneOptions" :key="z.id" :label="z.zoneName" :value="z.id" />
            </el-select>
            <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px">
              <el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" />
            </el-select>
            <el-button type="primary" @click="doSearch">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </div>
          <el-table :data="list" v-loading="loading" stripe height="calc(100vh - 280px)">
            <el-table-column prop="name" label="名称" min-width="90" />
            <el-table-column prop="species" label="科属" min-width="100" show-overflow-tooltip />
            <el-table-column prop="zooZoneName" label="区域" min-width="100" show-overflow-tooltip />
            <el-table-column prop="status" label="状态" width="90">
              <template #default="{ row }">
                {{ row.status === 1 ? '正常展出' : '休息/闭馆' }}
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
            <span>动物信息</span>
            <el-button v-if="form.id !== null" type="info" link size="small" @click="onCancelEdit">取消编辑</el-button>
          </template>
          <div v-loading="formLoading" class="form-wrap">
            <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px" class="form">
              <el-form-item label="动物名称" prop="name" required>
                <el-input v-model="form.name" placeholder="如：东北虎" />
              </el-form-item>
              <el-form-item label="科属分类" prop="species">
                <el-input v-model="form.species" placeholder="如：哺乳纲 食肉目" />
              </el-form-item>
              <el-form-item label="所在区域" prop="zoneId">
                <el-select v-model="form.zoneId" placeholder="请选择" clearable style="width: 100%">
                  <el-option v-for="z in zoneOptions" :key="z.id" :label="z.zoneName" :value="z.id" />
                </el-select>
              </el-form-item>
              <el-form-item label="状态" prop="status">
                <el-radio-group v-model="form.status">
                  <el-radio :value="1">正常展出</el-radio>
                  <el-radio :value="0">休息/闭馆</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="喂食时间" prop="feedingTime">
                <el-input v-model="form.feedingTime" placeholder="喂食时间安排" />
              </el-form-item>
              <el-form-item label="首图" prop="imageUrl">
                <el-upload
                  class="upload-one"
                  :auto-upload="true"
                  :show-file-list="false"
                  :http-request="onUpload"
                >
                  <img v-if="form.imageUrl" :src="form.imageUrl" class="cover-img" alt="首图" />
                  <el-button v-else type="primary" size="small">上传图片</el-button>
                </el-upload>
              </el-form-item>
              <el-form-item label="科普简介" prop="description">
                <div class="desc-toolbar">
                  <el-button type="success" size="small" :loading="aiLoading" @click="onAiGenerate">AI 生成科普</el-button>
                  <el-button v-if="aiLoading" type="warning" size="small" @click="stopAi">停止生成</el-button>
                </div>
                <div class="desc-unified" :class="{ 'is-editing': descEditActive }">
                  <template v-if="descEditActive">
                    <el-input
                      ref="descInputRef"
                      v-model="form.description"
                      type="textarea"
                      :rows="5"
                      placeholder="支持 Markdown：**粗体**、换行等，可点击 AI 生成"
                      class="desc-textarea"
                      @blur="descEditActive = false"
                    />
                  </template>
                  <div
                    v-else
                    class="desc-preview-click"
                    tabindex="0"
                    role="button"
                    @click="focusDescInput"
                    @keydown.enter="focusDescInput"
                  >
                    <div v-if="form.description" class="desc-preview-body markdown-body" v-html="descriptionHtml" />
                    <div v-else class="desc-preview-empty">暂无内容，点击此处编辑科普原文</div>
                  </div>
                </div>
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
.animal-manage.full-screen {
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
  max-width: 100%;
  min-width: 0;
}
.upload-one .cover-img {
  max-width: 120px;
  max-height: 120px;
  object-fit: cover;
  border-radius: 8px;
}
.desc-toolbar {
  margin-bottom: 8px;
  display: flex;
  gap: 8px;
}
.desc-unified {
  width: 100%;
  min-height: 140px;
  border-radius: 8px;
  border: 1px solid var(--el-border-color-lighter);
  overflow: hidden;
}
.desc-unified.is-editing .desc-textarea :deep(.el-textarea__inner) {
  border: none;
  border-radius: 8px;
  min-height: 138px !important;
  resize: none;
}
.desc-preview-click {
  min-height: 140px;
  padding: 12px;
  background: var(--el-fill-color-light);
  cursor: text;
  outline: none;
}
.desc-preview-click:focus {
  outline: none;
}
.desc-preview-body.markdown-body {
  font-size: 14px;
  line-height: 1.6;
  color: var(--el-text-color-primary);
  min-height: 0;
}
.desc-preview-body.markdown-body :deep(p) {
  margin: 0 0 0.5em;
}
.desc-preview-body.markdown-body :deep(p:last-child) {
  margin-bottom: 0;
}
.desc-preview-body.markdown-body :deep(strong) {
  font-weight: 600;
}
.desc-preview-empty {
  min-height: 116px;
  color: var(--el-text-color-placeholder);
  font-size: 13px;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
