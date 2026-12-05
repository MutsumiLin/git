<script setup>
import {onMounted,ref} from 'vue'
import {api} from '../api/client.js'
const data=ref(null),error=ref(''),busy=ref(false)
const modes={BUS:'公交',METRO:'地铁',BIKE:'骑行'}
async function load(){busy.value=true;error.value='';try{data.value=await api.statistics()}catch(e){error.value=e.message}finally{busy.value=false}}
onMounted(load)
</script>
<template>
  <div class="page-title"><div><span class="eyebrow">MY GREEN IMPACT</span><h1>出行统计</h1><p>回顾绿色行程，核对自己的积分积累。</p></div><button class="button secondary" :disabled="busy" @click="load">刷新统计</button></div>
  <p v-if="error" class="notice error" role="alert">{{error}}</p><p v-if="busy&&!data" role="status">正在读取统计…</p>
  <template v-if="data">
    <section class="s3-metrics"><article class="card"><span>累计行程</span><h2>{{data.tripCount}} 次</h2></article><article class="card"><span>模拟减排</span><h2>{{Number(data.savedCarbonKg).toFixed(3)}} kgCO₂e</h2></article><article class="card"><span>当前积分</span><h2>{{data.balance}} 分</h2></article></section>
    <p :class="['notice',data.consistent?'success':'error']" role="status">{{data.consistent?'账户与积分流水核对一致':'账户与流水不一致，请联系运营核查'}} · 流水净额 {{data.ledgerBalance}} 分</p>
    <section class="card"><h2>按出行方式汇总</h2><div class="table-wrap"><table><thead><tr><th>方式</th><th>次数</th><th>模拟减排 kgCO₂e</th><th>获得积分</th></tr></thead><tbody><tr v-for="m in data.modes" :key="m.mode"><td>{{modes[m.mode]||m.mode}}</td><td>{{m.trips}}</td><td>{{Number(m.savedCarbonKg).toFixed(3)}}</td><td>{{m.points}}</td></tr><tr v-if="!data.modes.length"><td colspan="4">还没有行程，请先在“我的行程”记录一次绿色出行。</td></tr></tbody></table></div></section>
    <section class="card section-gap"><h2>最近七天</h2><p class="muted small">按 UTC 日期汇总，仅显示有行程的日期。</p><div class="table-wrap"><table><thead><tr><th>日期</th><th>行程次数</th><th>模拟减排 kgCO₂e</th></tr></thead><tbody><tr v-for="d in data.days" :key="d.day"><td>{{d.day}}</td><td>{{d.trips}}</td><td>{{Number(d.savedCarbonKg).toFixed(3)}}</td></tr><tr v-if="!data.days.length"><td colspan="3">最近七天暂无行程。</td></tr></tbody></table></div></section>
  </template>
</template>
