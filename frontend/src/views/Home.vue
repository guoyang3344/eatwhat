<template>
  <div class="home-container">
    <el-container>
      <el-header class="header">
        <div class="header-content">
          <div class="logo">今天吃什么？</div>
          <div class="user-info">
            <span>欢迎，{{ user.username }}</span>
            <el-button type="text" @click="logout">退出登录</el-button>
          </div>
        </div>
      </el-header>
      <el-main class="main">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-card class="select-card">
              <template #header>
                <span class="card-title">随机选菜</span>
              </template>
              <div class="select-content">
                <div class="food-display" v-if="selectedFood">
                  <div class="food-name">{{ selectedFood.name }}</div>
                  <div class="food-category" v-if="selectedFood.category">{{ selectedFood.category }}</div>
                  <div class="food-desc" v-if="selectedFood.description">{{ selectedFood.description }}</div>
                </div>
                <div class="food-display empty" v-else>
                  <div class="empty-text">点击按钮开始选菜</div>
                </div>
                <div class="select-btn-group">
                  <el-button type="primary" size="large" :loading="selecting" @click="handleRandomSelect" class="random-btn">
                    随机选菜
                  </el-button>
                  <el-button type="success" size="large" :loading="confirming" @click="handleConfirm" :disabled="!selectedFood" class="confirm-btn">
                    确认选择
                  </el-button>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card class="history-card">
              <template #header>
                <span class="card-title">我的选菜历史</span>
              </template>
              <div class="history-content">
                <el-table :data="historyList" v-loading="historyLoading" style="width: 100%">
                  <el-table-column prop="foodName" label="菜品名称" />
                  <el-table-column prop="createTime" label="选择时间" width="180">
                    <template #default="scope">
                      {{ formatTime(scope.row.createTime) }}
                    </template>
                  </el-table-column>
                </el-table>
                <el-empty v-if="historyList.length === 0 && !historyLoading" description="暂无选菜历史" />
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { foodApi, historyApi } from '../api'

const router = useRouter()
const user = computed(() => JSON.parse(localStorage.getItem('user') || '{}'))
const selectedFood = ref(null)
const selecting = ref(false)
const confirming = ref(false)
const historyList = ref([])
const historyLoading = ref(false)

const handleRandomSelect = async () => {
  selecting.value = true
  try {
    const res = await foodApi.randomSelect()
    selectedFood.value = res.data
  } catch (error) {
    console.error(error)
  } finally {
    selecting.value = false
  }
}

const handleConfirm = async () => {
  if (!selectedFood.value) return
  
  confirming.value = true
  try {
    await foodApi.selectFood(user.value.id, selectedFood.value)
    ElMessage.success('已记录您的选择')
    loadHistory()
    selectedFood.value = null
  } catch (error) {
    console.error(error)
  } finally {
    confirming.value = false
  }
}

const loadHistory = async () => {
  historyLoading.value = true
  try {
    const res = await historyApi.getUserHistory(user.value.id)
    historyList.value = res.data
  } catch (error) {
    console.error(error)
  } finally {
    historyLoading.value = false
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
  loadHistory()
})
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.header {
  background-color: #fff;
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
  font-size: 20px;
  font-weight: 600;
  color: #409eff;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 20px;
  color: #666;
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

.select-card, .history-card {
  height: 500px;
}

.select-content {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.food-display {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 40px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  margin-bottom: 20px;
}

.food-display.empty {
  background: #f5f7fa;
}

.empty-text {
  color: #999;
  font-size: 16px;
}

.food-name {
  font-size: 32px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 10px;
}

.food-category {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 10px;
  background: rgba(255, 255, 255, 0.2);
  padding: 4px 12px;
  border-radius: 20px;
}

.food-desc {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
  text-align: center;
}

.select-btn-group {
  display: flex;
  justify-content: center;
  gap: 20px;
}

.random-btn, .confirm-btn {
  min-width: 140px;
}

.history-content {
  height: 100%;
}

.history-content .el-table {
  max-height: 380px;
}
</style>
