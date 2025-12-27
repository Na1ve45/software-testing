/**
 * 仪表盘页面：展示当天汇总并提供新增进食/运动表单
 */
<script setup>
import { ref, onMounted } from 'vue'
import { api } from '../api'
import Chart from 'chart.js/auto'

const today = new Date().toISOString().slice(0, 10)
const summary = ref({ caloriesIn: 0, caloriesOut: 0, netCalories: 0, intakes: [], exercises: [] })
const foods = ref([])
const exercises = ref([])
const me = ref({ targetCaloriesPerDay: 2000 })
const targetInput = ref(2000)
const weightInput = ref(0)

const intakeForm = ref({ foodItemId: null, amount: 0 })
const exerciseForm = ref({ exerciseTypeId: null, durationMinutes: 30 })
const customIntake = ref(false)
const customExercise = ref(false)
const intakeCustom = ref({ name: '', unitName: '份', caloriesPerUnit: 0, amount: 0 })
const exerciseCustom = ref({ name: '', caloriesPerMinute: 0, durationMinutes: 30 })

let netChart, weightChart

async function loadAll() {
  summary.value = await api.getDailySummary(today)
  foods.value = await api.getFoods()
  exercises.value = await api.getExerciseTypes()
  me.value = await api.me()
  targetInput.value = me.value.targetCaloriesPerDay
  weightInput.value = me.value.weightKg
  const stats = await api.last7days()
  renderCharts(stats)
}

async function submitIntake() {
  if (customIntake.value) {
    if (!intakeCustom.value.name || intakeCustom.value.caloriesPerUnit <= 0 || intakeCustom.value.amount <= 0) return
    const created = await api.createFood({
      name: intakeCustom.value.name,
      unitName: intakeCustom.value.unitName || '份',
      caloriesPerUnit: intakeCustom.value.caloriesPerUnit
    })
    await api.addIntake(today, { foodItemId: created.id, amount: intakeCustom.value.amount })
    intakeCustom.value = { name: '', unitName: '份', caloriesPerUnit: 0, amount: 0 }
    customIntake.value = false
  } else {
    if (!intakeForm.value.foodItemId || intakeForm.value.amount <= 0) return
    await api.addIntake(today, intakeForm.value)
    intakeForm.value = { foodItemId: null, amount: 0 }
  }
  await loadAll()
}

async function submitExercise() {
  if (customExercise.value) {
    if (!exerciseCustom.value.name || exerciseCustom.value.caloriesPerMinute <= 0 || exerciseCustom.value.durationMinutes <= 0) return
    const created = await api.createExerciseType({
      name: exerciseCustom.value.name,
      caloriesPerMinute: exerciseCustom.value.caloriesPerMinute
    })
    await api.addExercise(today, { exerciseTypeId: created.id, durationMinutes: exerciseCustom.value.durationMinutes })
    exerciseCustom.value = { name: '', caloriesPerMinute: 0, durationMinutes: 30 }
    customExercise.value = false
  } else {
    if (!exerciseForm.value.exerciseTypeId || exerciseForm.value.durationMinutes <= 0) return
    await api.addExercise(today, exerciseForm.value)
    exerciseForm.value = { exerciseTypeId: null, durationMinutes: 30 }
  }
  await loadAll()
}

onMounted(loadAll)

function renderCharts(stats) {
  const labels = stats.days.map(d => d.date)
  const nets = stats.days.map(d => d.net)
  const weights = stats.days.map(d => d.weightKg)
  const target = stats.targetCaloriesPerDay
  const tline = stats.days.map(() => target)
  const netCtx = document.getElementById('netChart')
  const weightCtx = document.getElementById('weightChart')
  if (netChart) netChart.destroy()
  if (weightChart) weightChart.destroy()
  netChart = new Chart(netCtx, {
    type: 'line',
    data: {
      labels,
      datasets: [
        { label: '净卡路里', data: nets, borderColor: '#10b981', tension: 0.3 },
        { label: '目标卡路里', data: tline, borderColor: '#ef4444', borderDash: [5,5], tension: 0 }
      ]
    }
  })
  weightChart = new Chart(weightCtx, {
    type: 'line',
    data: {
      labels,
      datasets: [
        { label: '体重(kg)', data: weights, borderColor: '#3b82f6', tension: 0.3 },
      ]
    }
  })
}

async function updateTarget() {
  const updated = await api.updateMe({ targetCaloriesPerDay: targetInput.value })
  me.value = updated
  const stats = await api.last7days()
  renderCharts(stats)
}

async function addWeight() {
  if (weightInput.value <= 0) return
  await api.addWeight({ date: today, weightKg: weightInput.value })
  const stats = await api.last7days()
  renderCharts(stats)
}
</script>

<template>
  <div class="container">
    <h1>智慧健康管理 - 今日卡路里</h1>
    <div class="summary">
      <div class="card">
        <h3>摄入</h3>
        <p class="value">{{ summary.caloriesIn.toFixed(0) }} kcal</p>
      </div>
      <div class="card">
        <h3>消耗</h3>
        <p class="value">{{ summary.caloriesOut.toFixed(0) }} kcal</p>
      </div>
      <div class="card">
        <h3>净值</h3>
        <p class="value">{{ summary.netCalories.toFixed(0) }} kcal</p>
      </div>
    </div>

    <div class="charts">
      <div class="chart-card">
        <h2>最近7天净卡路里（目标：{{ me.targetCaloriesPerDay }}）</h2>
        <canvas id="netChart"></canvas>
      </div>
      <div class="chart-card">
        <h2>最近7天体重</h2>
        <canvas id="weightChart"></canvas>
      </div>
    </div>

    <div class="forms">
      <div class="form-card">
        <h2>更新每日目标卡路里</h2>
        <input type="number" v-model="targetInput" step="1" />
        <button @click="updateTarget">更新目标</button>
      </div>
      <div class="form-card">
        <h2>记录今日体重(kg)</h2>
        <input type="number" v-model="weightInput" min="0" step="0.1" />
        <button @click="addWeight">记录体重</button>
      </div>
      <div class="form-card">
        <h2>新增进食</h2>
        <div class="mode">
          <label><input type="checkbox" v-model="customIntake" /> 自定义食物</label>
        </div>
        <div v-if="!customIntake">
        <select v-model="intakeForm.foodItemId">
          <option :value="null">选择食物</option>
          <option v-for="f in foods" :key="f.id" :value="f.id">{{ f.name }}（{{ f.caloriesPerUnit }} kcal/{{ f.unitName }}）</option>
        </select>
        <input type="number" v-model="intakeForm.amount" min="0" step="0.1" placeholder="数量" />
        </div>
        <div v-else>
          <input v-model="intakeCustom.name" placeholder="食物名称" />
          <input v-model="intakeCustom.unitName" placeholder="单位（如：份/克）" />
          <input type="number" v-model="intakeCustom.caloriesPerUnit" min="0" step="0.1" placeholder="每单位卡路里" />
          <input type="number" v-model="intakeCustom.amount" min="0" step="0.1" placeholder="数量" />
        </div>
        <button @click="submitIntake">添加</button>
      </div>

      <div class="form-card">
        <h2>新增运动</h2>
        <div class="mode">
          <label><input type="checkbox" v-model="customExercise" /> 自定义运动</label>
        </div>
        <div v-if="!customExercise">
        <select v-model="exerciseForm.exerciseTypeId">
          <option :value="null">选择运动</option>
          <option v-for="e in exercises" :key="e.id" :value="e.id">{{ e.name }}（{{ e.caloriesPerMinute }} kcal/分钟）</option>
        </select>
        <input type="number" v-model="exerciseForm.durationMinutes" min="1" step="1" placeholder="时长（分钟）" />
        </div>
        <div v-else>
          <input v-model="exerciseCustom.name" placeholder="运动名称" />
          <input type="number" v-model="exerciseCustom.caloriesPerMinute" min="0" step="0.1" placeholder="每分钟卡路里" />
          <input type="number" v-model="exerciseCustom.durationMinutes" min="1" step="1" placeholder="时长（分钟）" />
        </div>
        <button @click="submitExercise">添加</button>
      </div>
    </div>

    <div class="lists">
      <div class="list-card">
        <h2>进食记录</h2>
        <ul>
          <li v-for="i in summary.intakes" :key="i.id">
            {{ i.foodName }}：{{ i.amount }} {{ i.unitName }}，{{ i.calories.toFixed(0) }} kcal
          </li>
        </ul>
      </div>
      <div class="list-card">
        <h2>运动记录</h2>
        <ul>
          <li v-for="e in summary.exercises" :key="e.id">
            {{ e.exerciseName }}：{{ e.durationMinutes }} 分钟，{{ e.calories.toFixed(0) }} kcal
          </li>
        </ul>
      </div>
    </div>
  </div>
</template>

<style scoped>
.container {
  max-width: 900px;
  margin: 0 auto;
  padding: 24px;
}
.summary {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}
.charts {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin: 16px 0;
}
.chart-card {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 16px;
}
.card {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 16px;
  text-align: center;
}
.value {
  font-size: 28px;
  font-weight: bold;
}
.forms {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-top: 16px;
}
.form-card, .list-card {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 16px;
}
.lists {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-top: 16px;
}
select, input {
  width: 100%;
  margin: 8px 0;
  padding: 8px;
}
button {
  padding: 8px 12px;
}
</style>
