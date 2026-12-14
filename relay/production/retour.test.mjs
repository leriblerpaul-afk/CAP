import fs from 'node:fs';import assert from 'node:assert/strict'
const html=fs.readFileSync(new URL("./retour.html",import.meta.url),'utf8'),script=html.split('<script>')[1].split('</script>')[0]
function run(search){
 const els={};const doc={querySelector:s=>els[s]??=({hidden:true,href:'',textContent:''})}
 new Function('location','history','document',script)({search},{replaceState(){}},doc);return els}
let e=run('?code=a%26b&state=s1')
assert.ok(e['#duo'].href.includes('package=fr.cap.finance.duo;'));assert.ok(e['#privee'].href.includes('package=fr.cap.finance.privee;'))
assert.ok(e['#duo'].href.startsWith('intent://retour?code=a%26b&state=s1#Intent;scheme=capfinanceprivee;'));assert.equal(e['#duo'].hidden,false)
e=run('?state=s1');assert.equal(e['#duo'],undefined)
console.log('retour OK')
