const DAY = 86400000;
const cors = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "Content-Type, Authorization",
  "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
  "Cache-Control": "no-store"
};
function reply(data,status=200){return new Response(JSON.stringify(data),{status,headers:{...cors,"Content-Type":"application/json; charset=utf-8"}})}
async function body(req){try{return await req.json()}catch{return {}}}
async function sha(s){const b=await crypto.subtle.digest("SHA-256",new TextEncoder().encode(String(s)));return [...new Uint8Array(b)].map(x=>x.toString(16).padStart(2,"0")).join("")}
function isAdmin(req,env){const h=req.headers.get("Authorization")||"";return h.startsWith("Bearer ")&&constantEqual(h.slice(7),env.ADMIN_TOKEN||"")}
function constantEqual(a,b){if(!a||!b||a.length!==b.length)return false;let n=0;for(let i=0;i<a.length;i++)n|=a.charCodeAt(i)^b.charCodeAt(i);return n===0}
function makeKey(){const chars="ABCDEFGHJKLMNPQRSTUVWXYZ23456789";const bytes=crypto.getRandomValues(new Uint8Array(16));let s=[];for(let g=0;g<4;g++){let p="";for(let i=0;i<4;i++)p+=chars[bytes[g*4+i]%chars.length];s.push(p)}return "ZN-"+s.join("-")}
function publicRow(r){return{id:r.id,licenseId:r.license_id||null,durationDays:r.duration_days,createdAt:r.created_at,activatedAt:r.activated_at,expiresAt:r.expires_at,status:r.status,deviceTag:r.device_tag||null}}
async function handle(req,env){
 const url=new URL(req.url),p=url.pathname;
 if(req.method==="OPTIONS")return new Response(null,{status:204,headers:cors});
 if(p==="/health"&&req.method==="GET")return reply({ok:true,service:"zoyy-nebula-license",time:Date.now()});
 if(p==="/api/activate"&&req.method==="POST"){
  const b=await body(req),key=String(b.key||"").trim().toUpperCase(),device=String(b.deviceId||"");
  if(!/^ZN-[A-Z2-9]{4}(?:-[A-Z2-9]{4}){3}$/.test(key)||device.length<16||device.length>128)return reply({ok:false,error:"Format key atau identitas instalasi tidak valid."},400);
  const r=await env.DB.prepare("SELECT * FROM licenses WHERE key_hash=?").bind(await sha(key)).first();
  if(!r)return reply({ok:false,error:"License key tidak ditemukan."},404);
  if(r.status==="REVOKED")return reply({ok:false,error:"License key sudah dicabut."},403);
  const dh=await sha(device);
  // Atomic compare-and-set: two devices cannot claim the same unused key.
  const now=Date.now(),exp=r.duration_days===0?null:now+r.duration_days*DAY;
  const proposedLicenseId=crypto.randomUUID(),tag=dh.slice(0,12).toUpperCase();
  await env.DB.prepare("UPDATE licenses SET device_hash=COALESCE(device_hash,?),device_tag=COALESCE(device_tag,?),activated_at=COALESCE(activated_at,?),expires_at=CASE WHEN activated_at IS NULL THEN ? ELSE expires_at END,status=CASE WHEN status='UNUSED' THEN 'ACTIVE' ELSE status END,license_id=COALESCE(license_id,?) WHERE id=? AND (device_hash IS NULL OR device_hash=?)").bind(dh,tag,now,exp,proposedLicenseId,r.id,dh).run();
  const row=await env.DB.prepare("SELECT * FROM licenses WHERE id=?").bind(r.id).first();
  if(!row||!row.device_hash||row.device_hash!==dh)return reply({ok:false,status:"DEVICE_MISMATCH",error:"License key sudah terikat ke instalasi lain."},409);
  if(row.status==="REVOKED")return reply({ok:false,status:"REVOKED",error:"License key sudah dicabut."},403);
  if(row.expires_at!==null&&row.expires_at!==undefined&&Date.now()>=row.expires_at){await env.DB.prepare("UPDATE licenses SET status='EXPIRED' WHERE id=?").bind(row.id).run();return reply({ok:false,status:"EXPIRED",error:"Masa berlaku lisensi sudah habis."},403)}
  if(row.status!=="ACTIVE"||!row.license_id)return reply({ok:false,status:"INVALID",error:"Status lisensi tidak valid."},403);
  return reply({ok:true,licenseId:row.license_id,expiresAt:row.expires_at,status:row.status});
 }
 if(p==="/api/validate"&&req.method==="POST"){
  const b=await body(req),id=String(b.licenseId||""),device=String(b.deviceId||"");
  const r=await env.DB.prepare("SELECT * FROM licenses WHERE license_id=?").bind(id).first();
  if(!r||!r.device_hash||r.device_hash!==await sha(device))return reply({ok:false,status:"INVALID",error:"Lisensi tidak cocok dengan instalasi ini."},403);
  if(r.status==="REVOKED")return reply({ok:false,status:"REVOKED",error:"Lisensi telah dicabut oleh admin."},403);
  if(r.status!=="ACTIVE")return reply({ok:false,status:"INVALID",error:"Status lisensi tidak aktif."},403);
  if(r.expires_at!==null&&r.expires_at!==undefined&&Date.now()>=r.expires_at){await env.DB.prepare("UPDATE licenses SET status='EXPIRED' WHERE id=?").bind(r.id).run();return reply({ok:false,status:"EXPIRED",error:"Masa berlaku lisensi sudah habis."},403)}
  return reply({ok:true,status:"ACTIVE",licenseId:r.license_id,expiresAt:r.expires_at,deviceTag:r.device_tag||null});
 }
 if(p.startsWith("/admin/api/")){
  if(!isAdmin(req,env))return reply({ok:false,error:"Unauthorized"},401);
  if(p==="/admin/api/keys"&&req.method==="POST"){
   const b=await body(req),days=Number(b.days),count=Number(b.count||1);
   if(![0,1,2,7,30,365].includes(days)||!Number.isInteger(count)||count<1||count>100)return reply({ok:false,error:"Durasi harus Lifetime, 1, 2, 7, 30, atau 365 hari dan jumlah 1-100."},400);
   const keys=[];
   for(let i=0;i<count;i++){let key,kh;do{key=makeKey();kh=await sha(key)}while(await env.DB.prepare("SELECT id FROM licenses WHERE key_hash=?").bind(kh).first());
    const id=crypto.randomUUID(),now=Date.now();await env.DB.prepare("INSERT INTO licenses(id,key_hash,duration_days,created_at,status) VALUES(?,?,?,?,'UNUSED')").bind(id,kh,days,now).run();keys.push({key,id,durationDays:days,createdAt:now,status:"UNUSED"});
   }
   return reply({ok:true,keys},201);
  }
  if(p==="/admin/api/keys"&&req.method==="GET"){
   const offset=Math.max(0,Math.floor(Number(url.searchParams.get("offset")||0)));
   if(!Number.isSafeInteger(offset))return reply({ok:false,error:"Offset tidak valid."},400);
   const [{results=[]},count]=await Promise.all([
    env.DB.prepare("SELECT * FROM licenses ORDER BY created_at DESC,id DESC LIMIT 500 OFFSET ?").bind(offset).all(),
    env.DB.prepare("SELECT COUNT(*) AS total FROM licenses").first()
   ]);
   const total=Number(count?.total||0);
   return reply({ok:true,keys:results.map(publicRow),total,offset,hasMore:offset+results.length<total});
  }
  if(p==="/admin/api/revoke"&&req.method==="POST"){
   const b=await body(req),id=String(b.id||"");const r=await env.DB.prepare("SELECT id FROM licenses WHERE id=?").bind(id).first();if(!r)return reply({ok:false,error:"Lisensi tidak ditemukan."},404);
   await env.DB.prepare("UPDATE licenses SET status='REVOKED' WHERE id=?").bind(id).run();return reply({ok:true});
  }
  return reply({ok:false,error:"Admin endpoint tidak ditemukan."},404);
 }
 if((p==="/"||p==="/admin")&&env.ASSETS)return env.ASSETS.fetch(new Request(new URL("/index.html",req.url),req));
 return reply({ok:false,error:"Not found"},404);
}
export default {async fetch(req,env){try{return await handle(req,env)}catch(e){console.error(e);return reply({ok:false,error:"Internal server error"},500)}}};
