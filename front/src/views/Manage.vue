/**
 * 管理页面：维护食物与运动类型
 */
<script setup>
import { ref, onMounted } from 'vue'
import { api } from '../api'

const foods = ref([])
const exercises = ref([])
const foodForm = ref({ name: '', unitName: '份', caloriesPerUnit: 0 })
const exerciseForm = ref({ name: '', caloriesPerMinute: 0 })

async function loadAll() {
  foods.value = await api.getFoods()
  exercises.value = await api.getExerciseTypes()
}

async function addFood() {
  if (!foodForm.value.name || !foodForm.value.unitName || foodForm.value.caloriesPerUnit <= 0) return
  await api.createFood(foodForm.value)
  foodForm.value = { name: '', unitName: '份', caloriesPerUnit: 0 }
  await loadAll()
}

async function addExercise() {
  if (!exerciseForm.value.name || exerciseForm.value.caloriesPerMinute <= 0) return
  await api.createExerciseType(exerciseForm.value)
  exerciseForm.value = { name: '', caloriesPerMinute: 0 }
  await loadAll()
}

async function deleteFood(id) {
  await api.deleteFood(id)
  await loadAll()
}

async function deleteExercise(id) {
  await api.deleteExerciseType(id)
  await loadAll()
}

onMounted(loadAll)
</script>

<template>
  <div class="container">
    <h1>基础数据管理</h1>
    <div class="grid">
      <div class="card">
        <h2>食物</h2>
        <ul>
          <li v-for="f in foods" :key="f.id">
            {{ f.name }}（{{ f.caloriesPerUnit }} kcal/{{ f.unitName }}）
            <button @click="deleteFood(f.id)">删除</button>
          </li>
        </ul>
        <div class="form">
          <input v-model="foodForm.name" placeholder="食物名" />
          <input v-model="foodForm.unitName" placeholder="单位名，如份/克" />
          <input type="number" v-model="foodForm.caloriesPerUnit" min="0" step="0.1" placeholder="每单位卡路里" />
          <button @click="addFood">新增食物</button>
        </div>
      </div>
      <div class="card">
        <h2>运动类型</h2>
        <ul>
          <li v-for="e in exercises" :key="e.id">
            {{ e.name }}（{{ e.caloriesPerMinute }} kcal/分钟）
            <button @click="deleteExercise(e.id)">删除</button>
          </li>
        </ul>
        <div class="form">
          <input v-model="exerciseForm.name" placeholder="运动名" />
          <input type="number" v-model="exerciseForm.caloriesPerMinute" min="0" step="0.1" placeholder="每分钟卡路里" />
          <button @click="addExercise">新增运动类型</button>
        </div>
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
.grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}
.card {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 16px;
}
.form input {
  display: block;
  width: 100%;
  margin: 8px 0;
  padding: 8px;
}
.form button {
  padding: 8px 12px;
}
button {
  margin-left: 8px;
}
</style>

