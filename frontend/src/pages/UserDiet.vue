<template>
  <div class="diet-page">
    <div class="diet-header">
      <h2>饮食记录</h2>
      <div class="date-selector">
        <el-date-picker
          v-model="selectedDate"
          type="date"
          placeholder="选择日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          @change="loadData"
        />
        <el-button type="primary" @click="loadData">刷新</el-button>
        <el-button type="success" @click="openAddDialog">添加食品</el-button>
      </div>
    </div>

    <el-row :gutter="20">
      <el-col :span="8" v-for="meal in mealTypes" :key="meal.value">
        <el-card class="meal-card" :body-style="{ padding: '16px' }">
          <template #header>
            <div class="card-header">
              <span>{{ meal.label }}</span>
              <span class="meal-total">
                热量: {{ getMealTotal(meal.value, 'calories').toFixed(0) }} kcal
              </span>
            </div>
          </template>
          <div class="meal-items">
            <div v-if="getMealRecords(meal.value).length === 0" class="empty-tip">
              暂无记录
            </div>
            <div v-for="rec in getMealRecords(meal.value)" :key="rec.id" class="food-item">
              <!-- 食品名称 -->
              <div class="food-name">
                {{ rec.foodId === -1 ? rec.customFoodName : rec.foodItem.name }}
                <span v-if="rec.foodId === -1" style="font-size:12px;color:#999;">（自定义）</span>
              </div>
              <!-- 营养详情 -->
              <div class="food-detail">
                {{ rec.quantity }} {{ rec.foodId === -1 ? rec.customUnit : rec.foodItem.unit }} &nbsp;
                <span v-if="rec.foodId === -1">
                  {{ (rec.customCalories * rec.quantity).toFixed(0) }} kcal
                  <span class="nutri">P:{{ (rec.customProtein * rec.quantity).toFixed(1) }}g</span>
                  <span class="nutri">C:{{ (rec.customCarbs * rec.quantity).toFixed(1) }}g</span>
                  <span class="nutri">F:{{ (rec.customFat * rec.quantity).toFixed(1) }}g</span>
                  <span class="nutri">纤维:{{ (rec.customFiber * rec.quantity).toFixed(1) }}g</span>
                </span>
                <span v-else>
                  {{ (rec.foodItem.caloriesPerUnit * rec.quantity).toFixed(0) }} kcal
                  <span class="nutri">P:{{ (rec.foodItem.proteinPerUnit * rec.quantity).toFixed(1) }}g</span>
                  <span class="nutri">C:{{ (rec.foodItem.carbsPerUnit * rec.quantity).toFixed(1) }}g</span>
                  <span class="nutri">F:{{ (rec.foodItem.fatPerUnit * rec.quantity).toFixed(1) }}g</span>
                  <span class="nutri">纤维:{{ (rec.foodItem.fiberPerUnit * rec.quantity).toFixed(1) }}g</span>
                </span>
              </div>
              <el-button size="small" type="danger" @click="deleteRecord(rec.id)" circle>
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </div>
          <div class="meal-footer">
            <el-button size="small" type="primary" plain @click="openAddForMeal(meal.value)">
              添加
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 每日汇总 -->
    <el-card class="summary-card">
      <template #header>每日营养汇总</template>
      <div class="summary-grid">
        <div v-for="meal in mealTypes" :key="meal.value" class="summary-item">
          <h4>{{ meal.label }}</h4>
          <div>热量: {{ getMealTotal(meal.value, 'calories').toFixed(0) }} kcal</div>
          <div>蛋白质: {{ getMealTotal(meal.value, 'protein').toFixed(1) }} g</div>
          <div>碳水: {{ getMealTotal(meal.value, 'carbs').toFixed(1) }} g</div>
          <div>脂肪: {{ getMealTotal(meal.value, 'fat').toFixed(1) }} g</div>
          <div>膳食纤维: {{ getMealTotal(meal.value, 'fiber').toFixed(1) }} g</div>
        </div>
        <div class="summary-item total">
          <h4>全天总计</h4>
          <div>热量: {{ dayTotal('calories').toFixed(0) }} kcal</div>
          <div>蛋白质: {{ dayTotal('protein').toFixed(1) }} g</div>
          <div>碳水: {{ dayTotal('carbs').toFixed(1) }} g</div>
          <div>脂肪: {{ dayTotal('fat').toFixed(1) }} g</div>
          <div>膳食纤维: {{ dayTotal('fiber').toFixed(1) }} g</div>
        </div>
      </div>
    </el-card>

    <!-- 添加食品对话框 -->
    <el-dialog title="添加食品" v-model="showAddDialog" width="550px">
      <el-tabs v-model="addMode">
        <!-- 从库选择 -->
        <el-tab-pane label="从库选择" name="select">
          <el-form label-width="80px">
            <el-form-item label="餐次">
              <el-radio-group v-model="addForm.mealType">
                <el-radio :label="1">早餐</el-radio>
                <el-radio :label="2">午餐</el-radio>
                <el-radio :label="3">晚餐</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="食品">
              <el-select v-model="addForm.foodId" placeholder="请选择" filterable>
                <el-option
                  v-for="f in foodList"
                  :key="f.id"
                  :label="f.name + ' (' + f.caloriesPerUnit + ' kcal/' + f.unit + ')'"
                  :value="f.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="份数">
              <el-input-number v-model="addForm.quantity" :min="0.1" :step="0.5" :precision="1" />
              <span style="margin-left:10px;color:#999;">（默认1份）</span>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 自定义 -->
        <el-tab-pane label="自定义" name="custom">
          <el-form label-width="100px">
            <el-form-item label="餐次">
              <el-radio-group v-model="addForm.mealType">
                <el-radio :label="1">早餐</el-radio>
                <el-radio :label="2">午餐</el-radio>
                <el-radio :label="3">晚餐</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="食品名称">
              <el-input v-model="customFood.name" placeholder="如：蛋炒饭" />
            </el-form-item>
            <el-form-item label="热量 (kcal/份)">
              <el-input-number v-model="customFood.calories" :min="0" :precision="1" :step="10" />
            </el-form-item>
            <el-form-item label="蛋白质 (g/份)">
              <el-input-number v-model="customFood.protein" :min="0" :precision="1" :step="1" />
            </el-form-item>
            <el-form-item label="碳水 (g/份)">
              <el-input-number v-model="customFood.carbs" :min="0" :precision="1" :step="1" />
            </el-form-item>
            <el-form-item label="脂肪 (g/份)">
              <el-input-number v-model="customFood.fat" :min="0" :precision="1" :step="1" />
            </el-form-item>
            <el-form-item label="膳食纤维 (g/份)">
              <el-input-number v-model="customFood.fiber" :min="0" :precision="1" :step="0.5" />
            </el-form-item>
            <el-form-item label="单位">
              <el-input v-model="customFood.unit" placeholder="如：100g、1碗" />
            </el-form-item>
            <el-form-item label="份数">
              <el-input-number v-model="addForm.quantity" :min="0.1" :step="0.5" :precision="1" />
              <span style="margin-left:10px;color:#999;">（默认1份）</span>
            </el-form-item>
            <el-form-item>
              <el-checkbox v-model="customFood.saveToLibrary">保存到我的个人库（下次可直接选用）</el-checkbox>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="submitAdd" :loading="adding">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import { postForm, get } from '../api/client'
import api from '../api/client'   // 导入 api 用于 JSON 请求

const selectedDate = ref(new Date().toISOString().slice(0, 10))
const records = ref([])
const foodList = ref([])
const showAddDialog = ref(false)
const adding = ref(false)
const addMode = ref('select') // 'select' 或 'custom'

const addForm = reactive({
  mealType: 1,
  foodId: null,
  quantity: 1
})

const customFood = reactive({
  name: '',
  calories: 0,
  protein: 0,
  carbs: 0,
  fat: 0,
  fiber: 0,
  unit: '100g',
  saveToLibrary: false
})

const mealTypes = [
  { label: '早餐', value: 1 },
  { label: '午餐', value: 2 },
  { label: '晚餐', value: 3 }
]

// ---------- 加载数据 ----------
// 加载食品列表（系统 + 个人自定义）
async function loadFoods() {
  const resp = await get('/api/user/diet/availableFoods')
  if (resp.data.success) {
    foodList.value = resp.data.foodList || []
  }
}

// 加载饮食记录
async function loadData() {
  if (!selectedDate.value) return
  const resp = await get('/api/user/diet/getByDate', { params: { date: selectedDate.value } })
  if (resp.data.success) {
    records.value = resp.data.records || []
  }
}

// ---------- 辅助函数 ----------
function getMealRecords(mealType) {
  return records.value.filter(r => r.mealType === mealType)
}

// 计算某餐某营养总和（支持自定义）
function getMealTotal(mealType, nutrient) {
  const items = getMealRecords(mealType)
  let sum = 0
  items.forEach(r => {
    const qty = r.quantity || 1
    let val = 0
    if (r.foodId === -1) {
      // 自定义
      if (nutrient === 'calories') val = r.customCalories || 0
      else if (nutrient === 'protein') val = r.customProtein || 0
      else if (nutrient === 'carbs') val = r.customCarbs || 0
      else if (nutrient === 'fat') val = r.customFat || 0
      else if (nutrient === 'fiber') val = r.customFiber || 0
    } else {
      const food = r.foodItem
      if (!food) return
      if (nutrient === 'calories') val = food.caloriesPerUnit
      else if (nutrient === 'protein') val = food.proteinPerUnit
      else if (nutrient === 'carbs') val = food.carbsPerUnit
      else if (nutrient === 'fat') val = food.fatPerUnit
      else if (nutrient === 'fiber') val = food.fiberPerUnit
    }
    sum += val * qty
  })
  return sum
}

function dayTotal(nutrient) {
  let sum = 0
  mealTypes.forEach(m => {
    sum += getMealTotal(m.value, nutrient)
  })
  return sum
}

// ---------- 对话框控制 ----------
function openAddDialog() {
  addMode.value = 'select'
  addForm.foodId = null
  addForm.quantity = 1
  addForm.mealType = 1
  // 重置自定义表单
  customFood.name = ''
  customFood.calories = 0
  customFood.protein = 0
  customFood.carbs = 0
  customFood.fat = 0
  customFood.fiber = 0
  customFood.unit = '100g'
  customFood.saveToLibrary = false
  showAddDialog.value = true
}

function openAddForMeal(mealType) {
  openAddDialog()
  addForm.mealType = mealType
}

// ---------- 提交添加 ----------
async function submitAdd() {
  // ---- 从库选择 ----
  if (addMode.value === 'select') {
    if (!addForm.foodId) {
      ElMessage.warning('请选择食品')
      return
    }
    if (!addForm.quantity || addForm.quantity <= 0) {
      ElMessage.warning('请输入有效份数')
      return
    }
    adding.value = true
    try {
      const resp = await postForm('/api/user/diet/add', {
        foodId: addForm.foodId,
        quantity: addForm.quantity,
        mealType: addForm.mealType,
        recordDate: selectedDate.value
      })
      if (resp.data.success) {
        ElMessage.success('添加成功')
        showAddDialog.value = false
        await loadData()
      } else {
        ElMessage.error(resp.data.message || '添加失败')
      }
    } catch (e) {
      ElMessage.error('网络错误')
    } finally {
      adding.value = false
    }
    return
  }

  // ---- 自定义模式 ----
  if (!customFood.name.trim()) {
    ElMessage.warning('请输入食品名称')
    return
  }
  if (customFood.calories <= 0) {
    ElMessage.warning('请输入有效的热量')
    return
  }
  if (!addForm.quantity || addForm.quantity <= 0) {
    ElMessage.warning('请输入有效份数')
    return
  }

  adding.value = true
  let foodId = -1  // 默认为临时自定义

  try {
    // 1. 如果勾选“保存到个人库”，先保存自定义食品（使用 JSON 请求）
    if (customFood.saveToLibrary) {
      try {
        // ★★★ 关键修改：使用 api.post 发送 JSON，而不是 postForm ★★★
        const saveResp = await api.post('/api/user/diet/addCustomFood', {
          name: customFood.name,
          caloriesPerUnit: customFood.calories,
          proteinPerUnit: customFood.protein,
          carbsPerUnit: customFood.carbs,
          fatPerUnit: customFood.fat,
          fiberPerUnit: customFood.fiber,
          unit: customFood.unit || '100g'
        })
        if (saveResp.data.success) {
          // 保存成功，刷新列表，尝试匹配刚添加的食品
          await loadFoods()
          // 通过名称查找（注意可能重名，但这里简化）
          const found = foodList.value.find(f => f.name === customFood.name && f.creator !== 0)
          if (found) {
            foodId = found.id
            ElMessage.success('自定义食品已保存到个人库')
          } else {
            // 查找失败，降级为临时自定义
            foodId = -1
            ElMessage.warning('保存成功但未能自动关联，将作为临时记录添加')
          }
        } else {
          ElMessage.error('保存自定义食品失败，将作为临时记录添加')
          foodId = -1
        }
      } catch (saveErr) {
        console.error('保存自定义失败:', saveErr)
        ElMessage.error('保存自定义食品失败，将作为临时记录添加')
        foodId = -1
      }
    }

    // 2. 添加饮食记录（仍用 postForm，因为 /add 接口是表单格式）
    const addParams = {
      foodId: foodId,
      quantity: addForm.quantity,
      mealType: addForm.mealType,
      recordDate: selectedDate.value
    }
    // 如果是临时自定义（foodId === -1），需要传递自定义营养参数
    if (foodId === -1) {
      addParams.customName = customFood.name
      addParams.customCalories = customFood.calories
      addParams.customProtein = customFood.protein
      addParams.customCarbs = customFood.carbs
      addParams.customFat = customFood.fat
      addParams.customFiber = customFood.fiber
      addParams.customUnit = customFood.unit || '100g'
    }

    const resp = await postForm('/api/user/diet/add', addParams)
    if (resp.data.success) {
      ElMessage.success('添加成功')
      showAddDialog.value = false
      await loadData()
    } else {
      ElMessage.error(resp.data.message || '添加失败')
    }
  } catch (e) {
    ElMessage.error('网络错误')
  } finally {
    adding.value = false
  }
}

// ---------- 删除记录 ----------
async function deleteRecord(id) {
  try {
    await ElMessageBox.confirm('确定删除该记录吗？', '提示', { type: 'warning' })
    const resp = await postForm('/api/user/diet/delete', { id })
    if (resp.data.success) {
      ElMessage.success('删除成功')
      await loadData()
    } else {
      ElMessage.error(resp.data.message || '删除失败')
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('网络错误')
    }
  }
}

// ---------- 生命周期 ----------
onMounted(() => {
  loadFoods()
  loadData()
})
</script>

<style scoped>
/* 保持原有样式不变 */
.diet-page {
  padding: 24px;
}
.diet-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.date-selector {
  display: flex;
  gap: 10px;
  align-items: center;
}
.meal-card {
  margin-bottom: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  font-weight: bold;
}
.meal-total {
  font-size: 14px;
  color: #409eff;
}
.meal-items {
  min-height: 60px;
}
.food-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 6px 0;
  border-bottom: 1px solid #f0f0f0;
}
.food-name {
  font-weight: 500;
  min-width: 60px;
}
.food-detail {
  flex: 1;
  margin: 0 10px;
  font-size: 13px;
  color: #555;
}
.nutri {
  margin-left: 8px;
  color: #888;
}
.empty-tip {
  color: #bbb;
  text-align: center;
  padding: 10px 0;
}
.meal-footer {
  margin-top: 8px;
  text-align: right;
}
.summary-card {
  margin-top: 20px;
}
.summary-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}
.summary-item {
  flex: 1 1 150px;
  background: #f9f9f9;
  padding: 12px;
  border-radius: 8px;
  font-size: 14px;
}
.summary-item h4 {
  margin: 0 0 8px 0;
}
.summary-item.total {
  background: #ecf5ff;
  border: 1px solid #d9ecff;
}
</style>