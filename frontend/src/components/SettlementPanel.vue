<script setup>
import {computed,onMounted,ref} from 'vue'
import {auth} from '../stores/auth.js'
import {workspaceApi as api} from '../api/workspace.js'
import {restoreSettlement,settlementStorageKey} from '../utils/settlementDraft.js'
const props=defineProps({role:{type:String,required:true}})
const admin=computed(()=>props.role==='ADMIN'),today=new Date().toISOString().slice(0,10)
const storageKey=settlementStorageKey(auth.user.username)
let stored=null;try{stored=restoreSettlement(localStorage.getItem(storageKey))}catch{/* Storage may be unavailable. */}
const pending=ref(stored),merchant=ref(stored?.merchantId||''),cutoff=ref(stored?.cutoffDay||today)
const merchants=ref([]),page=ref(0),list=ref(null),detail=ref(null),confirming=ref(null),busy=ref(false),error=ref(''),message=ref('')
async function load(){list.value=await api.settlements(props.role,page.value)}
async function refresh(){busy.value=true;error.value='';try{await load();if(admin.value)merchants.value=await api.settlementMerchants()}catch(e){error.value=e.message}finally{busy.value=false}}
function clearPending(){pending.value=null;try{localStorage.removeItem(storageKey)}catch{/* No stale request should block this session. */}}
async function create(){
 busy.value=true;error.value='';message.value=''
 try{
  if(!pending.value){
   const body={merchantId:Number(merchant.value),cutoffDay:cutoff.value,clientRequestId:crypto.randomUUID()}
   if(!restoreSettlement(JSON.stringify(body)))throw new Error('请选择商户和有效截止日期')
   // Persist before sending: a lost response must retry the exact same request.
   localStorage.setItem(storageKey,JSON.stringify(body));pending.value=body
  }
  const result=await api.createSettlement(pending.value);clearPending()
  message.value=`批次 #${result.batch.id} ${result.duplicate?'已恢复':'已生成'}，请核对明细后确认入账。`
  page.value=0;await load()
 }catch(e){error.value=e.message;if(e.status>=400&&e.status<500&&e.status!==401)clearPending()}
 finally{busy.value=false}
}
async function view(id){busy.value=true;error.value='';try{detail.value=await api.settlement(props.role,id)}catch(e){error.value=e.message}finally{busy.value=false}}
async function confirm(){busy.value=true;error.value='';try{const result=await api.confirmSettlement(confirming.value.id);message.value=`批次 #${result.id} 已确认入账，重复确认不会重复增加商户积分。`;confirming.value=null;detail.value=null;await load()}catch(e){error.value=e.message}finally{busy.value=false}}
async function turn(delta){page.value+=delta;await refresh()}
onMounted(refresh)
</script>
<template>
 <section class="card"><div class="s3-card-heading"><div><h2>{{admin?'积分清算':'清算批次'}}</h2><p class="muted small">已核销订单按商户归集；每批最多 500 笔。仅模拟积分入账。</p></div><button class="button secondary" :disabled="busy" @click="refresh">刷新批次</button></div>
  <p v-if="error" class="notice error" role="alert">{{error}}</p><p v-if="message" class="notice success" role="status">{{message}}</p>
  <form v-if="admin" class="s3-form" @submit.prevent="create"><label>清算商户<select aria-label="清算商户" v-model="merchant" :disabled="busy||!!pending" required><option value="" disabled>请选择商户</option><option v-for="m in merchants" :key="m.id" :value="m.id">{{m.name}}</option></select></label><label>截止日期（UTC，含当日）<input v-model="cutoff" type="date" :max="today" :disabled="busy||!!pending" required></label><button class="button primary" :disabled="busy">{{pending?'重试原清算请求':'生成清算草稿'}}</button></form>
  <p v-if="admin&&pending" class="notice" role="status">上次请求结果尚未确认，当前保留原商户、日期和请求编号，请重试原请求。</p>
  <p v-if="busy&&!list" role="status">正在读取批次…</p>
  <div v-if="list" class="table-wrap"><table><thead><tr><th>批次</th><th>商户</th><th>截止日期 UTC</th><th>订单数</th><th>积分</th><th>状态</th><th>操作</th></tr></thead><tbody><tr v-for="b in list.items" :key="b.id"><td>#{{b.id}}</td><td>{{b.merchantName}}</td><td>{{b.cutoffDay}}</td><td>{{b.orderCount}}</td><td>{{b.totalPoints}}</td><td>{{b.status==='CONFIRMED'?'已入账':'待确认'}}</td><td><div class="s3-actions"><button class="button secondary" :disabled="busy" @click="view(b.id)">查看明细</button><button v-if="admin&&b.status==='DRAFT'" class="button primary" :disabled="busy" @click="confirming=b">确认入账</button></div></td></tr><tr v-if="!list.items.length"><td colspan="7">暂无清算批次。</td></tr></tbody></table></div>
  <div v-if="list" class="s3-pager"><button class="button secondary" :disabled="busy||page===0" @click="turn(-1)">上一页</button><span>第 {{page+1}} 页 · 共 {{list.total}} 批</span><button class="button secondary" :disabled="busy||(page+1)*10>=list.total" @click="turn(1)">下一页</button></div>
 </section>
 <div v-if="detail" class="modal-backdrop"><section class="modal card" role="dialog" aria-modal="true" aria-label="清算批次明细"><h2>批次 #{{detail.batch.id}} 明细</h2><p>{{detail.batch.merchantName}} · {{detail.batch.totalPoints}} 分 · {{detail.batch.orderCount}} 笔订单</p><div class="table-wrap"><table><thead><tr><th>订单</th><th>商品快照</th><th>数量</th><th>积分</th></tr></thead><tbody><tr v-for="i in detail.items" :key="i.orderId"><td>#{{i.orderId}}</td><td>{{i.productName}}</td><td>{{i.quantity}}</td><td>{{i.points}}</td></tr></tbody></table></div><button class="button secondary" @click="detail=null">关闭明细</button></section></div>
 <div v-if="confirming" class="modal-backdrop"><section class="modal card" role="dialog" aria-modal="true" aria-label="确认积分清算"><h2>确认本批次入账？</h2><p>将 {{confirming.merchantName}} 的 {{confirming.orderCount}} 笔已核销订单，共 {{confirming.totalPoints}} 分记入商户模拟积分账户。</p><p class="muted small">确认后批次不可修改，请先核对明细。</p><div class="s3-actions"><button class="button secondary" :disabled="busy" @click="confirming=null">返回检查</button><button class="button primary" :disabled="busy" @click="confirm">确认本批次入账</button></div></section></div>
</template>
