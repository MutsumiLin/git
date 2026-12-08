<script setup>
import { onMounted, ref } from 'vue'
import { workspaceApi } from '../api/workspace.js'
const report=ref(null),busy=ref(false),error=ref('')
const checks=[['citizens','市民积分账户'],['merchants','商户积分账户'],['batches','清算批次']]
async function load(){busy.value=true;error.value='';try{report.value=await workspaceApi.reconciliation()}catch(e){error.value=e.message}finally{busy.value=false}}
onMounted(load)
</script>
<template><section class="card"><div class="section-heading"><div><h2>全局对账</h2><p class="muted small">按同一数据库快照核对，异常仅提示，不自动修改余额或账本。</p></div><button class="button secondary" :disabled="busy" @click="load">{{busy?'正在核对…':'重新对账'}}</button></div><p v-if="error" class="notice error" role="alert">{{error}}</p><template v-if="report&&!error"><p :class="['notice',report.consistent?'success':'error']" role="status">{{report.consistent?'全部检查一致':'发现不一致，请保留异常编号并排查'}} · 检查时间 {{new Date(report.checkedAt).toLocaleString()}}</p><div class="reconciliation-grid"><article v-for="[key,title] in checks" :key="key"><h3>{{title}}</h3><p>已检查 {{report[key].checked}} 条 · 异常 {{report[key].issues}} 条</p><p v-if="!report[key].issues" class="muted small">余额和对应业务记录一致。</p><ul v-else><li v-for="item in report[key].examples" :key="item.id">#{{item.id}}：{{item.reason}}</li></ul><p v-if="report[key].issues>20" class="muted small">此处仅显示前20条，异常总数以计数为准。</p></article></div></template></section></template>
