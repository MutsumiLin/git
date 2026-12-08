import {request} from './client.js'
const root=role=>role==='ADMIN'?'/api/admin':'/api/merchant'
export const workspaceApi={
 products:role=>request(`${root(role)}/products`),
 saveProduct:(role,id,body)=>request(`${root(role)}/products${id?`/${id}`:''}`,{method:id?'PUT':'POST',body}),
 rule:()=>request('/api/carbon-rules/current'),
 publishRule:body=>request('/api/admin/carbon-rules',{method:'POST',body}),
 orders:()=>request('/api/merchant/redemptions'),
 verify:verifyCode=>request('/api/merchant/redemptions/verify',{method:'POST',body:{verifyCode}}),
 preview:verifyCode=>request(`/api/merchant/redemptions/preview?verifyCode=${encodeURIComponent(verifyCode)}`),
 searchOrders:(state='',page=0,q='')=>request(`/api/merchant/redemptions/search?q=${encodeURIComponent(q)}&state=${encodeURIComponent(state)}&page=${page}&size=10`),
 reconciliation:()=>request('/api/admin/reconciliation'),
 health:()=>request('/api/health'),
 statistics:role=>request(`${root(role)}/statistics`),
 settlements:(role,page=0)=>request(`${root(role)}/settlements?page=${page}&size=10`),
 settlement:(role,id)=>request(`${root(role)}/settlements/${id}`),
 settlementMerchants:()=>request('/api/admin/settlement-merchants'),
 createSettlement:body=>request('/api/admin/settlements',{method:'POST',body}),
 confirmSettlement:id=>request(`/api/admin/settlements/${id}/confirm`,{method:'POST'}),
 merchantLedger:(page=0)=>request(`/api/merchant/point-ledger?page=${page}&size=10`),
 audit:(page=0)=>request(`/api/admin/audit-logs?page=${page}&size=20`),
}
