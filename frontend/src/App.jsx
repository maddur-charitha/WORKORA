import React,{useState,useEffect} from 'react';
import {api,mode} from './services/api';
import {Landing,PublicHeader,Footer,Employers,AuthPage,Browse,JobDetail} from './pages/Public';
import {PortalShell,WorkerDashboard,WorkerProfile,Applications,EmployerDashboard,MyJobs,JobEditor,Matches,Admin} from './pages/Portals';
import {Link,homeFor,navigate} from './components/ui';
function readRoute(){const raw=location.hash.slice(1)||'/';const [path,q='']=raw.split('?');return {path,query:new URLSearchParams(q)}}
export default function App(){const [route,setRoute]=useState(readRoute),[user,setUser]=useState(api.session);useEffect(()=>{const handler=()=>{setRoute(readRoute());window.scrollTo(0,0)};window.addEventListener('hashchange',handler);return()=>window.removeEventListener('hashchange',handler)},[]);const {path,query}=route;
  const auth=path==='/login'||path==='/register'||path==='/admin/login';const logout = async () => { await api.logout(); setUser(null); navigate('/'); };
 if(auth)return <AuthPage key={path+'?'+query} register={path==='/register'} admin={path==='/admin/login'} query={query} user={user} onUser={setUser}/>;
 const role=path.split('/')[1];
 if(['worker','employer','admin'].includes(role)){
  if(!user||user.role!==role)return <main className="restricted"><h1>Access restricted.</h1><p>{!user?'Sign in with an authorized account to continue.':'Your account does not have access to this workspace.'}</p><Link className="button" to={user?homeFor(user.role):role==='admin'?'/admin/login':'/login'}>{user?'Return to dashboard':'Sign in'} ↗</Link><Link to="/" className="text-link">Back to home</Link></main>;
  let page;
  if(role==='worker')page=path==='/worker'?<WorkerDashboard user={user}/>:path==='/worker/profile'?<WorkerProfile/>:path==='/worker/applications'?<Applications/>:path==='/worker/jobs'?<Browse query={query}/>:null;
  if(role==='employer')page=path==='/employer'?<EmployerDashboard user={user}/>:path==='/employer/jobs'?<MyJobs/>:path==='/employer/post'?<JobEditor/>:path.startsWith('/employer/edit/')?<JobEditor id={path.split('/')[3]}/>:path==='/employer/applications'?<Applications employer/>:path==='/employer/matches'?<Matches query={query}/>:null;
  if(role==='admin'&&['/admin','/admin/users','/admin/jobs','/admin/reports'].includes(path))page=<Admin section={path.split('/')[2]}/>;
  return <PortalShell user={user} path={path} logout={logout}>{page||<NotFound/>}</PortalShell>
 }
 const page=path==='/'?<Landing/>:path==='/employers'?<Employers/>:path==='/jobs'?<Browse key={path+'?'+query} query={query}/>:path.startsWith('/jobs/')?<JobDetail id={path.split('/')[2]} user={user}/>:<NotFound/>;
 return <><PublicHeader user={user}/>{mode==='demo'&&<div className="demo-banner">Frontend preview · sample data only</div>}<main>{page}</main><Footer/></>
}
function NotFound(){return <section className="section"><h1>Page not found.</h1><Link className="button" to="/">Back to home ↗</Link></section>}
