const express = require('express');
const {execFile} = require('child_process');
const fs = require('fs');

const app = express();
const PORT = 8080;
app.use(express.json());
app.use(express.static('public'));

function command(cmd,args=[]){
 return new Promise(resolve=>{
  execFile(cmd,args,{timeout:5000},(err,out)=>{
   resolve(err ? null : out.trim());
  });
 });
}

app.get('/api/device',async(req,res)=>{
 const [android,model,abi,root]=await Promise.all([
  command('getprop',['ro.build.version.release']),
  command('getprop',['ro.product.model']),
  command('getprop',['ro.product.cpu.abi']),
  command('su',['-c','id'])
 ]);
 res.json({
  android:android||'Desconocido',
  model:model||'Android',
  abi:abi||'Desconocida',
  root:!!(root&&root.includes('uid=0'))
 });
});

app.get('/api/apps',async(req,res)=>{
 const output=await command('pm',['list','packages','-3']);
 res.json({
  apps:output ? output.split('\n')
   .filter(x=>x.startsWith('package:'))
   .map(x=>x.replace('package:','')) : []
 });
});

app.get('/api/battery',async(req,res)=>{
 const output=await command('termux-battery-status');
 if(!output) return res.json({available:false});
 try{
  res.json({available:true,...JSON.parse(output)});
 }catch{
  res.json({available:false});
 }
});

app.post('/api/profile',(req,res)=>{
 const profile=req.body.profile;
 if(!['normal','balanced','extreme'].includes(profile))
  return res.status(400).json({error:'Perfil inválido'});
 fs.writeFileSync('data/profile.json',JSON.stringify({
  profile,updated:new Date().toISOString()
 },null,2));
 res.json({ok:true,profile});
});

app.listen(PORT,'127.0.0.1',()=>{
 console.log('ULTRA BATTERY PRO funcionando');
 console.log('Puerto: '+PORT);
});
