<template>
  <!-- 菜单管理页面 - 树形表格展示 -->
  <div class="menu-manage">
    <!-- 表格区域 -->
    <el-card class="table-card" shadow="never">
      <!-- 树形数据表格 -->
      <el-table
        :data="tableData"
        border
        stripe
        v-loading="loading"
        style="width: 100%"
        row-key="id"
        :tree-props="{ children: 'children' }"
      >
        <el-table-column prop="menuName" label="菜单名称" min-width="180" />
        <el-table-column prop="icon" label="图标" min-width="100" align="center" />
        <el-table-column prop="path" label="路径" min-width="160" />
        <el-table-column prop="sort" label="排序" min-width="80" align="center" />
        <!-- 菜单类型标签 -->
        <el-table-column label="菜单类型" min-width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.menuType === 0" type="primary">目录</el-tag>
            <el-tag v-else-if="row.menuType === 1" type="success">菜单</el-tag>
            <el-tag v-else-if="row.menuType === 2" type="info">按钮</el-tag>
          </template>
        </el-table-column>
        <!-- 状态标签 -->
        <el-table-column label="状态" min-width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑菜单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑菜单' : '新增菜单'"
      width="550px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="90px">
        <!-- 上级菜单 -->
        <el-form-item label="上级菜单" prop="parentId">
          <el-tree-select
            v-model="formData.parentId"
            :data="menuOptions"
            :props="{ label: 'menuName', children: 'children', value: 'id' }"
            check-strictly
            :render-after-expand="false"
            placeholder="请选择上级菜单（留空为顶级）"
            clearable
            style="width: 100%"
          />
        </el-form-item>
        <!-- 菜单名称 -->
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="formData.menuName" placeholder="请输入菜单名称" />
        </el-form-item>
        <!-- 菜单类型 -->
        <el-form-item label="菜单类型" prop="menuType">
          <el-radio-group v-model="formData.menuType">
            <el-radio :value="0">目录</el-radio>
            <el-radio :value="1">菜单</el-radio>
            <el-radio :value="2">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <!-- 图标 -->
        <el-form-item label="图标" prop="icon">
          <el-input v-model="formData.icon" placeholder="请输入图标名称" />
        </el-form-item>
        <!-- 路径 -->
        <el-form-item label="路径" prop="path">
          <el-input v-model="formData.path" placeholder="请输入路由路径" />
        </el-form-item>
        <!-- 排序 -->
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="formData.sort" :min="0" :max="9999" />
        </el-form-item>
        <!-- 状态 -->
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 菜单管理页面
 * 功能：菜单的增删改查，使用树形表格展示层级结构
 */
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMenuList, getMenuById, addMenu, updateMenu, deleteMenu } from '@/api/index.js'

// ==================== 表格数据 ====================
const tableData = ref([])     // 树形菜单数据
const loading = ref(false)    // 加载状态

// ==================== 对话框相关 ====================
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

/** 菜单表单数据 */
const formData = reactive({
  id: null,
  parentId: null,
  menuName: '',
  menuType: 1,
  icon: '',
  path: '',
  sort: 0,
  status: 1
})

/** 表单校验规则 */
const formRules = reactive({
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  menuType: [{ required: true, message: '请选择菜单类型', trigger: 'change' }]
})

/**
 * 上级菜单下拉选项
 * 在原始数据基础上添加顶级选项
 */
const menuOptions = computed(() => {
  return [{ id: 0, menuName: '顶级菜单', children: tableData.value }]
})

/**
 * 加载菜单列表数据（树形结构）
 */
async function loadData() {
  loading.value = true
  try {
    const res = await getMenuList()
    tableData.value = res.data || []
  } catch (err) {
    console.error('获取菜单列表失败:', err)
  } finally {
    loading.value = false
  }
}

/**
 * 新增顶级菜单
 * @param {Number|null} parentId - 父级ID，null表示顶级
 */
function handleAdd(parentId) {
  isEdit.value = false
  formData.parentId = parentId || 0
  dialogVisible.value = true
}

/**
 * 新增子级菜单
 * 将当前行ID设为新菜单的parentId
 */
function handleAddChild(row) {
  isEdit.value = false
  formData.parentId = row.id
  dialogVisible.value = true
}

/** 编辑菜单 */
async function handleEdit(row) {
  isEdit.value = true
  try {
    const res = await getMenuById(row.id)
    const data = res.data || {}
    Object.assign(formData, {
      id: data.id,
      parentId: data.parentId || 0,
      menuName: data.menuName,
      menuType: data.menuType,
      icon: data.icon || '',
      path: data.path || '',
      sort: data.sort || 0,
      status: data.status
    })
    dialogVisible.value = true
  } catch (err) {
    ElMessage.error('获取菜单详情失败')
  }
}

/** 删除菜单 */
function handleDelete(row) {
  ElMessageBox.confirm('确认删除该菜单吗？子菜单将一并删除！', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteMenu(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (err) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

/** 提交菜单表单 */
async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (isEdit.value) {
        await updateMenu({ ...formData })
        ElMessage.success('编辑成功')
      } else {
        await addMenu({ ...formData })
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      loadData()
    } catch (err) {
      ElMessage.error(isEdit.value ? '编辑失败' : '新增失败')
    }
  })
}

/** 重置表单数据 */
function resetForm() {
  Object.assign(formData, {
    id: null,
    parentId: null,
    menuName: '',
    menuType: 1,
    icon: '',
    path: '',
    sort: 0,
    status: 1
  })
  formRef.value?.resetFields()
}

// ==================== 页面初始化 ====================
onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* 菜单管理页面样式 */
.menu-manage {
  padding: 20px;
}

/* 工具栏 */
.toolbar {
  margin-bottom: 16px;
}

/* 主色调覆盖 */
.menu-manage :deep(.el-button--primary) {
  --el-button-bg-color: #2196F3;
  --el-button-border-color: #2196F3;
  --el-button-hover-bg-color: #42a5f5;
  --el-button-hover-border-color: #42a5f5;
  --el-button-active-bg-color: #1e88e5;
  --el-button-active-border-color: #1e88e5;
}
</style>
