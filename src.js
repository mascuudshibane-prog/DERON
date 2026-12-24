import { createClient } from "https://esm.sh/@supabase/supabase-js@2.49.8";
// Vite exposes only VITE_ variables to the browser. These are public project settings,
// never place a Supabase service-role/secret key here.
const SUPABASE_URL = import.meta.env.VITE_SUPABASE_URL || "https://wkewwrnpislskxzkzyfx.supabase.co";
const SUPABASE_KEY = import.meta.env.VITE_SUPABASE_ANON_KEY || "sb_publishable_6B8Fw6ohFeUbxmqM1_sbpw_kI5KCHOY";
const supabase=createClient(SUPABASE_URL,SUPABASE_KEY);
const $=s=>document.querySelector(s);
const esc=s=>String(s??"").replace(/[&<>"']/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
let user=null,profile=null,subjects=[],activeTab="home",posts=[],notifSub=null;
function toast(s){const t=$("#toast");t.textContent=s;t.classList.remove("hidden");setTimeout(()=>t.classList.add("hidden"),3200)}
function initials(s){return esc((s||"D").trim().split(/\s+/).slice(0,2).map(x=>x[0]).join("").toUpperCase())}
function avatar(url,name){return url?'<div class="avatar"><img src="'+esc(url)+'" alt=""></div>':'<div class="avatar">'+initials(name)+'</div>'}
function date(s){return new Date(s).toLocaleString()}
function isTeacher(){return profile?.role==="teacher"}
async function boot(){
 const {data:{session}}=await supabase.auth.getSession();
 if(session){user=session.user;await loadProfile()} else showAuth();
 supabase.auth.onAuthStateChange(async(_e,s)=>{if(s){user=s.user;await loadProfile()}else{user=null;profile=null;showAuth()}});
}
function showAuth(){
 $(" #root".trim()).innerHTML='<div class="auth-wrap"><section class="auth auth-premium"><div class="auth-brand"><img src="/icon.svg" alt="DERON logo"><div><div class="auth-brand-name">DERON</div><div class="auth-tagline">SCHOOL • LEARN • GROW</div></div></div><div class="auth-heading"><h1>Ku soo dhawoow</h1><p>Gal akoonkaaga DERON</p></div><form id="login-form"><div class="field auth-field"><label for="phone">Telefoonka</label><div class="input-shell"><span class="input-icon">☎</span><input id="phone" type="tel" placeholder="+252..." autocomplete="tel" required></div></div><div class="field auth-field"><label for="password">Password</label><div class="input-shell"><span class="input-icon">▣</span><input id="password" type="password" placeholder="Geli password-kaaga" autocomplete="current-password" required><button type="button" class="password-toggle" id="toggle-password" aria-label="Muuji password">◉</button></div></div><button class="btn wide auth-submit" id="login-submit" type="submit"><span>Gal DERON</span><span aria-hidden="true">→</span></button></form><div class="auth-help"><span>Account ma lihid?</span> La xiriir maamulka dugsiga.</div><p id="auth-error" class="auth-error small" role="alert" aria-live="polite"></p><div class="auth-security"><span class="security-check">✓</span><span>Gelitaan ammaan ah</span><span class="security-dot">•</span><span>DERON School</span></div></section></div>';
 $("#login-form").onsubmit=async e=>{
  e.preventDefault();
  const phone=$("#phone").value.trim(),password=$("#password").value;
  const submit=$("#login-submit"),errorBox=$("#auth-error");
  submit.disabled=true;submit.innerHTML='<span>Waa la hubinayaa...</span>';
  errorBox.textContent="";
  // SMS-free phone-style login: map the phone number to a private synthetic email.
  // Supabase Email/Password provider must be enabled and email confirmation disabled
  // for admin-created accounts using this convention.
  const digits=phone.replace(/\\D/g,"");
  const loginEmail=digits+"@login.deron.app";
  const {error}=await supabase.auth.signInWithPassword({email:loginEmail,password});
  submit.disabled=false;submit.innerHTML='<span>Gal DERON</span><span aria-hidden="true">→</span>';
  if(error){
   const message=(error.message||"Gelitaanka wuu fashilmay.").toLowerCase();
   errorBox.textContent=message.includes("invalid login credentials")?"Telefoonka ama password-ku waa khaldan yahay, ama account-ka weli lama abuurin. La xiriir Admin-ka.":message.includes("email not confirmed")?"Admin-ku waa inuu xaqiijiyaa account-ka gudaha Supabase Auth.":error.message;
  }
 };
 $("#toggle-password").onclick=()=>{
  const field=$("#password"),show=field.type==="password";
  field.type=show?"text":"password";
  $("#toggle-password").setAttribute("aria-label",show?"Qari password":"Muuji password");
 };
}
async function loadProfile(){
 const {data,error}=await supabase.from("profiles").select("*").eq("id",user.id).single();
 if(error||!data){toast("Profile lama helin. La xiriir maamulka.");return}
 profile=data;if(!profile.is_active){await supabase.auth.signOut();return}
 const {data:s}=await supabase.from("subjects").select("*").order("name");subjects=s||[];
 await loadPosts();renderApp();subscribeRealtime();
}
function subscribeRealtime(){
 if(notifSub)supabase.removeChannel(notifSub);
 notifSub=supabase.channel("deron-live").on("postgres_changes",{event:"INSERT",schema:"public",table:"notifications",filter:"user_id=eq."+user.id},payload=>{toast(payload.new.title+": "+payload.new.message);if(activeTab==="notifications")renderNotifications()}).on("postgres_changes",{event:"INSERT",schema:"public",table:"posts"},()=>{if(activeTab==="home")loadPosts().then(renderHome)}).subscribe();
}
async function loadPosts(){
 const {data}=await supabase.from("posts").select("id,body,image_url,created_at,author_id,profiles!posts_author_id_fkey(full_name,avatar_url,role,is_verified),post_likes(user_id)").eq("is_published",true).order("created_at",{ascending:false}).limit(50);
 posts=data||[];
}
function renderApp(){
 $("#root").innerHTML='<div class="shell"><header class="topbar"><div class="brand"><div class="brand-mark">D</div><span>DERON</span></div><div class="top-actions">'+avatar(profile.avatar_url,profile.full_name)+'<button class="btn ghost" id="logout">Ka bax</button></div></header><div class="layout"><aside class="side" id="side-nav"></aside><main class="content"><div id="view"></div></main></div></div><nav class="bottomnav" id="bottom-nav"></nav>';
 $("#logout").onclick=()=>supabase.auth.signOut();
 renderNav();renderView();
}
const navItems=()=>[{id:"home",label:"Hoyga",ico:"⌂"},{id:"leaderboard",label:"Darajooyinka",ico:"🏆"},{id:"history",label:"Dhibcaha",ico:"◷"},{id:"notifications",label:"Ogeysiis",ico:"♧"},{id:"profile",label:"Profile",ico:"◉"},...(profile.role==="admin"?[{id:"admin",label:"Admin Panel",ico:"⚙"}]:[])];
function renderNav(){
 const items=navItems();const html=items.map(n=>'<button class="nav '+(activeTab===n.id?"active":"")+'" data-tab="'+n.id+'"><span>'+n.ico+'</span>'+n.label+'</button>').join("");
 $("#side-nav").innerHTML=html;$("#bottom-nav").innerHTML=items.map(n=>'<button class="'+(activeTab===n.id?"active":"")+'" data-tab="'+n.id+'"><span>'+n.ico+'</span>'+n.label+'</button>').join("");
 document.querySelectorAll("[data-tab]").forEach(b=>b.onclick=()=>{activeTab=b.dataset.tab;renderNav();renderView()});
}
function renderView(){({home:renderHome,leaderboard:renderLeaderboard,history:renderHistory,notifications:renderNotifications,profile:renderProfile,admin:renderAdmin}[activeTab]||renderHome)()}
function header(title,sub){return '<div class="welcome"><div><h1>'+title+'</h1><div class="muted small">'+sub+'</div></div><span class="badge">'+esc(profile.role.toUpperCase())+'</span></div>'}
async function renderHome(){
 const {data:myPoints}=await supabase.from("student_points").select("points").eq("student_id",user.id);
 const total=(myPoints||[]).reduce((a,x)=>a+x.points,0);
 let studentOptions=[];
 if(isTeacher()){const {data}=await supabase.from("profiles").select("id,full_name").eq("role","student").eq("is_active",true).order("full_name");studentOptions=data||[]}
 const awardPanel=isTeacher()?'<div class="panel"><h2>Dhibco sii arday</h2><div class="field"><label>Ardayga</label><select id="award-student"><option value="">Dooro arday</option>'+studentOptions.map(s=>'<option value="'+s.id+'">'+esc(s.full_name)+'</option>').join("")+'</select></div><div class="field"><label>Maaddada</label><select id="award-subject">'+subjects.map(s=>'<option value="'+s.id+'">'+esc(s.name)+'</option>').join("")+'</select></div><div class="field"><label>Dhibcaha</label><input id="award-points" type="number" min="1" max="10000" value="5"></div><div class="field"><label>Sababta (ikhtiyaari)</label><input id="award-note" placeholder="Tusaale: shaqo-guri fiican"></div><button class="btn" id="award-submit">Sii dhibcaha</button></div>':'';
 $("#view").innerHTML=header("Salaan, "+esc(profile.full_name.split(" ")[0]),"Ku soo dhawoow DERON School.")+'<div class="grid-stats"><div class="stat"><small>Wadarta dhibcaha</small><b>'+total+'</b></div><div class="stat"><small>Maaddooyinka</small><b>'+subjects.length+'</b></div><div class="stat"><small>Doorkaaga</small><b style="font-size:17px">'+esc(profile.role)+'</b></div></div>'+(isTeacher()?'<div class="panel"><h2>Qoraal cusub</h2><textarea id="post-body" rows="3" placeholder="La wadaag ardayda cashar ama ogeysiis..." style="width:100%;border:1px solid var(--line);border-radius:13px;padding:13px;resize:vertical"></textarea><div class="row between" style="margin-top:12px"><label class="file-label">＋ Sawir ku dar<input type="file" id="post-image" accept="image/*"></label><button class="btn" id="publish">Daabac</button></div></div>':'')+awardPanel+'<div class="section-title"><h2>Qoraallada macallimiinta</h2><span class="muted small">Live feed</span></div><div id="feed"></div>';
 $("#publish")?.addEventListener("click",publishPost);$("#award-submit")?.addEventListener("click",awardPoints);renderFeed();
}
async function awardPoints(){
 const student_id=$("#award-student").value,subject_id=$("#award-subject").value,points=Number($("#award-points").value),note=$("#award-note").value.trim();
 if(!student_id||!subject_id||!Number.isInteger(points)||points<1||points>10000){toast("Hubi ardayga, maaddada iyo dhibcaha.");return}
 const {error}=await supabase.from("student_points").insert({student_id,subject_id,points,note});
 if(error){toast(error.message);return}
 toast("Dhibcaha ardayga waa la diiwaangeliyay.");$("#award-note").value="";$("#award-points").value="5";
}
function renderFeed(){
 $("#feed").innerHTML=posts.length?posts.map(p=>{const author=p.profiles||{};const liked=(p.post_likes||[]).some(x=>x.user_id===user.id);return '<article class="post"><div class="post-head">'+avatar(author.avatar_url,author.full_name)+'<div><div class="post-name">'+esc(author.full_name||"Macallin")+(author.role==="teacher"&&author.is_verified?' <span class="verified">✓</span>':'')+'</div><time>'+date(p.created_at)+'</time></div></div><div class="post-body">'+esc(p.body)+'</div>'+(p.image_url?'<img class="post-img" src="'+esc(p.image_url)+'" alt="Sawirka qoraalka">':'')+'<div class="post-actions"><button class="'+(liked?"liked":"")+'" data-like="'+p.id+'">'+(liked?"♥":"♡")+' '+(p.post_likes||[]).length+' Like</button></div></article>'}).join(""):'<div class="panel empty">Weli qoraal lama daabicin.</div>';
 document.querySelectorAll("[data-like]").forEach(b=>b.onclick=()=>toggleLike(b.dataset.like));
}
async function publishPost(){
 const body=$("#post-body").value.trim(),file=$("#post-image").files[0];if(!body&&!file){toast("Qoraal ama sawir ku dar.");return}
 let image_url=null;if(file){if(file.size>10*1024*1024){toast("Sawirku waa inuu ka yaraadaa 10MB.");return}const path=user.id+"/"+crypto.randomUUID()+"."+file.name.split(".").pop();const {error}=await supabase.storage.from("deron-posts").upload(path,file,{upsert:false});if(error){toast(error.message);return}image_url=supabase.storage.from("deron-posts").getPublicUrl(path).data.publicUrl}
 const {error}=await supabase.from("posts").insert({body:body||"Sawir cusub",image_url,is_published:true});if(error){toast(error.message);return}
 toast("Qoraalka waa la daabacay.");await loadPosts();renderHome();
}
async function toggleLike(post_id){
 const {data:existing}=await supabase.from("post_likes").select("id").eq("post_id",post_id).eq("user_id",user.id).maybeSingle();
 const res=existing?await supabase.from("post_likes").delete().eq("id",existing.id):await supabase.from("post_likes").insert({post_id,user_id:user.id});
 if(res.error)toast(res.error.message);else{await loadPosts();renderFeed()}
}
async function renderLeaderboard(){
 $("#view").innerHTML=header("Darajooyinka","Ardayda ugu dhibcaha badan maaddo kasta.")+'<div class="panel"><div class="field"><label>Dooro maaddada</label><select id="rank-subject">'+subjects.map(s=>'<option value="'+s.id+'">'+esc(s.name)+'</option>').join("")+'</select></div><div id="rank-list"></div></div>';
 $("#rank-subject").onchange=loadLeaderboard;loadLeaderboard();
}
async function loadLeaderboard(){
 const id=$("#rank-subject").value;const {data,error}=await supabase.from("student_leaderboard").select("*").eq("subject_id",id).order("total_points",{ascending:false}).limit(100);
 $("#rank-list").innerHTML=error?'<p class="muted">'+esc(error.message)+'</p>':(data||[]).map((r,i)=>'<div class="row between" style="padding:12px 0;border-bottom:1px solid var(--line)"><div class="row"><div class="rank">'+(i+1)+'</div>'+avatar(r.avatar_url,r.full_name)+'<b>'+esc(r.full_name)+'</b></div><b>'+r.total_points+' pts</b></div>').join("")||'<div class="empty">Weli dhibco ma jiraan.</div>';
}
async function renderHistory(){
 const {data,error}=await supabase.from("student_points").select("*,subjects(name),profiles!student_points_teacher_id_fkey(full_name)").eq("student_id",user.id).order("created_at",{ascending:false}).limit(100);
 $("#view").innerHTML=header("Taariikhda dhibcaha","Dhibcahaaga iyo maaddooyinka.")+'<div class="panel">'+(error?esc(error.message):(data||[]).map(x=>'<div class="row between" style="padding:13px 0;border-bottom:1px solid var(--line)"><div><b>'+esc(x.subjects?.name||"Maaddo")+'</b><div class="muted small">'+esc(x.note||"Dhibco la bixiyay")+' · '+date(x.created_at)+'</div></div><b style="color:var(--green)">+'+x.points+'</b></div>').join("")||'<div class="empty">Dhibco weli laguma siin.</div>')+'</div>';
}
async function renderNotifications(){
 const {data,error}=await supabase.from("notifications").select("*").eq("user_id",user.id).order("created_at",{ascending:false}).limit(60);
 $("#view").innerHTML=header("Ogeysiisyada","Wararka cusub ee dugsiga.")+'<div class="panel">'+(error?esc(error.message):(data||[]).map(n=>'<div style="padding:13px 0;border-bottom:1px solid var(--line)"><div class="row between"><b>'+esc(n.title)+'</b>'+(n.is_read?'':'<span class="badge">CUSUB</span>')+'</div><p class="muted">'+esc(n.message)+'</p><small class="muted">'+date(n.created_at)+'</small></div>').join("")||'<div class="empty">Ogeysiis ma jiro.</div>')+'</div>';
 await supabase.from("notifications").update({is_read:true}).eq("user_id",user.id).eq("is_read",false);
}
function renderProfile(){
 $("#view").innerHTML=header("Profile-kaaga","Xogtaada gaarka ah.")+'<div class="panel"><div class="row" style="margin-bottom:20px">'+avatar(profile.avatar_url,profile.full_name)+'<div><b>'+esc(profile.full_name)+'</b><div class="muted small">'+esc(profile.role)+(profile.is_verified?' · ✓ Verified':'')+'</div></div></div><div class="field"><label>Magaca oo buuxa</label><input id="edit-name" value="'+esc(profile.full_name)+'"></div><div class="field"><label>Bio</label><textarea id="edit-bio" rows="3">'+esc(profile.bio||"")+'</textarea></div><div class="field"><label>Sawirka profile-ka</label><input type="file" id="avatar-file" accept="image/*"></div><button class="btn" id="save-profile">Kaydi isbeddelka</button></div>';
 $("#save-profile").onclick=saveProfile;
}
async function saveProfile(){
 const full_name=$("#edit-name").value.trim(),bio=$("#edit-bio").value.trim(),file=$("#avatar-file").files[0];if(!full_name){toast("Magaca geli.");return}
 let avatar_url=profile.avatar_url;
 if(file){if(file.size>5*1024*1024){toast("Sawirku waa inuu ka yaraadaa 5MB.");return}const path=user.id+"/"+crypto.randomUUID()+"."+file.name.split(".").pop();const {error}=await supabase.storage.from("deron-avatars").upload(path,file);if(error){toast(error.message);return}avatar_url=supabase.storage.from("deron-avatars").getPublicUrl(path).data.publicUrl}
 const {error}=await supabase.from("profiles").update({full_name,bio,avatar_url}).eq("id",user.id);if(error){toast(error.message);return}profile={...profile,full_name,bio,avatar_url};toast("Profile-ka waa la kaydiyay.");renderProfile();
}
async function renderAdmin(){
 if(profile.role!=="admin"){activeTab="home";renderNav();renderHome();return}
 const {data:users}=await supabase.from("profiles").select("id,full_name,phone,role,is_active,is_verified,created_at").order("created_at",{ascending:false}).limit(150);
 $("#view").innerHTML=header("Admin Panel","Maamul accounts-ka macallimiinta iyo ardayda.")+'<div class="panel"><h2>Samee account cusub</h2><div class="field"><label>Magaca oo buuxa</label><input id="new-name" placeholder="Magaca qofka"></div><div class="field"><label>Telefoonka caalamiga ah</label><input id="new-phone" placeholder="+252..."></div><div class="field"><label>Doorka</label><select id="new-role"><option value="student">Student</option><option value="teacher">Teacher</option></select></div><button class="btn" id="create-user">Abuur account + password</button><div id="created-result"></div></div><div class="panel"><div class="section-title"><h2>Users</h2><span class="badge">'+(users||[]).length+' accounts</span></div><div style="overflow:auto"><table class="table"><thead><tr><th>Magac</th><th>Role</th><th>Status</th><th>Action</th></tr></thead><tbody>'+(users||[]).map(u=>'<tr><td>'+esc(u.full_name)+'<div class="muted small">'+esc(u.phone||"")+'</div></td><td>'+esc(u.role)+'</td><td>'+(u.is_active?'Active':'Disabled')+'</td><td>'+(u.id===user.id?'Adiga':'<button class="btn '+(u.is_active?'danger':'secondary')+'" data-user-action="'+(u.is_active?'disable':'enable')+'" data-user-id="'+u.id+'">'+(u.is_active?'Disable':'Enable')+'</button> <button class="btn ghost" data-user-action="delete" data-user-id="'+u.id+'">Delete</button>')+'</td></tr>').join("")+'</tbody></table></div></div>';
 $("#create-user").onclick=createAccount;
 document.querySelectorAll("[data-user-action]").forEach(b=>b.onclick=()=>manageAccount(b.dataset.userAction,b.dataset.userId));
}
async function createAccount(){
 const full_name=$("#new-name").value.trim(),phone=$("#new-phone").value.trim(),role=$("#new-role").value;
 const {data:{session}}=await supabase.auth.getSession();
 const res=await fetch(SUPABASE_URL+"/functions/v1/deron-admin",{method:"POST",headers:{Authorization:"Bearer "+session.access_token,apikey:SUPABASE_KEY,"Content-Type":"application/json"},body:JSON.stringify({action:"create",full_name,phone,role})});
 const result=await res.json();if(!res.ok){toast(result.error||"Account lama abuurin.");return}
 $("#created-result").innerHTML='<div class="notice"><b>Account waa la sameeyay. Password-kan hal mar ayuu muuqanayaa.</b><br>Magac: '+esc(result.user.full_name)+'<br>Telefoon: '+esc(result.user.phone)+'<br>Password: <b>'+esc(result.temporary_password)+'</b><br><button class="btn secondary" id="copy-pass" style="margin-top:10px">Copy password</button></div>';
 $("#copy-pass").onclick=()=>navigator.clipboard.writeText(result.temporary_password).then(()=>toast("Password waa la koobiyeeyay."));
 toast("Account waa la sameeyay.");
}
async function manageAccount(action,user_id){
 if(!confirm(action==="delete"?"Ma hubtaa inaad tirtirayso account-kan?":"Ma hubtaa inaad beddelayso xaaladda account-kan?"))return;
 const {data:{session}}=await supabase.auth.getSession();
 const res=await fetch(SUPABASE_URL+"/functions/v1/deron-admin",{method:"POST",headers:{Authorization:"Bearer "+session.access_token,apikey:SUPABASE_KEY,"Content-Type":"application/json"},body:JSON.stringify({action,user_id})});
 const data=await res.json();if(!res.ok){toast(data.error||"Action failed");return}toast("Waa la dhammeeyay.");renderAdmin();
}
boot();
