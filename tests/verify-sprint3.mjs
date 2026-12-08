import {readFile,access,readdir} from 'node:fs/promises'
import {resolve,relative} from 'node:path'
import assert from 'node:assert/strict'
const root=resolve(process.argv[2]||'.'),read=async name=>JSON.parse(await readFile(resolve(root,name),'utf8'))
const pom=await readFile(resolve(root,'backend/pom.xml'),'utf8')
if(!/<artifactId>green-travel<\/artifactId>\s*<version>0\.3\.0<\/version>/.test(pom)){console.log('Historical snapshot: use the current iteration file-list checker.');process.exit(0)}
const ownership=await read('docs/team/FILE_OWNERSHIP.json'),changes=await read('docs/team/SPRINT3_CHANGESET.json')
const seen=new Set(),counts={}
for(const owner of ['A','B','C','D','E','F']){
 const lines=(await readFile(resolve(root,`docs/members/sprint3/${owner}-files.txt`),'utf8')).trim().split(/\r?\n/)
 for(const file of lines){
  assert.ok(!seen.has(file),`Duplicate owner: ${file}`);seen.add(file)
  assert.equal(changes.files[file],owner,`Wrong owner: ${file}`)
  assert.equal(ownership.files[file],owner,`Cumulative ownership differs: ${file}`)
  await access(resolve(root,file));counts[owner]=(counts[owner]||0)+1
 }
}
assert.equal(seen.size,Object.keys(changes.files).length,'Member lists do not cover changeset')
for(const file of Object.keys(ownership.files))await access(resolve(root,file))
const ignored=new Set(['.git','node_modules','target','dist','.data','.mvn-local'])
async function walk(dir){for(const item of await readdir(dir,{withFileTypes:true})){if(ignored.has(item.name))continue;const full=resolve(dir,item.name);if(item.isDirectory())await walk(full);else{const file=relative(root,full).replaceAll('\\','/');if(file==='.env'||file.endsWith('.log'))continue;assert.ok(ownership.files[file],`File has no owner: ${file}`)}}}
await walk(root)
for(const p of ['.gitattributes','.github/workflows/verify.yml','backend/.mvn/wrapper/maven-wrapper.properties','deploy/.env.example'])await access(resolve(root,p))
console.log('Sprint 3 file lists are complete and disjoint:',counts)
