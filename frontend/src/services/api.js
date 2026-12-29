// The only module that knows how data is stored/transported.
// Demo mode is deliberately explicit, not an automatic network fallback.
import {demoData} from './demoData';
export const mode = import.meta.env.VITE_API_MODE || 'demo';
const base = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api').replace(/\/$/,'');
const storeKey = 'workora-frontend-demo-v1';
const sessionKey = `workora-${mode}-session-v1`;
const tokenKey = `workora-${mode}-token-v1`;
const copy = value => JSON.parse(JSON.stringify(value));
const read = () => JSON.parse(localStorage.getItem(storeKey) || 'null') || copy(demoData);
const write = data => localStorage.setItem(storeKey,JSON.stringify(data));
const nextId = rows => Math.max(0,...rows.map(r=>r.id))+1;
const current = () => JSON.parse(sessionStorage.getItem(sessionKey)||'null');
const saveSession = user => {sessionStorage.setItem(sessionKey,JSON.stringify(user));return user;};
function assertRole(...roles){const user=current();const latest=read().users.find(x=>x.id===user?.id);if(!latest||latest.status==='SUSPENDED'||!roles.includes(latest.role))throw Error('You are not authorized to do this.');return latest;}
function ownedJob(data,id,user){const job=data.jobs.find(x=>x.id===Number(id));if(!job||job.employerId!==user.id)throw Error('Job not found.');return job;}
async function request(path,method='GET',body){
 const token=sessionStorage.getItem(tokenKey);
 const res=await fetch(base+path,{method,headers:{'Content-Type':'application/json',...(token?{Authorization:'Bearer '+token}:{})},...(body===undefined?{}:{body:JSON.stringify(body)})});
 const data=await res.json().catch(()=>null);
 if(!res.ok||data?.success===false)throw Error(data?.message||'Request failed ('+res.status+').');
 return data;
}
const mock={
 async login({email,password,role}){const user=read().users.find(x=>x.email.toLowerCase()===email.trim().toLowerCase()&&x.role===role);if(!user||user.status==='SUSPENDED')throw Error('Invalid account or account suspended.');const proof=await digest(password);const saved=JSON.parse(localStorage.getItem('workora-demo-verifiers')||'{}');if(saved[user.email]?saved[user.email]!==proof:password!=='demo1234')throw Error('Invalid credentials.');return saveSession(user);},
 async register(fields){if(!['worker','employer'].includes(fields.role))throw Error('Only workers and employers can register.');const data=read();const email=fields.email.trim().toLowerCase();if(data.users.some(u=>u.email===email))throw Error('This email is already registered.');const {password,...safe}=fields;const user={...safe,email,id:nextId(data.users),status:'ACTIVE'};const verifier=await digest(password);data.users.push(user);if(user.role==='worker')data.profiles.push({id:nextId(data.profiles),userId:user.id,fullName:user.fullName,title:'',skills:'',experience:'',availability:'',location:'',hourlyRate:null,bio:''});write(data);localStorage.setItem('workora-demo-verifiers',JSON.stringify({...JSON.parse(localStorage.getItem('workora-demo-verifiers')||'{}'),[email]:verifier}));return saveSession(user);},
 async jobs(){return read().jobs.filter(j=>j.status==='OPEN');},
 async job(id){const j=read().jobs.find(j=>j.id===Number(id));if(!j)throw Error('Job not found.');return j;},
 async profile(){const user=assertRole('worker');return read().profiles.find(p=>p.userId===user.id);},
 async saveProfile(fields){const user=assertRole('worker'),data=read();const i=data.profiles.findIndex(p=>p.userId===user.id);const p={...fields,id:i>=0?data.profiles[i].id:nextId(data.profiles),userId:user.id,fullName:user.fullName};if(i>=0)data.profiles[i]=p;else data.profiles.push(p);write(data);return p;},
 async myJobs(){const user=assertRole('employer');return read().jobs.filter(j=>j.employerId===user.id);},
 async saveJob(fields,id){const user=assertRole('employer'),data=read();const job=id?ownedJob(data,id,user):{id:nextId(data.jobs),employerId:user.id,employerName:user.companyName||user.fullName,status:'OPEN',createdAt:new Date().toISOString()};Object.assign(job,fields);if(!id)data.jobs.push(job);write(data);return job;},
 async closeJob(id){const u=assertRole('employer'),d=read();ownedJob(d,id,u).status='CLOSED';write(d);},
 async applications(){const u=assertRole('worker','employer');return read().applications.filter(a=>u.role==='worker'?a.workerId===u.id:a.employerId===u.id);},
 async apply(jobId,coverNote){const u=assertRole('worker'),d=read(),j=d.jobs.find(x=>x.id===Number(jobId)&&x.status==='OPEN');if(!j)throw Error('This job is no longer open.');if(d.applications.some(a=>a.jobId===j.id&&a.workerId===u.id))throw Error('You already applied.');d.applications.push({id:nextId(d.applications),jobId:j.id,workerId:u.id,workerName:u.fullName,employerId:j.employerId,jobTitle:j.title,status:'APPLIED',coverNote,appliedAt:new Date().toISOString()});write(d);},
 async updateApplication(id,status){const u=assertRole('employer'),d=read(),a=d.applications.find(x=>x.id===Number(id)&&x.employerId===u.id);if(!a)throw Error('Application not found.');if(!['APPLIED','UNDER_REVIEW','SHORTLISTED','HIRED','REJECTED'].includes(status))throw Error('Invalid status.');a.status=status;write(d);},
 async matches(id){const u=assertRole('employer'),d=read(),j=ownedJob(d,id,u);return d.profiles.filter(p=>d.users.some(x=>x.id===p.userId&&x.status!=='SUSPENDED')).map(worker=>{const tokens=x=>(x||'').toLowerCase().split(',').map(s=>s.trim()).filter(Boolean);const r=tokens(j.requiredSkills),k=tokens(worker.skills),matching=r.filter(s=>k.includes(s));const score=Math.round((r.length?matching.length/r.length:0)*65+(worker.location&&j.location.toLowerCase().includes(worker.location.toLowerCase())?20:0)+(worker.availability===j.shifts||worker.availability==='Flexible'?15:0));return {worker,score,matching,missing:r.filter(s=>!k.includes(s))};}).sort((a,b)=>b.score-a.score);},
 async report(jobId,description){const u=assertRole('worker'),d=read();if(!d.jobs.some(j=>j.id===Number(jobId)))throw Error('Job not found.');d.reports.push({id:nextId(d.reports),jobId:Number(jobId),reporterId:u.id,subject:'Job listing report',description,status:'OPEN',createdAt:new Date().toISOString()});write(d);},
 async adminData(){assertRole('admin');return read();},
 async moderateUser(id,status){const u=assertRole('admin'),d=read(),target=d.users.find(x=>x.id===Number(id));if(!target||target.role==='admin')throw Error('Cannot moderate this account.');target.status=status;write(d);},
 async moderateJob(id,status){assertRole('admin');const d=read(),j=d.jobs.find(x=>x.id===Number(id));if(!j)throw Error('Job not found.');j.status=status;write(d);},
 async resolveReport(id){assertRole('admin');const d=read(),r=d.reports.find(x=>x.id===Number(id));if(!r)throw Error('Report not found.');r.status='RESOLVED';write(d);}
};
// Local demo verifier only — not production password storage. Use synthetic credentials.
async function digest(password){const bytes=await crypto.subtle.digest('SHA-256',new TextEncoder().encode(password));return [...new Uint8Array(bytes)].map(n=>n.toString(16).padStart(2,'0')).join('');}
const live={
 async login(fields){const r=await request('/auth/login','POST',fields);if(r.token)sessionStorage.setItem(tokenKey,r.token);return saveSession(r.user);},
 async register(fields){const r=await request('/auth/register','POST',fields);if(r.token)sessionStorage.setItem(tokenKey,r.token);return saveSession(r.user);},
 jobs:()=>request('/jobs'),job:id=>request('/jobs/'+id),
 profile:()=>request('/worker-profiles/'+current().id),saveProfile:p=>request('/worker-profiles','POST',{...p,userId:current().id}),
 myJobs:()=>request('/jobs/employer/'+current().id),
 saveJob:(p,id)=>request(id?'/jobs/'+id:'/jobs',id?'PUT':'POST',p),
 closeJob:id=>request('/jobs/'+id+'/status','PATCH',{status:'CLOSED'}),
 applications:()=>request('/applications/'+current().role+'/'+current().id),
 apply:(jobId,coverNote)=>request('/applications','POST',{jobId,coverNote}),
 updateApplication:(id,status)=>request('/applications/'+id+'/status','PATCH',{status}),
 matches:id=>request('/matching/job/'+id),
 report:(jobId,description)=>request('/reports','POST',{jobId,description}),
 adminData:()=>request('/admin/overview'),
 moderateUser:(id,status)=>request('/admin/users/'+id+'/status','PATCH',{status}),
 moderateJob:(id,status)=>request('/admin/jobs/'+id+'/status','PATCH',{status}),
 resolveReport:id=>request('/admin/reports/'+id+'/resolve','PATCH')
};
export const api = {
    ...(mode === 'demo' ? mock : live),

    session: current,

    async logout() {

        try {

            if (
                mode === 'api' &&
                sessionStorage.getItem(tokenKey)
            ) {

                await request(
                    '/auth/logout',
                    'POST'
                );
            }

        } catch (error) {

            console.warn(
                'Server logout not confirmed:',
                error.message
            );

        } finally {

            sessionStorage.removeItem(sessionKey);
            sessionStorage.removeItem(tokenKey);
        }
    }
};