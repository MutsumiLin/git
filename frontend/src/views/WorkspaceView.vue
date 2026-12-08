<script setup>
import {computed,onMounted,ref} from 'vue'
import {auth} from '../stores/auth.js'
import {workspaceApi as api} from '../api/workspace.js'
import ProductEditor from '../components/ProductEditor.vue'
import RulesPanel from '../components/RulesPanel.vue'
import FulfillmentPanel from '../components/FulfillmentPanel.vue'
import SettlementPanel from '../components/SettlementPanel.vue'
import OperationsStatsPanel from '../components/OperationsStatsPanel.vue'
import ReconciliationPanel from '../components/ReconciliationPanel.vue'
import AuditLogPanel from '../components/AuditLogPanel.vue'
const admin=computed(()=>auth.user.role==='ADMIN'),tab=ref('products'),rule=ref(null),health=ref(null),error=ref('')
const tabs=computed(()=>admin.value?[['products','商品运营'],['rules','积分规则'],['settlements','积分清算'],['statistics','平台统计'],['reconciliation','全局对账'],['audit','操作审计']]:[['products','本店商品'],['orders','订单核销'],['settlements','清算批次'],['statistics','本店统计']])
async function refresh(){error.value='';try{const [r,h]=await Promise.all([api.rule(),api.health()]);rule.value=r.rule;health.value=h}catch(e){error.value=e.message}}
onMounted(refresh)
</script>
<template><div class="page-title"><div><span class="eyebrow">{{admin?'平台运营空间':'入驻商户空间'}}</span><h1>{{admin?'运营工作台':'商户工作台'}}</h1><p>{{admin?'管理商品和规则，确认积分清算，查看平台统计与操作审计。':'维护本店商品，核销兑换券，核对清算批次与积分账本。'}}</p></div><button class="button secondary" @click="refresh">刷新规则</button></div><p v-if="error" class="notice error" role="alert">{{error}}</p><section class="workspace-bottom"><article class="card"><span class="eyebrow green">当前模拟规则</span><h2>{{rule?.versionName||'读取中…'}}</h2><p class="muted small">每 kgCO2e {{rule?.pointsPerKg||'—'}} 分 · 新规则不重算历史行程</p></article><article class="card"><span class="eyebrow green">服务状态</span><h2>{{health?.status==='UP'?'运行正常':'读取中…'}}</h2><p class="muted small">最终版 1.0 · 已核销订单归集 · 模拟积分清算</p></article></section><nav class="workspace-tabs" aria-label="工作台功能"><button v-for="t in tabs" :key="t[0]" :class="['button',tab===t[0]?'primary':'secondary']" @click="tab=t[0]">{{t[1]}}</button></nav><ProductEditor v-if="tab==='products'" :role="auth.user.role" :merchant-id="auth.user.merchantId"/><RulesPanel v-if="tab==='rules'&&admin"/><FulfillmentPanel v-if="tab==='orders'&&!admin"/><SettlementPanel v-if="tab==='settlements'" :role="auth.user.role"/><OperationsStatsPanel v-if="tab==='statistics'" :role="auth.user.role"/><ReconciliationPanel v-if="tab==='reconciliation'&&admin"/><AuditLogPanel v-if="tab==='audit'&&admin"/></template>
