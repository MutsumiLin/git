export const settlementStorageKey=actor=>`green-settlement-pending-${actor}`
export function restoreSettlement(raw){
 try{
  const value=JSON.parse(raw)
  if(!value||!Number.isSafeInteger(value.merchantId)||value.merchantId<1)return null
  if(typeof value.clientRequestId!=='string'||!/^[a-zA-Z0-9][a-zA-Z0-9_-]{7,63}$/.test(value.clientRequestId))return null
  if(typeof value.cutoffDay!=='string'||!/^\d{4}-\d{2}-\d{2}$/.test(value.cutoffDay))return null
  const date=new Date(`${value.cutoffDay}T00:00:00Z`)
  if(!Number.isFinite(date.getTime())||date.toISOString().slice(0,10)!==value.cutoffDay)return null
  return {merchantId:value.merchantId,clientRequestId:value.clientRequestId,cutoffDay:value.cutoffDay}
 }catch{return null}
}
