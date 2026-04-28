<template>
  <div class="admin-container">
    <el-container>
      <el-header class="header">
        <div class="header-content">
          <div class="logo">今天吃什么？ - 管理后台</div>
          <div class="user-info">
            <span>管理员：{{ user.username }}</span>
            <el-button type="text" @click="logout">退出登录</el-button>
          </div>
        </div>
      </el-header>
      <el-main class="main">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="用户管理" name="users">
            <el-card>
              <template #header>
                <span class="card-title">注册用户列表</span>
              </template>
              <el-table :data="userList" v-loading="userLoading" style="width: 100%">
                <el-table-column prop="id" label="ID" width="80" />
                <el-table-column prop="username" label="用户名" />
                <el-table-column prop="role" label="角色" width="100">
                  <template #default="scope">
                    <el-tag :type="scope.row.role === 0 ? 'danger' : 'info'">
                      {{ scope.row.role === 0 ? '管理员' : '普通用户' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                      {{ scope.row.status === 1 ? '正常' : '已注销' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="createTime" label="注册时间" width="180">
                  <template #default="scope">
                    {{ formatTime(scope.row.createTime) }}
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="120">
                  <template #default="scope">
                    <el-button
                      type="danger"
                      link
                      :disabled="scope.row.role === 0 || scope.row.status === 0"
                      @click="handleDeactivate(scope.row)"
                    >
                      注销
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
              <el-empty v-if="userList.length === 0 && !userLoading" description="暂无注册用户" />
            </el-card>
          </el-tab-pane>
          <el-tab-pane label="选菜历史" name="history">
            <el-card>
              <template #header>
                <span class="card-title">所有用户选菜历史</span>
              </template>
              <el-table :data="historyList" v-loading="historyLoading" style="width: 100%">
                <el-table-column prop="id" label="ID" width="80" />
                <el-table-column prop="username" label="用户名" />
                <el-table-column prop="foodName" label="选择菜品" />
                <el-table-column prop="createTime" label="选择时间" width="180">
                  <template #default="scope">
                    {{ formatTime(scope.row.createTime) }}
                  </template>
                </el-table-column>
              </el-table>
              <el-empty v-if="historyList.length === 0 && !historyLoading" description="暂无选菜历史" />
            </el-card>
          </el-tab-pane>
        </el-tabs>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { userApi, historyApi } from '../api'

const router = useRouter()
const user = computed(() => JSON.parse(localStorage.getItem('user') || '{}'))
const activeTab = ref('users')
const userList = ref([])
const historyList = ref([])
const userLoading = ref(false)
const historyLoading = ref(false)

const loadUsers = async () => {
  userLoading.value = true
  try {
    const res = await userApi.getUsers()
    userList.value = res.data
  } catch (error) {
    console.error(error)
  } finally {
    userLoading.value = false
  }
}

const loadHistory = async () => {
  historyLoading.value = true
  try {
    const res = await historyApi.getAllHistory()
    historyList.value = res.data
  } catch (error) {
    console.error(error)
  } finally {
    historyLoading.value = false
  }
}

const handleDeactivate = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要注销用户 "${row.username}" 吗？注销后该用户将无法登录。`,
      '注销确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const res = await userApi.deactivateUser(row.id)
    if (res.code === 200) {
      ElMessage.success('用户已注销')
      loadUsers()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

const logout = () => {
  localStorage.removeItem('user')
  ElMessage.success('已退出登录')
  router.push('/login')
}

onMounted(() => {
  loadUsers()
  loadHistory()
})
</script>

<style scoped>
.admin-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.header {
  background-color: #303133;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 0;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.logo {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 20px;
  color: #fff;
}

.user-info .el-button--text {
  color: #fff;
}

.user-info .el-button--text:hover {
  color: #409eff;
}

.main {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

:deep(.el-tabs__header) {
  background-color: #fff;
  padding: 0 20px;
  margin: 0 0 20px 0;
  border-radius: 4px;
}
</style>
