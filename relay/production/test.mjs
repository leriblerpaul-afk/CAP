import handler from './api/bank.mjs'
import assert from 'node:assert/strict'
import {generateKeyPairSync,verify,randomBytes} from 'node:crypto'
const {privateKey,publicKey}=generateKeyPairSync('rsa',{modulusLength:2048})
Object.assign(process.env,{EB_PEM:privateKey.export({type:'pkcs8',format:'pem'}),EB_ID:'demo',CAP_ORIGIN:'https://cap-finances-prive-72f6.vercel.app',CAP_TOKEN:randomBytes(32).toString('hex')})
let hits=0
global.fetch=async (url,options)=>{
 hits++
 const [a,b,c]=options.headers.Authorization.slice(7).split('.')
 assert(verify('RSA-SHA256',Buffer.from(a+'.'+b),publicKey,Buffer.from(c,'base64url')))
 const path=new URL(url).pathname
 assert(!path.includes('payment'))
 if(path==='/auth')assert.equal(JSON.parse(options.body).redirect_url,'https://cap-finances-prive-72f6.vercel.app/retour')
 return Response.json({'/aspsps':{aspsps:[{name:'Crédit Agricole Démo'}]},'/auth':{url:'https://cap-finances-prive-72f6.vercel.app'},'/sessions':{session_id:'s',accounts:[{uid:'u'},{uid:'card',currency:'EUR'}]},'/sessions/s':{status:'AUTHORIZED',accounts:['u','card']},'/accounts/card/transactions':{transactions:[{entry_reference:'ref',status:'HOLD'}]},'/accounts/card/balances':{balances:[]},'/accounts/u/transactions':{transactions:[{creditor_account:{iban:'test'},entry_reference:'ref'}],continuation_key:'next'},'/accounts/u/balances':{balances:[]}}[path])
}
async function call(op,over={}){
 let status
 const out=await handler({method:'POST',headers:{authorization:'Bearer '+process.env.CAP_TOKEN},body:{op,index:0,session:'s',uid:'u',state:'d4323388-204d-48ec-bf26-89db8de7a6ce',code:'demo',bank:'Crédit Agricole Démo'},...over},{setHeader(){},status(s){status=s;return this},end(){},json(x){return x}})
 return {status,out}
}
assert.equal((await call('sync',{headers:{}})).status,401)
assert.equal((await call('payment')).status,400)
assert.equal(hits,0)
assert.equal((await call('banks')).out.banks[0],'Crédit Agricole Démo')
assert.equal((await call('auth')).status,200)
assert.equal((await call('exchange')).out.session,'s')
assert.equal((await call('sync')).out.cursor,'next')
assert.equal((await call('sync',{body:{op:'sync',session:'s',index:0,uid:'other'}})).status,502)
const pair=(await call('exchange')).out.accounts
assert.equal(pair.length,2)
assert.notEqual(pair[0].identity,pair[1].identity)
const cardPage=(await call('sync',{body:{op:'sync',session:'s',index:1,uid:'card'}})).out
assert.equal(cardPage.uid,'card')
assert.equal(cardPage.transactions[0].status,'HOLD')
assert.equal(cardPage.cursor,'')
assert.equal((await call('disconnect')).status,200)
console.log('Relais simulé OK')

assert.equal((await call('auth',{body:{op:'auth',state:'bad',bank:'unknown'}})).status,400)
assert.equal((await call('sync')).out.transactions[0].creditor_account,undefined)
assert.equal((await call('sync',{method:'GET'})).status,401)
