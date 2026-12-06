// Writes demo orders and settlement batches. Run only against a dedicated demo database.
import assert from 'node:assert/strict'
import {randomUUID} from 'node:crypto'
import {readFile,writeFile,mkdir} from 'node:fs/promises'
import {dirname} from 'node:path'
import {Client} from './http-client.mjs'
const args=process.argv.slice(2),opt=k=>{const i=args.indexOf(k);return i<0?null:args[i+1]}
const base=opt('--base-url')||'http://127.0.0.1:8080',results=[]
async function check(name,fn){await fn();results.push({name,result:'PASS'});console.log('PASS '+name)}
async function main(){
 const user=await new Client(base).login('citizen'),admin=await new Client(base).login('operator'),merchant=await new Client(base).login('merchant')
 const restart=opt('--verify-restart'),upgrade=opt('--verify-upgrade')
 if(upgrade){
  const prior=JSON.parse(await readFile(upgrade,'utf8'))
  await check('V5 升级 V7 保留市民余额、商品库存和已核销订单',async()=>{assert.equal((await user.request('/api/me/points')).balance,prior.balance);assert.equal((await user.request(`/api/products/${prior.productId}`)).stock,prior.stock);assert.equal((await user.request(`/api/me/redemptions/${prior.orderId}`)).status,'REDEEMED')})
  await check('升级后原兑换编号继续幂等',async()=>{const r=await user.request('/api/me/redemptions',{method:'POST',body:prior.payload});assert.equal(r.duplicate,true);assert.equal(r.order.id,prior.orderId)})
  await check('第二轮历史已核销订单可进入第三轮清算',async()=>{const order=await user.request(`/api/me/redemptions/${prior.orderId}`);const r=await admin.request('/api/admin/settlements',{method:'POST',body:{merchantId:order.merchantId,clientRequestId:randomUUID(),cutoffDay:new Date().toISOString().slice(0,10)},status:201});assert.ok((await admin.request(`/api/admin/settlements/${r.batch.id}`)).items.some(i=>i.orderId===order.id));await admin.request(`/api/admin/settlements/${r.batch.id}/confirm`,{method:'POST'});assert.equal((await merchant.request('/api/merchant/statistics')).account.consistent,true)})
  return {results,source:upgrade}
 }
 if(restart){
  const prior=JSON.parse(await readFile(restart,'utf8'))
  await check('服务重启保留批次、商户账本、市民余额和库存',async()=>{assert.equal((await user.request('/api/me/points')).balance,prior.balance);assert.equal((await user.request(`/api/products/${prior.productId}`)).stock,prior.stock);assert.equal((await merchant.request('/api/merchant/statistics')).account.balance,prior.merchantBalance);assert.equal((await admin.request(`/api/admin/settlements/${prior.batchId}`)).batch.status,'CONFIRMED')})
  await check('重启后重新建批和确认仍不重复入账',async()=>{const replay=await admin.request('/api/admin/settlements',{method:'POST',body:prior.batchPayload});assert.equal(replay.duplicate,true);assert.equal(replay.batch.id,prior.batchId);await admin.request(`/api/admin/settlements/${prior.batchId}/confirm`,{method:'POST'});assert.equal((await merchant.request('/api/merchant/statistics')).account.balance,prior.merchantBalance);assert.equal((await merchant.request('/api/merchant/point-ledger')).total,prior.ledgerTotal)})
  return {results,source:restart}
 }
 const otherMerchant=await new Client(base).login('merchant2')
 const personalBefore=await user.request('/api/me/statistics')
 await check('行程上报更新市民统计并保持个人账本一致',async()=>{await user.request('/api/trips',{method:'POST',body:{clientTripId:randomUUID(),mode:'BIKE',distanceKm:'100.00',completedAt:new Date(Date.now()-300000).toISOString()},status:201});const s=await user.request('/api/me/statistics');assert.equal(s.tripCount,personalBefore.tripCount+1);assert.equal(s.balance,personalBefore.balance+2000);assert.equal(s.consistent,true)})
 const product=(await user.request('/api/products')).items.find(p=>p.sku==='ECO-BAG');assert.ok(product)
 const order=(await user.request('/api/me/redemptions',{method:'POST',body:{clientRequestId:randomUUID(),productId:product.id,expectedPointsPrice:product.pointsPrice,quantity:1},status:201})).order
 await check('预览核销状态且其他商户不能读取',async()=>{assert.equal((await merchant.request(`/api/merchant/redemptions/preview?verifyCode=${order.verifyCode}`)).status,'PENDING');await otherMerchant.request(`/api/merchant/redemptions/preview?verifyCode=${order.verifyCode}`,{status:404});await merchant.request('/api/merchant/redemptions/verify',{method:'POST',body:{verifyCode:order.verifyCode}})})
 const batchPayload={merchantId:order.merchantId,clientRequestId:randomUUID(),cutoffDay:new Date().toISOString().slice(0,10)}
 let batch
 await check('生成草稿归集已核销订单，重试返回同一批次',async()=>{batch=(await admin.request('/api/admin/settlements',{method:'POST',body:batchPayload,status:201})).batch;assert.ok((await admin.request(`/api/admin/settlements/${batch.id}`)).items.some(i=>i.orderId===order.id));const r=await admin.request('/api/admin/settlements',{method:'POST',body:batchPayload});assert.equal(r.duplicate,true);assert.equal(r.batch.id,batch.id)})
 const before=(await merchant.request('/api/merchant/statistics')).account.balance
 await check('确认清算只入账一次且对账一致',async()=>{for(let i=0;i<2;i++)await admin.request(`/api/admin/settlements/${batch.id}/confirm`,{method:'POST'});const s=await merchant.request('/api/merchant/statistics');assert.equal(s.account.balance,before+batch.totalPoints);assert.equal(s.account.consistent,true)})
 await check('角色和商户隔离，已归集订单不可重复建批',async()=>{await merchant.request(`/api/admin/settlements/${batch.id}/confirm`,{method:'POST',status:403});await otherMerchant.request(`/api/merchant/settlements/${batch.id}`,{status:404});await user.request('/api/admin/statistics',{status:403});await admin.request('/api/admin/settlements',{method:'POST',body:{...batchPayload,clientRequestId:randomUUID()},status:409})})
 await check('平台统计与审计能够追踪清算',async()=>{assert.ok((await admin.request('/api/admin/statistics')).settledPoints>=batch.totalPoints);assert.ok((await admin.request('/api/admin/audit-logs?size=100')).items.some(i=>i.action==='SETTLEMENT_CONFIRM'&&i.target===String(batch.id)))})
 return {results,batchPayload,batchId:batch.id,productId:product.id,balance:(await user.request('/api/me/points')).balance,stock:(await user.request(`/api/products/${product.id}`)).stock,merchantBalance:(await merchant.request('/api/merchant/statistics')).account.balance,ledgerTotal:(await merchant.request('/api/merchant/point-ledger')).total}
}
try{const result=await main();if(opt('--output')){await mkdir(dirname(opt('--output')),{recursive:true});await writeFile(opt('--output'),JSON.stringify(result,null,2)+'\n')}console.log(`${results.length} 项第三轮 HTTP 验证通过`)}catch(e){console.error(e);process.exitCode=1}
