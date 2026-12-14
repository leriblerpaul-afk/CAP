import {createHash,sign,timingSafeEqual} from 'node:crypto'
const hash=s=>createHash('sha256').update(s).digest()
const b64=obj=>Buffer.from(JSON.stringify(obj)).toString('base64url')
const id=s=>{if(typeof s!=='string'||!/^[-a-zA-Z0-9_]{1,128}$/.test(s))throw Error();return s}
export default async function handler(req,res){
 res.setHeader('Cache-Control','private, no-store')
 res.setHeader('Referrer-Policy','no-referrer')
 res.setHeader('X-Content-Type-Options','nosniff')
 const {CAP_TOKEN,EB_ID,EB_PEM,CAP_ORIGIN}=process.env
 if(!CAP_TOKEN||CAP_TOKEN.length<40||!EB_ID||!EB_PEM||!/^https:\/\/[a-z0-9.-]+$/.test(CAP_ORIGIN))return res.status(503).end()
 if(req.method!=='POST'||!timingSafeEqual(hash(req.headers.authorization||''),hash('Bearer '+CAP_TOKEN)))return res.status(401).end()
 try{
  const {op,bank,state,code,session,index,cursor}=req.body
  const iat=Math.floor(Date.now()/1000)
  const jwt=b64({typ:'JWT',alg:'RS256',kid:EB_ID})+'.'+b64({iss:'enablebanking.com',aud:'api.enablebanking.com',iat,exp:iat+300})
  const token=jwt+'.'+sign('RSA-SHA256',Buffer.from(jwt),EB_PEM.replaceAll('\\n','\n')).toString('base64url')
  async function api(path,body,method=body?'POST':'GET'){
   const r=await fetch('https://api.enablebanking.com'+path,{method,headers:{Authorization:'Bearer '+token,'Content-Type':'application/json',Accept:'application/json'},redirect:'error',signal:AbortSignal.timeout(15000),body:body?JSON.stringify(body):undefined})
   if(!r.ok)throw Object.assign(Error(),{status:r.status})
   return method==='DELETE'?{}:r.json()
  }
  let result
  switch(op){
   case 'banks':
    result={banks:(await api('/aspsps?country=FR&service=AIS')).aspsps.map(a=>a.name)};break
   case 'auth':{
    if(typeof bank!=='string'||bank.length>180)throw Error()
    const auth=await api('/auth',{access:{valid_until:new Date(Date.now()+89*86400000).toISOString()},aspsp:{name:bank,country:'FR'},state:id(state),redirect_url:CAP_ORIGIN+'/retour',psu_type:'personal'})
    if(new URL(auth.url).protocol!=='https:')throw Error()
    result={url:auth.url};break
   }
   case 'exchange':{
    const s=await api('/sessions',{code})
    result={session:s.session_id,accounts:s.accounts.map((a,i)=>({name:a.name||a.product||('Compte '+(i+1)),currency:a.currency,identity:a.identification_hash,uid:a.uid}))};break
   }
   case 'disconnect':result=await api('/sessions/'+id(session),null,'DELETE');break
   case 'sync':{
    const s=await api('/sessions/'+id(session))
    if(s.status&&s.status!=='AUTHORIZED')return res.status(410).end()
    if(!Number.isInteger(index)||index<0)throw Error()
    const uid=id(req.body.uid);if(!s.accounts.some(a=>(a.uid??a)===uid))throw Error()
    const base='/accounts/'+uid
    const params=new URLSearchParams({date_from:new Date(Date.now()-89*86400000).toISOString().slice(0,10)})
    if(cursor)params.set('continuation_key',cursor)
    const page=await api(base+'/transactions?'+params)
    const balances=cursor?[]:(await api(base+'/balances')).balances
    result={uid,balances,transactions:page.transactions,cursor:page.continuation_key||''};break
   }
   default:return res.status(400).end()
  }
  return res.status(200).json(result)
 }catch(e){return res.status(e.status===429?429:[401,403,404].includes(e.status)&&req.body?.op==='sync'?410:502).end()}
}
