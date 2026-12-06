import test from 'node:test'
import assert from 'node:assert/strict'
import {restoreSettlement,settlementStorageKey} from '../src/utils/settlementDraft.js'
const original={merchantId:1,clientRequestId:'stable-key-123',cutoffDay:'2026-12-01'}
test('retry restores the original merchant, key and cutoff without extra fields',()=>assert.deepEqual(restoreSettlement(JSON.stringify({...original,unexpected:1})),original))
test('different operators have separate pending request storage',()=>assert.notEqual(settlementStorageKey('operator'),settlementStorageKey('operator2')))
test('corrupt, incomplete or invalid pending input is rejected',()=>{
 for(const raw of ['{','null','{}',JSON.stringify({...original,merchantId:0}),JSON.stringify({...original,clientRequestId:'short'}),JSON.stringify({...original,cutoffDay:null})])assert.equal(restoreSettlement(raw),null)
})
test('impossible calendar dates cannot be restored',()=>{
 assert.equal(restoreSettlement(JSON.stringify({...original,cutoffDay:'2026-02-30'})),null)
 assert.equal(restoreSettlement(JSON.stringify({...original,cutoffDay:'2026-99-01'})),null)
})
