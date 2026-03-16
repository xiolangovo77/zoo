<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSysUserPage, getSysUserById, createSysUser, updateSysUser, deleteSysUser, disableSysUser, enableSysUser } from '../../api/sysUser'
import { uploadFile } from '../../api/upload'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, realName: '', phone: '', status: null })
const formRef = ref(null)
const form = reactive({
  id: null,
  username: '',
  password: '',
  realName: '',
  phone: '',
  avatarUrl: '',
  status: 1,
})
const formLoading = ref(false)
const saveLoading = ref(false)

const statusOptions = [
  { label: '正常启用', value: 1 },
  { label: '停用/锁定', value: 0 },
]

async function loadList() {
  loading.value = true
  try {
    const params = { ...query }
    if (params.status == null) delete params.status
    const res = await getSysUserPage(params)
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
  query.realName = ''
  query.phone = ''
  query.status = null
  query.pageNum = 1
  loadList()
}

function assignForm(row) {
  form.id = row?.id ?? null
  form.username = row?.username ?? ''
  form.password = ''
  form.realName = row?.realName ?? ''
  form.phone = row?.phone ?? ''
  form.avatarUrl = row?.avatarUrl ?? ''
  form.status = row?.status ?? 1
}

function onAdd() {
  assignForm(null)
}

async function onEdit(row) {
  formLoading.value = true
  try {
    const res = await getSysUserById(row.id)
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
      username: form.username,
      realName: form.realName,
      phone: form.phone,
      avatarUrl: form.avatarUrl,
      status: form.status,
    }
    if (form.password) payload.password = form.password
    if (form.id) {
      payload.id = form.id
      await updateSysUser(payload)
      ElMessage.success('修改成功')
    } else {
      if (!form.password) {
        ElMessage.warning('请填写密码')
        saveLoading.value = false
        return
      }
      payload.password = form.password
      await createSysUser(payload)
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
  await ElMessageBox.confirm('确定删除该员工账号？', '提示', { type: 'warning' }).catch(() => {})
  try {
    await deleteSysUser(row.id)
    ElMessage.success('删除成功')
    if (form.id === row.id) assignForm(null)
    loadList()
  } catch (e) {
    ElMessage.error(e?.message || '删除失败')
  }
}

async function onDisable(row) {
  try {
    await disableSysUser(row.id)
    ElMessage.success('已停用')
    if (form.id === row.id) form.status = 0
    loadList()
  } catch (e) {
    ElMessage.error(e?.message || '操作失败')
  }
}

async function onEnable(row) {
  try {
    await enableSysUser(row.id)
    ElMessage.success('已启用')
    if (form.id === row.id) form.status = 1
    loadList()
  } catch (e) {
    ElMessage.error(e?.message || '操作失败')
  }
}

async function onUpload({ file }) {
  try {
    const res = await uploadFile(file)
    const url = res?.data ?? res
    form.avatarUrl = url || ''
    ElMessage.success('上传成功')
  } catch (e) {
    ElMessage.error(e?.message || '上传失败')
  }
}

const rules = {
  username: [{ required: true, message: '请输入登录账号', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
}

onMounted(loadList)
</script>

<template>
  <div class="staff-manage full-screen">
    <el-row :gutter="16" class="full-height">
      <el-col :span="12" class="panel list-panel">
        <el-card shadow="never" class="card-full">
          <template #header>
            <div class="card-header">
              <span>员工账号列表</span>
              <el-button type="primary" size="small" @click="onAdd">新增员工</el-button>
            </div>
          </template>
          <div class="toolbar">
            <el-input v-model="query.realName" placeholder="真实姓名" clearable style="width: 120px" @keyup.enter="doSearch" />
            <el-input v-model="query.phone" placeholder="手机号" clearable style="width: 140px" @keyup.enter="doSearch" />
            <el-select v-model="query.status" placeholder="状态" clearable style="width: 110px">
              <el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" />
            </el-select>
            <el-button type="primary" @click="doSearch">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </div>
          <el-table :data="list" v-loading="loading" stripe height="calc(100vh - 280px)">
            <el-table-column prop="username" label="账号" min-width="100" />
            <el-table-column prop="realName" label="姓名" min-width="90" />
            <el-table-column prop="phone" label="手机号" width="120" />
            <el-table-column prop="status" label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'">
                  {{ row.status === 1 ? '启用' : '停用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="onEdit(row)">编辑</el-button>
                <el-button v-if="row.status === 1" type="warning" link size="small" @click="onDisable(row)">停用</el-button>
                <el-button v-else type="success" link size="small" @click="onEnable(row)">启用</el-button>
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
            <span>员工信息</span>
            <el-button v-if="form.id !== null" type="info" link size="small" @click="onCancelEdit">取消编辑</el-button>
          </template>
          <div v-loading="formLoading" class="form-wrap">
            <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" class="form">
              <el-form-item label="登录账号" prop="username" required>
                <el-input v-model="form.username" placeholder="登录账号" :disabled="!!form.id" />
              </el-form-item>
              <el-form-item label="密码" prop="password">
                <el-input v-model="form.password" type="password" placeholder="留空则不修改" show-password />
              </el-form-item>
              <el-form-item label="真实姓名" prop="realName" required>
                <el-input v-model="form.realName" placeholder="真实姓名" />
              </el-form-item>
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="form.phone" placeholder="联系手机号" />
              </el-form-item>
              <el-form-item label="头像" prop="avatarUrl">
                <el-upload class="upload-one" :auto-upload="true" :show-file-list="false" :http-request="onUpload">
                  <img v-if="form.avatarUrl" :src="form.avatarUrl" class="cover-img" alt="头像" />
                  <el-button v-else type="primary" size="small">上传头像</el-button>
                </el-upload>
              </el-form-item>
              <el-form-item label="状态" prop="status">
                <el-radio-group v-model="form.status">
                  <el-radio v-for="s in statusOptions" :key="s.value" :value="s.value">{{ s.label }}</el-radio>
                </el-radio-group>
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
.staff-manage.full-screen {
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
  max-width: 420px;
}
.upload-one .cover-img {
  max-width: 80px;
  max-height: 80px;
  object-fit: cover;
  border-radius: 8px;
}
</style>
