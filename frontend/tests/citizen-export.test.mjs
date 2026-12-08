import test from 'node:test'
import assert from 'node:assert/strict'
import { csvText } from '../src/utils/citizenExport.js'
test('CSV preserves Chinese, BOM, quote/comma/newline and signed numbers', () => {
  assert.equal(csvText([['公交,"换乘"\n记录', -100, null]]), '\uFEFF"公交,""换乘""\n记录","-100",""\r\n')
})
test('CSV neutralizes text formulas including leading whitespace', () => {
  for (const text of ['=1+1', '+cmd', '-cmd', '@sum', ' \t=1+1']) assert.ok(csvText([[text]]).startsWith('\uFEFF"\''))
  assert.equal(csvText([['正常文本', 0]]), '\uFEFF"正常文本","0"\r\n')
})
