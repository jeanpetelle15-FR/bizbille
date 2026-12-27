// Le dossier www/ est-il prêt à être publié ? node outils/verifie-www.js [www] : s'arrête avec une erreur sinon. (GitHub le lance avant chaque fabrication : une version mal signée,
// ou fabriquée avec une clé d'essai, serait refusée par tous les téléphones.)
const fs=require('fs'),path=require('path'),crypto=require('crypto'),vm=require('vm'),W=process.argv[2]||'www',lis=f=>fs.readFileSync(path.join(W,f),'utf8'),non=[];
const PUB='MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAEDwqklMfbO+1C2nnFV5I8mkZ3Om2JteiJexbDntWmW3tXbLJBPlrn0/PG7FbTI8S6X2qaCeBY3gibj689lrmfVA=='; // la clé publique de Bizbille : la même dans toutes les applis déjà installées
const ok=(v,m)=>{if(!v)non.push(m)},h=lis('game.html'),l=lis('index.html'),i=JSON.parse(lis('version.json')),e=crypto.createHash('sha256').update(h,'utf8').digest('hex');
ok(i.hash===e,'version.json ne porte pas l’empreinte de game.html');ok(i.chars===h.length,'version.json : la longueur de game.html est fausse');
ok(l.includes('var PUB="'+PUB+'"')&&h.includes('var UPD_PUB="'+PUB+'"'),'la clé publique n’est pas celle de Bizbille (fabriqué avec --essai ?)');
ok(crypto.verify('sha256',Buffer.from('bizbille\n'+i.version+'\n'+e),{key:crypto.createPublicKey({key:Buffer.from(PUB,'base64'),format:'der',type:'spki'}),dsaEncoding:'ieee-p1363'},Buffer.from(i.sig,'base64')),'la signature est mauvaise');
ok(l.includes('var BASE='+JSON.stringify({v:i.version,h:e,s:i.sig})),'le lanceur ne connaît pas cette version');ok(h.includes('var GAME_VERSION="'+i.version+'"'),'le jeu ne porte pas ce numéro de version');
ok(h.includes('LAN.bon()')&&h.includes('lanDit("fin",1)'),'le jeu ne confirme plus son démarrage au lanceur');
for(const [n,t] of [['game.html',h],['index.html',l]])for(const s of t.matchAll(/<script>([\s\S]*?)<\/script>/g))try{new vm.Script(s[1].replace(/\bimport\(/g,'importe('))}catch(x){ok(false,n+' : '+x.message)}
const F=JSON.parse(/FILES=(\[.*?\]);/.exec(lis('sw.js'))[1]).filter(f=>f!=='./'),T=fs.readdirSync(W,{recursive:true}).map(f=>f.split(path.sep).join('/')).filter(f=>fs.statSync(path.join(W,f)).isFile()&&!/^(version\.json|sw\.js)$/.test(f));
ok(F.every(f=>fs.existsSync(path.join(W,f)))&&T.every(f=>F.includes(f)),'sw.js ne connaît pas tous les fichiers (refaire www/ avec outils/mkapp.py)');
if(non.length){console.log('www/ n’est PAS prêt :\n - '+non.join('\n - '));process.exit(1)}console.log('www/ est prêt : jeu '+i.version+', bien signé, '+(T.length+2)+' fichiers');
