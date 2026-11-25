<template>
  <!-- 角色管理页面 -->
  <div class="role-manage">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <!-- 角色名称搜索 -->
        <el-form-item label="角色名称">
          <el-input v-model="queryParams.roleName" placeholder="请输入角色名称" clearable style="width: 200px" @keyup.enter="handleSearch" />
        </el-form-item>
        <!-- 角色标识搜索 -->
        <el-form-item label="角色标识">
          <el-input v-model="queryParams.roleKey" placeholder="请输入角色标识" clearable style="width: 200px" @keyup.enter="handleSearch" />
        </el-form-item>
        <!-- 搜索和重置按钮 -->
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格区域 -->
    <el-card class="table-card" shadow="never">
      <!-- 工具栏 -->
      <div class="toolbar">
        <el-button type="primary" @click="handleAdd">新增角色</el-button>
      </div>

      <!-- 数据表格 -->
      <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" min-width="60" align="center" />
        <el-table-column prop="roleName" label="角色名称" min-width="140" />
        <el-table-column prop="roleKey" label="角色标识" min-width="140" />
        <!-- 状态标签 -->
        <el-table-column label="状态" min-width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 创建时间 -->
        <el-table-column label="创建时间" min-width="170">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link @click="handleAssignMenu(row)">分配菜单</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页组件 -->
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 新增/编辑角色对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑角色' : '新增角色'"
      width="500px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="90px">
        <!-- 角色名称 -->
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="formData.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <!-- 角色标识 -->
        <el-form-item label="角色标识" prop="roleKey">
          <el-input v-model="formData.roleKey" placeholder="请输入角色标识（如：admin）" />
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

    <!-- 分配菜单对话框 -->
    <el-dialog
      v-model="menuDialogVisible"
      title="分配菜单"
      width="500px"
      :close-on-click-modal="false"
    >
      <div class="menu-tree-wrap">
        <el-tree
          ref="menuTreeRef"
          :data="menuTreeData"
          node-key="id"
          show-checkbox
          default-expand-all
          :props="{ label: 'menuName', children: 'children' }"
          v-loading="menuTreeLoading"
        />
      </div>
      <template #footer>
        <el-button @click="menuDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmitMenu">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 角色管理页面
 * 功能：角色的增删改查、菜单分配
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRoleList, getRoleById, addRole, updateRole, deleteRole, assignMenu, getMenuTree } from '@/api/index.js'
import { formatTime } from '@/utils/dateFormat'

// ==================== 查询参数 ====================
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  roleName: '',
  roleKey: ''
})

// ==================== 表格数据 ====================
const tableData = ref([])     // 表格数据列表
const total = ref(0)          // 数据总数
const loading = ref(false)    // 加载状态

// ==================== 角色表单对话框 ====================
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

/** 角色表单数据 */
const formData = reactive({
  id: null,
  roleName: '',
  roleKey: '',
  status: 1
})

/** 表单校验规则 */
const formRules = reactive({
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleKey: [{ required: true, message: '请输入角色标识', trigger: 'blur' }]
})

// ==================== 菜单分配对话框 ====================
const menuDialogVisible = ref(false)   // 菜单对话框显隐
const menuTreeRef = ref(null)          // 菜单树引用
const menuTreeData = ref([])           // 菜单树数据
const menuTreeLoading = ref(false)     // 菜单树加载状态
const currentRoleId = ref(null)        // 当前分配菜单的角色ID

/**
 * 加载角色列表数据
 */
async function loadData() {
  loading.value = true
  try {
    const res = await getRoleList(queryParams)
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (err) {
    console.error('获取角色列表失败:', err)
  } finally {
    loading.value = false
  }
}

/** 搜索按钮 */
function handleSearch() {
  queryParams.pageNum = 1
  loadData()
}

/** 重置搜索条件 */
function handleReset() {
  queryParams.roleName = ''
  queryParams.roleKey = ''
  queryParams.pageNum = 1
  loadData()
}

/** 新增角色 */
function handleAdd() {
  isEdit.value = false
  dialogVisible.value = true
}

/** 编辑角色 */
async function handleEdit(row) {
  isEdit.value = true
  try {
    const res = await getRoleById(row.id)
    const data = res.data || {}
    Object.assign(formData, {
      id: data.id,
      roleName: data.roleName,
      roleKey: data.roleKey,
      status: data.status
    })
    dialogVisible.value = true
  } catch (err) {
    ElMessage.error('获取角色详情失败')
  }
}

/** 删除角色 */
function handleDelete(row) {
  ElMessageBox.confirm('确认删除该角色吗？删除后不可恢复！', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteRole(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (err) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

/** 提交角色表单 */
async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (isEdit.value) {
        await updateRole({ ...formData })
        ElMessage.success('编辑成功')
      } else {
        await addRole({ ...formData })
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      loadData()
    } catch (err) {
      ElMessage.error(isEdit.value ? '编辑失败' : '新增失败')
    }
  })
}

/** 重置角色表单 */
function resetForm() {
  Object.assign(formData, {
    id: null,
    roleName: '',
    roleKey: '',
    status: 1
  })
  formRef.value?.resetFields()
}

/**
 * 打开分配菜单对话框
 * 加载菜单树并回显已分配的菜单
 */
async function handleAssignMenu(row) {
  currentRoleId.value = row.id
  menuTreeLoading.value = true
  menuDialogVisible.value = true
  try {
    // 加载菜单树数据
    const res = await getMenuTree()
    menuTreeData.value = res.data || []
    // 获取角色详情中已分配的菜单ID
    const roleRes = await getRoleById(row.id)
    const menuIds = roleRes.data?.menuIds || []
    // 使用 nextTick 等待树渲染完成后设置勾选
    await nextTick()
    // 只勾选叶子节点，避免父节点被全选
    const leafIds = getLeafNodeIds(menuTreeData.value, menuIds)
    menuTreeRef.value?.setCheckedKeys(leafIds)
  } catch (err) {
    ElMessage.error('加载菜单数据失败')
  } finally {
    menuTreeLoading.value = false
  }
}

/**
 * 获取叶子节点ID列表
 * 防止父节点被全选导致子节点全部勾选
 */
function getLeafNodeIds(treeData, checkedIds) {
  const leafIds = []
  function traverse(nodes) {
    for (const node of nodes) {
      if (node.children && node.children.length > 0) {
        traverse(node.children)
      } else {
        // 叶子节点且在已选列表中
        if (checkedIds.includes(node.id)) {
          leafIds.push(node.id)
        }
      }
    }
  }
  traverse(treeData)
  return leafIds
}

/** 提交菜单分配 */
async function handleSubmitMenu() {
  try {
    // 获取所有选中和半选中的节点ID
    const checkedKeys = menuTreeRef.value?.getCheckedKeys() || []
    const halfCheckedKeys = menuTreeRef.value?.getHalfCheckedKeys() || []
    const menuIds = [...checkedKeys, ...halfCheckedKeys]
    await assignMenu({ roleId: currentRoleId.value, menuIds })
    ElMessage.success('菜单分配成功')
    menuDialogVisible.value = false
  } catch (err) {
    ElMessage.error('菜单分配失败')
  }
}

// ==================== 页面初始化 ====================
import { nextTick } from 'vue'

onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* 角色管理页面样式 */
.role-manage {
  padding: 20px;
}

/* 搜索卡片 */
.search-card {
  margin-bottom: 16px;
}
.search-card :deep(.el-card__body) {
  padding-bottom: 2px;
}

/* 工具栏 */
.toolbar {
  margin-bottom: 16px;
}

/* 分页容器 */
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

/* 主色调覆盖 */
.role-manage :deep(.el-button--primary) {
  --el-button-bg-color: #2196F3;
  --el-button-border-color: #2196F3;
  --el-button-hover-bg-color: #42a5f5;
  --el-button-hover-border-color: #42a5f5;
  --el-button-active-bg-color: #1e88e5;
  --el-button-active-border-color: #1e88e5;
}

.role-manage :deep(.el-pagination.is-background .el-pager li.is-active) {
  background-color: #2196F3;
}

/* 分配菜单树容器 */
.menu-tree-wrap {
  max-height: 400px;
  overflow-y: auto;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 10px;
}

.menu-tree-wrap :deep(.el-tree-node__content) {
  height: 32px;
}

.menu-tree-wrap :deep(.el-tree-node__label) {
  font-size: 14px;
}
</style>
