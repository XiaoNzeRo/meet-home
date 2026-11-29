<template>
  <el-card class="repair-category-card">
    <div class="table-header">
      <div class="header-left">
        <el-button type="primary" icon="Plus" @click="openCreateRoot">
          新增一级类别
        </el-button>
        <el-button icon="Refresh" @click="fetchCategories">刷新</el-button>
      </div>
    </div>

    <el-table
      :data="tableData"
      row-key="id"
      border
      default-expand-all
      :tree-props="{ children: 'children' }"
      style="width: 100%"
    >
      <el-table-column prop="name" label="类别名称" min-width="220" />
      <el-table-column prop="sort" label="排序" width="120" align="center" />
      <el-table-column label="启用状态" width="140" align="center">
        <template #default="{ row }">
          <el-tag :type="row.isEnabled === 1 ? 'success' : 'info'">
            {{ row.isEnabled === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260" fixed="right" align="center">
        <template #default="{ row }">
          <el-button type="primary" link icon="CirclePlus" @click="openCreateChild(row)">
            新增子类
          </el-button>
          <el-button type="primary" link icon="Edit" @click="openEdit(row)">
            编辑
          </el-button>
          <el-button type="danger" link icon="Delete" @click="removeCategory(row)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <!-- 新增/编辑弹窗 -->
  <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="父级类别" prop="parentId">
        <el-tree-select
          v-model="form.parentId"
          :data="parentOptions"
          placeholder="请选择父级类别（留空为一级）"
          clearable
          node-key="value"
          :render-after-expand="false"
          :props="treeSelectProps"
        />
      </el-form-item>
      <el-form-item label="类别名称" prop="name">
        <el-input v-model="form.name" placeholder="请输入类别名称" />
      </el-form-item>
      <el-form-item label="排序" prop="sort">
        <el-input-number v-model="form.sort" :min="0" :max="9999" />
      </el-form-item>
      <el-form-item label="是否启用" prop="isEnabled">
        <el-switch v-model="form.isEnabled" :active-value="1" :inactive-value="0" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitHandle">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts" name="RepairCategory">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, FormInstance } from 'element-plus'
import {
  getRepairCategoryManageTree,
  removeRepairCategoryById,
  saveOrUpdateRepairCategory,
} from '@/api/rentManagement'
import type {
  RepairCategoryManageTree,
  RepairCategorySaveOrUpdateParams,
} from '@/api/rentManagement/types'

// -------------------- 列表数据 --------------------
const tableData = ref<RepairCategoryManageTree[]>([])

// -------------------- 弹窗与表单 --------------------
const dialogVisible = ref(false)
const dialogTitle = ref('新增类别')
const formRef = ref<FormInstance>()

// 表单数据（与后端 DTO 对齐）
const form = reactive<RepairCategorySaveOrUpdateParams>({
  id: undefined,
  parentId: 0,
  name: '',
  sort: 0,
  isEnabled: 1,
})

// 表单校验规则
const rules = {
  name: [{ required: true, message: '请输入类别名称', trigger: 'blur' }],
  sort: [{ required: true, message: '请输入排序值', trigger: 'blur' }],
  isEnabled: [{ required: true, message: '请选择启用状态', trigger: 'change' }],
}

// TreeSelect 字段映射配置
const treeSelectProps = {
  label: 'label',
  value: 'value',
  children: 'children',
}

// -------------------- 数据加载 --------------------
const fetchCategories = async () => {
  try {
    const { data } = await getRepairCategoryManageTree()
    tableData.value = data || []
  } catch (error) {
    console.error(error)
    ElMessage.error('加载故障类别失败')
  }
}

// -------------------- TreeSelect 数据 --------------------
const buildTreeOptions = (list: RepairCategoryManageTree[]) => {
  return list.map((item) => {
    const node: any = {
      label: item.name,
      value: item.id,
    }
    if (item.children && item.children.length > 0) {
      node.children = buildTreeOptions(item.children)
    }
    return node
  })
}

// 递归收集某个节点的所有子孙 id，用于避免选择自身或其子孙作为父级
const collectDescendantIds = (
  list: RepairCategoryManageTree[],
  targetId: number | string,
) => {
  const result = new Set<number | string>()
  const dfs = (nodes: RepairCategoryManageTree[]) => {
    nodes.forEach((node) => {
      if (node.id === targetId) {
        collectChildren(node, result)
      } else if (node.children && node.children.length > 0) {
        dfs(node.children)
      }
    })
  }
  const collectChildren = (
    node: RepairCategoryManageTree,
    set: Set<number | string>,
  ) => {
    if (!node.children) return
    node.children.forEach((child) => {
      set.add(child.id)
      collectChildren(child, set)
    })
  }
  dfs(list)
  return result
}

// 过滤树节点（排除当前节点及其子孙）
const filterTreeOptions = (
  list: RepairCategoryManageTree[],
  excludeIds: Set<number | string>,
) => {
  return list
    .filter((item) => !excludeIds.has(item.id))
    .map((item) => {
      const node: any = {
        label: item.name,
        value: item.id,
      }
      if (item.children && item.children.length > 0) {
        const children = filterTreeOptions(item.children, excludeIds)
        if (children.length > 0) node.children = children
      }
      return node
    })
}

// 父级选择数据（包含一级虚拟节点）
const parentOptions = computed(() => {
  const rootNode = { label: '无父级（一级）', value: 0 }
  if (!form.id) {
    return [rootNode, ...buildTreeOptions(tableData.value)]
  }
  const excludeIds = collectDescendantIds(tableData.value, form.id)
  excludeIds.add(form.id)
  return [rootNode, ...filterTreeOptions(tableData.value, excludeIds)]
})

// -------------------- 弹窗操作 --------------------
const resetForm = () => {
  form.id = undefined
  form.parentId = 0
  form.name = ''
  form.sort = 0
  form.isEnabled = 1
}

// 新增一级类别
const openCreateRoot = () => {
  resetForm()
  dialogTitle.value = '新增一级类别'
  dialogVisible.value = true
}

// 新增子类别
const openCreateChild = (row: RepairCategoryManageTree) => {
  resetForm()
  form.parentId = row.id
  dialogTitle.value = `新增子类别（父级：${row.name}）`
  dialogVisible.value = true
}

// 编辑类别
const openEdit = (row: RepairCategoryManageTree) => {
  resetForm()
  form.id = row.id
  form.parentId = row.parentId ?? 0
  form.name = row.name
  form.sort = row.sort
  form.isEnabled = row.isEnabled
  dialogTitle.value = '编辑类别'
  dialogVisible.value = true
}

// 保存/更新
const submitHandle = async () => {
  try {
    await formRef.value?.validate()
    await saveOrUpdateRepairCategory(form)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    await fetchCategories()
  } catch (error) {
    if (error) return
    console.error(error)
  }
}

// 删除类别（需后端校验是否可删）
const removeCategory = async (row: RepairCategoryManageTree) => {
  try {
    await ElMessageBox.confirm(
      `确认删除「${row.name}」？若存在子类或被工单引用将无法删除。`,
      '提示',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning',
      },
    )
    await removeRepairCategoryById(row.id)
    ElMessage.success('删除成功')
    await fetchCategories()
  } catch (error) {
    if (error) return
    console.error(error)
  }
}

onMounted(() => {
  fetchCategories()
})
</script>

<style scoped lang="scss">
.repair-category-card {
  .table-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
  }
}
</style>
