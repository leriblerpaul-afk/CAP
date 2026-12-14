import {sign} from 'node:crypto'
const {EB_ID,EB_PEM,CAP_TOKEN,CAP_ORIGIN}=process.env
function fail(reason){console.log('CAP_CHECK_'+reason);process.exit(1)}
if(CAP_ORIGIN!=='https://cap-finances-prive-72f6.vercel.app')fail('ORIGIN')
if(!/^[a-zA-Z0-9]{40,128}$/.test(CAP_TOKEN||''))fail('TOKEN_FORMAT')
const b64=obj=>Buffer.from(JSON.stringify(obj)).toString('base64url')
try{
 const iat=Math.floor(Date.now()/1000)
 const data=b64({typ:'JWT',alg:'RS256',kid:EB_ID})+'.'+b64({iss:'enablebanking.com',aud:'api.enablebanking.com',iat,exp:iat+300})
 const jwt=data+'.'+sign('RSA-SHA256',Buffer.from(data),EB_PEM.replaceAll('\\n','\n')).toString('base64url')
 async function get(path){
  const res=await fetch('https://api.enablebanking.com/'+path,{headers:{Authorization:'Bearer '+jwt},redirect:'error',signal:AbortSignal.timeout(15000)})
  if(!res.ok)fail('HTTP_'+res.status)
  return res.json()
 }
 const app=await get('application')
 if(app.environment!=='PRODUCTION'||!app.active)fail('INACTIVE')
 if(!app.redirect_urls.includes(CAP_ORIGIN+'/retour'))fail('REDIRECT')
 if(!app.services.includes('AIS')||app.services.includes('PIS'))fail('SERVICES')
 console.log('CAP_CHECK_PRODUCTION_AIS_OK')
 const list=await get('aspsps?country=FR&service=AIS')
 if(!list.aspsps.some(b=>/agricole/i.test(b.name)))fail('BANK_NOT_FOUND')
 console.log('CAP_CHECK_CA_OK')
}catch{fail('SIGNATURE_OR_NETWORK')}
