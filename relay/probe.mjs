import {randomUUID,createPrivateKey} from 'node:crypto'
import handler from './api/bank.mjs'
// Exécuté uniquement à la compilation sur Vercel. Aucun corps ou en-tête journalisé.
const log=s=>console.log('CAP_CHECK_'+s)
const {CAP_ORIGIN,CAP_TOKEN,EB_ID,EB_PEM}=process.env
async function test(){
 if(CAP_ORIGIN!=='https://cap-ais-personnel.vercel.app')return log('ORIGIN_INVALID')
 if(!/^[A-Za-z0-9]{40,128}$/.test(CAP_TOKEN||''))return log('TOKEN_FORMAT')
 if(!EB_ID)return log('ID_MISSING')
 try{createPrivateKey(EB_PEM.replaceAll('\\n','\n'))}catch{return log('PEM_INVALID')}
 const nativeFetch=global.fetch
 let sandbox=false
 global.fetch=async (url,options)=>{
  if(!sandbox){
   const app=await nativeFetch('https://api.enablebanking.com/application',{headers:options.headers,redirect:'error',signal:AbortSignal.timeout(12000)})
   log('APPLICATION_'+app.status)
   if(!app.ok)throw Error()
   const info=await app.json()
   if(info.environment!=='SANDBOX'){log('NOT_SANDBOX');throw Error()}
   sandbox=true;log('SANDBOX')
  }
  const response=await nativeFetch(url,options)
  log((url.includes('/auth')?'AUTH_':'BANKS_')+response.status)
  return response
 }
 async function run(body){
  return handler({method:'POST',headers:{authorization:'Bearer '+CAP_TOKEN},body},{setHeader(){},status(){return this},end(){},json(x){return x}})
 }
 const list=await run({op:'banks'})
 if(!list)return log('BANKS_FAILED')
 const bank=list.banks.find(s=>/mock aspsp/i.test(s))
 if(!bank)return log('MOCK_NOT_LISTED')
 const auth=await run({op:'auth',state:randomUUID(),bank})
 log(auth?.url?'AUTH_OK':'AUTH_FAILED')
}
test().catch(()=>log('NETWORK_OR_FORMAT'))
