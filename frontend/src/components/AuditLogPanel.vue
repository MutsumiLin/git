<script setup>
import {onMounted,ref} from 'vue'
import {workspaceApi as api} from '../api/workspace.js'
const data=ref(null),page=ref(0),busy=ref(false),error=ref('')
const names={SETTLEMENT_CREATE:'生成清算批次',SETTLEMENT_CONFIRM:'确认清算入账',ORDER_VERIFY:'订单核销',ORDER_CREATE:'创建兑换订单',ORDER_CANCEL:'取消兑换订单',TRIP_REPORT:'上报行程',RULE_PUBLISH:'发布积分规则'}
async function load(){busy.value=true;error.value='';try{data.value=await api.audit(page.value)}catch(e){error.value=e.message}finally{busy.value=false}}
async function turn(delta){page.value+=delta;await load()}
onMounted(load)
</script>
<template><section class="card"><div class="s3-card-heading"><h2>操作审计</h2><button class="button secondary" :disabled="busy" @click="load">刷新审计</button></div><p v-if="error" class="notice error" role="alert">{{error}}</p><p v-if="busy&&!data" role="status">正在读取审计…</p><div v-if="data" class="table-wrap"><table><thead><tr><th>编号</th><th>操作人</th><th>操作</th><th>对象编号</th><th>时间</th></tr></thead><tbody><tr v-for="r in data.items" :key="r.id"><td>{{r.id}}</td><td>{{r.actor}}</td><td>{{names[r.action]||r.action}}</td><td>{{r.target}}</td><td>{{new Date(r.createdAt).toLocaleString()}}</td></tr><tr v-if="!data.items.length"><td colspan="5">暂无审计记录。</td></tr></tbody></table></div><div v-if="data" class="s3-pager"><button class="button secondary" :disabled="busy||page===0" @click="turn(-1)">上一页</button><span>第 {{page+1}} 页 · 共 {{data.total}} 条</span><button class="button secondary" :disabled="busy||(page+1)*20>=data.total" @click="turn(1)">下一页</button></div></section></template>
