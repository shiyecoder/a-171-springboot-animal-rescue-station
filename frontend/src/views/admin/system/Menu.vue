<template>
  <!-- 菜单管理页面（树形表格） -->
  <div class="page-container">
    <el-card shadow="never">
      <!-- 操作栏 -->
      <div class="toolbar">
        <el-button type="primary" plain @click="handleAdd(null)">新增顶级菜单</el-button>
      </div>

      <!-- 树形表格 -->
      <el-table
        :data="tableData"
        stripe
        border
        row-key="id"
        :tree-props="{ children: 'children' }"
        v-loading="loading"
      >
        <el-table-column prop="menuName" label="菜单名称" />
        <el-table-column label="图标">
          <template #default="{ row }">
            <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" />
        <el-table-column prop="component" label="组件路径" />
        <el-table-column prop="sortOrder" label="排序" />
        <el-table-column label="类型">
          <template #default="{ row }">
            <el-tag v-if="row.menuType === 1">目录</el-tag>
            <el-tag v-else-if="row.menuType === 2" type="success">菜单</el-tag>
            <el-tag v-else-if="row.menuType === 3" type="info">按钮</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="primary" link @click="handleAdd(row)">添加子菜单</el-button>
            <el-button type="danger" link @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑菜单' : '新增菜单'" width="550px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="80px">
        <el-form-item label="上级菜单" prop="parentId">
          <el-tree-select
            v-model="formData.parentId"
            :data="parentMenuOptions"
            :props="{ label: 'menuName', value: 'id', children: 'children' }"
            check-strictly
            clearable
            placeholder="无（顶级菜单）"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="formData.menuName" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="路由路径" prop="path">
          <el-input v-model="formData.path" placeholder="请输入路由路径" />
        </el-form-item>
        <el-form-item label="组件路径" prop="component">
          <el-input v-model="formData.component" placeholder="请输入组件路径" />
        </el-form-item>
        <el-form-item label="图标" prop="icon">
          <el-input v-model="formData.icon" placeholder="请输入图标名称" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="formData.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="菜单类型" prop="menuType">
          <el-radio-group v-model="formData.menuType">
            <el-radio :value="1">目录</el-radio>
            <el-radio :value="2">菜单</el-radio>
            <el-radio :value="3">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="是否可见" prop="visible">
          <el-switch v-model="formData.visible" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="formData.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 菜单管理页面
 * 树形结构展示菜单，支持增删改操作
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMenuTree, saveMenu, deleteMenu } from '../../../api/index.js'

/* 表格数据 */
const tableData = ref([])
const loading = ref(false)

/* 对话框 */
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const parentMenuOptions = ref([])

const formData = reactive({
  id: undefined,
  parentId: undefined,
  menuName: '',
  path: '',
  component: '',
  icon: '',
  sortOrder: 0,
  menuType: 1,
  visible: 1,
  status: 1
})

const formRules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }]
}

/** 递归过滤掉"菜单管理"节点 */
const filterMenuTree = (nodes) => {
  if (!nodes) return []
  return nodes
    .filter(node => node.menuName !== '菜单管理')
    .map(node => ({
      ...node,
      children: node.children ? filterMenuTree(node.children) : []
    }))
}

/** 加载菜单树数据 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getMenuTree()
    if (res.code === 200) {
      tableData.value = filterMenuTree(res.data || [])
    }
  } finally {
    loading.value = false
  }
}

/** 重置表单 */
const resetForm = () => {
  formData.id = undefined
  formData.parentId = undefined
  formData.menuName = ''
  formData.path = ''
  formData.component = ''
  formData.icon = ''
  formData.sortOrder = 0
  formData.menuType = 1
  formData.visible = 1
  formData.status = 1
}

/** 新增菜单（parentRow为null时新增顶级菜单） */
const handleAdd = async (parentRow) => {
  resetForm()
  isEdit.value = false
  if (parentRow) {
    formData.parentId = parentRow.id
  }
  /* 加载上级菜单选项 */
  const res = await getMenuTree()
  if (res.code === 200) {
    parentMenuOptions.value = filterMenuTree(res.data || [])
  }
  dialogVisible.value = true
}

/** 编辑菜单 */
const handleEdit = async (row) => {
  resetForm()
  isEdit.value = true
  Object.assign(formData, {
    id: row.id,
    parentId: row.parentId,
    menuName: row.menuName,
    path: row.path,
    component: row.component,
    icon: row.icon,
    sortOrder: row.sortOrder,
    menuType: row.menuType,
    visible: row.visible,
    status: row.status
  })
  /* 加载上级菜单选项 */
  const res = await getMenuTree()
  if (res.code === 200) {
    parentMenuOptions.value = filterMenuTree(res.data || [])
  }
  dialogVisible.value = true
}

/** 提交表单 */
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  const res = await saveMenu({ ...formData })
  if (res.code === 200) {
    ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
    dialogVisible.value = false
    loadData()
  } else {
    ElMessage.error(res.message || '操作失败')
  }
}

/** 删除菜单 */
const handleDelete = async (id) => {
  await ElMessageBox.confirm('确定要删除该菜单吗？删除后子菜单也将被删除。', '提示', { type: 'warning' })
  const res = await deleteMenu(id)
  if (res.code === 200) {
    ElMessage.success('删除成功')
    loadData()
  } else {
    ElMessage.error(res.message || '删除失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.page-container {
  padding: 16px;
}
.toolbar {
  margin-bottom: 16px;
}
</style>
