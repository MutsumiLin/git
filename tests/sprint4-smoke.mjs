// Read-only checks by default. --prior also replays an existing request idempotently.
// Run only on a dedicated course demo database when --prior is used.
import assert from 'node:assert/strict'
import { readFile,writeFile } from 'node:fs/promises'
import { Client } from './http-client.mjs'
const args=process.argv.slice(2),opt=k=>{const i=args.indexOf(k);return i<0?null:args[i+1]}
const base=opt('--base-url')||'http://127.0.0.1:8080',results=[]
async function check(name,fn){await fn();results.push({name,result:'PASS'});console.log('PASS '+name)}
try {
 const citizen=await new Client(base).login('citizen'),admin=await new Client(base).login('operator'),merchant=await new Client(base).login('merchant')
 await check('最终版本与所有页面直接刷新可用',async()=>{
  assert.equal((await citizen.request('/api/health')).version,'1.0.0')
  for(const path of ['/','/login','/help','/wallet','/workspace']){const response=await fetch(base+path);assert.equal(response.status,200);assert.ok((await response.text()).includes('<div id="app">'))}
 })
 await check('静态资源可读且未知API没有变成HTML',async()=>{
  const html=await (await fetch(base+'/login')).text(),asset=html.match(/src="([^"]+\.js)"/)[1]
  assert.equal((await fetch(base+asset)).status,200)
  const unknown=await fetch(base+'/api/no-such-api');assert.equal(unknown.status,401);assert.ok(!(await unknown.text()).includes('<div id="app">'))
 })
 await check('全局对账一致与角色边界',async()=>{
  assert.equal((await admin.request('/api/admin/reconciliation')).consistent,true)
  await citizen.request('/api/admin/reconciliation',{status:403});await merchant.request('/api/admin/reconciliation',{status:403})
 })
 if(opt('--prior')){
  const prior=JSON.parse(await readFile(opt('--prior'),'utf8'))
  await check('升级或重启保留市民余额、库存和商户账本',async()=>{
   assert.equal((await citizen.request('/api/me/points')).balance,prior.balance)
   assert.equal((await citizen.request('/api/products/'+prior.productId)).stock,prior.stock)
   assert.equal((await merchant.request('/api/merchant/statistics')).account.balance,prior.merchantBalance)
   assert.equal((await merchant.request('/api/merchant/point-ledger')).total,prior.ledgerTotal)
  })
  await check('旧清算请求重放及确认不重复入账',async()=>{
   const replay=await admin.request('/api/admin/settlements',{method:'POST',body:prior.batchPayload})
   assert.equal(replay.duplicate,true);assert.equal(replay.batch.id,prior.batchId)
   await admin.request('/api/admin/settlements/'+prior.batchId+'/confirm',{method:'POST'})
   assert.equal((await merchant.request('/api/merchant/statistics')).account.balance,prior.merchantBalance)
  })
 }
 if(opt('--output'))await writeFile(opt('--output'),JSON.stringify({results},null,2)+'\n')
 console.log(`${results.length} final HTTP checks passed`)
}catch(e){console.error(e);process.exitCode=1}
