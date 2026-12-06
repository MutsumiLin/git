import assert from 'node:assert/strict'
export class Client{
 cookies=new Map();csrf=null
 constructor(base){this.base=base.replace(/\/$/,'')}
 async request(path,{method='GET',body,form,status=200}={}){
  const headers={Accept:'application/json'}
  if(this.cookies.size)headers.Cookie=[...this.cookies].map(([k,v])=>`${k}=${v}`).join('; ')
  if(method!=='GET'&&this.csrf)headers[this.csrf.headerName]=this.csrf.token
  if(body!==undefined)headers['Content-Type']='application/json'
  if(form)headers['Content-Type']='application/x-www-form-urlencoded'
  const response=await fetch(this.base+path,{method,headers,body:form?new URLSearchParams(form):body===undefined?undefined:JSON.stringify(body),signal:AbortSignal.timeout(15000)})
  for(const c of response.headers.getSetCookie()){const pair=c.split(';')[0],i=pair.indexOf('=');this.cookies.set(pair.slice(0,i),pair.slice(i+1))}
  const result=await response.json();assert.equal(response.status,status,`${method} ${path}: ${JSON.stringify(result)}`);return result.data
 }
 async login(username){this.csrf=await this.request('/api/auth/csrf');await this.request('/api/auth/login',{method:'POST',form:{username,password:process.env.DEMO_PASSWORD||'GreenDemo!2026'}});this.csrf=await this.request('/api/auth/csrf');return this}
}
