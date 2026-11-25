<template>
  <!-- 菜单管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="菜单名称">
          <el-input v-model="queryParams.menuName" placeholder="请输入菜单名称" clearable style="width: 180px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon>搜索</el-button>
          <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格区域（树形表格） -->
    <div class="table-card">
      <div class="table-header">
        <h3>菜单列表</h3>
        <el-button type="primary" @click="openDialog('add')"><el-icon><Plus /></el-icon>新增菜单</el-button>
      </div>

      <el-table :data="filteredData" v-loading="loading" row-key="id" :tree-props="{ children: 'children' }" border default-expand-all>
        <el-table-column prop="menuName" label="菜单名称" min-width="150" />
        <el-table-column prop="icon" label="图标" min-width="80">
          <template #default="{ row }">
            <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" min-width="150" show-overflow-tooltip />
        <el-table-column prop="sortOrder" label="排序" min-width="70" />
        <el-table-column label="类型" min-width="80">
          <template #default="{ row }">
            <el-tag v-if="row.menuType === 0" size="small">目录</el-tag>
            <el-tag v-else-if="row.menuType === 1" type="success" size="small">菜单</el-tag>
            <el-tag v-else type="info" size="small">按钮</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="可见" min-width="70">
          <template #default="{ row }">
            <el-tag :type="row.visible === 1 ? 'success' : 'info'" size="small">
              {{ row.visible === 1 ? '显示' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" min-width="160">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openDialog('add', null, row.id)">新增子菜单</el-button>
            <el-button type="primary" link size="small" @click="openDialog('edit', row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="上级菜单" prop="parentId">
          <el-tree-select
            v-model="form.parentId"
            :data="menuOptions"
            :props="{ label: 'menuName', value: 'id', children: 'children' }"
            placeholder="请选择上级菜单（空则为顶级）"
            check-strictly
            clearable
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="菜单类型" prop="menuType">
          <el-radio-group v-model="form.menuType">
            <el-radio :value="0">目录</el-radio>
            <el-radio :value="1">菜单</el-radio>
            <el-radio :value="2">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="form.menuName" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="图标" prop="icon" v-if="form.menuType !== 2">
          <el-input v-model="form.icon" placeholder="请输入图标名称（如 User、Setting）" />
        </el-form-item>
        <el-form-item label="路由路径" prop="path" v-if="form.menuType !== 2">
          <el-input v-model="form.path" placeholder="请输入路由路径" />
        </el-form-item>
        <el-form-item label="组件路径" prop="component" v-if="form.menuType === 1">
          <el-input v-model="form.component" placeholder="请输入组件路径（可选）" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" controls-position="right" />
        </el-form-item>
        <el-form-item label="是否可见" prop="visible">
          <el-radio-group v-model="form.visible">
            <el-radio :value="1">显示</el-radio>
            <el-radio :value="0">隐藏</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getMenuList, addMenu, updateMenu, deleteMenu } from '../../api/menu'
import { formatDateTime } from '../../utils/date'
import { ElMessage, ElMessageBox } from 'element-plus'

const queryParams = reactive({ menuName: '' })
const allMenuData = ref([])
const loading = ref(false)

// 根据搜索关键字过滤菜单树
const filteredData = computed(() => {
  if (!queryParams.menuName) return allMenuData.value
  const keyword = queryParams.menuName.toLowerCase()
  const filterTree = (nodes) => {
    return nodes.reduce((acc, node) => {
      const children = node.children ? filterTree(node.children) : []
      if (node.menuName.toLowerCase().includes(keyword) || children.length > 0) {
        acc.push({ ...node, children })
      }
      return acc
    }, [])
  }
  return filterTree(allMenuData.value)
})

// 对话框相关
const dialogVisible = ref(false)
const dialogType = ref('add')
const formRef = ref(null)
const submitLoading = ref(false)

const form = reactive({
  id: undefined,
  parentId: undefined,
  menuName: '',
  icon: '',
  path: '',
  component: '',
  menuType: 1,
  sortOrder: 0,
  visible: 1
})

const dialogTitle = computed(() => {
  return dialogType.value === 'add' ? '新增菜单' : '编辑菜单'
})

// 菜单树选项（加上顶级选项）
const menuOptions = computed(() => {
  return [{ id: 0, menuName: '顶级菜单', children: allMenuData.value }]
})

const formRules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  menuType: [{ required: true, message: '请选择菜单类型', trigger: 'change' }]
}

// 加载菜单数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await getMenuList()
    allMenuData.value = res.data || []
  } catch {
    console.error('加载菜单列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {}

const resetQuery = () => {
  queryParams.menuName = ''
}

// 打开对话框
const openDialog = (type, row, parentId) => {
  dialogType.value = type
  if (type === 'edit' && row) {
    Object.assign(form, {
      id: row.id,
      parentId: row.parentId,
      menuName: row.menuName,
      icon: row.icon || '',
      path: row.path || '',
      component: row.component || '',
      menuType: row.menuType,
      sortOrder: row.sortOrder || 0,
      visible: row.visible
    })
  } else {
    Object.assign(form, {
      id: undefined,
      parentId: parentId || 0,
      menuName: '',
      icon: '',
      path: '',
      component: '',
      menuType: 1,
      sortOrder: 0,
      visible: 1
    })
  }
  dialogVisible.value = true
}

// 提交表单
const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      if (dialogType.value === 'add') {
        await addMenu(form)
        ElMessage.success('新增成功')
      } else {
        await updateMenu(form)
        ElMessage.success('更新成功')
      }
      dialogVisible.value = false
      loadData()
    } catch {
      console.error('提交失败')
    } finally {
      submitLoading.value = false
    }
  })
}

// 删除菜单
const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除菜单「${row.menuName}」吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteMenu(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

onMounted(() => {
  loadData()
})
</script>
