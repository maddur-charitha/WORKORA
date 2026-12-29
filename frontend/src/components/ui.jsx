import React,{useEffect,useState} from 'react';
export const navigate=path=>{location.hash=path;};
export const homeFor=role=>'/'+role;
export function Link({to,children,className='',...props}){return <a href={'#'+to} className={className} {...props}>{children}</a>}
export function Brand(){return <Link to="/" className="brand"><span className="brand-mark">w.</span>workora<span className="brand-dot">.</span></Link>}
export function Field({label,children,...props}){return <label className="field"><span>{label}</span>{children||<input {...props}/>}</label>}
export function SelectField({label,options,...props}){return <Field label={label}><select {...props}><option value="">Select</option>{options.map(x=><option key={x} value={x}>{x}</option>)}</select></Field>}
export function Notice({error,children}){return children?<p role={error?'alert':'status'} className={'notice '+(error?'error':'')}>{children}</p>:null}
export function Empty({children}){return <div className="empty">{children}</div>}
export function Status({value}){return <span className={'status '+(value||'').toLowerCase()}>{(value||'').replaceAll('_',' ').toLowerCase()}</span>}
export function PageTitle({title,description,action}){return <header className="page-title"><div><h1>{title}</h1>{description&&<p>{description}</p>}</div>{action}</header>}
export function useData(loader,deps=[]){const [data,setData]=useState(null),[error,setError]=useState(''),[version,setVersion]=useState(0);useEffect(()=>{let active=true;setData(null);setError('');Promise.resolve().then(loader).then(d=>active&&setData(d)).catch(e=>active&&setError(e.message));return()=>{active=false}},[...deps,version]);return {data,error,reload:()=>setVersion(v=>v+1)}}
export function DataState({data,error,children}){return error?<Notice error>{error}</Notice>:data===null?<p className="muted" role="status">Loading…</p>:children(data)}
export function JobRow({job,action}){return <article className="job-row"><div className="job-main"><span className="eyebrow">{job.category}</span><Link to={'/jobs/'+job.id} className="job-title">{job.title}</Link><p>{job.employerName} · {job.location}</p><div className="job-meta">{job.jobType}<span>·</span>{job.shifts}<span>·</span>{job.duration}</div></div><div className="job-side"><strong>₹{job.hourlyRate}<small> / hr</small></strong>{action||<Link to={'/jobs/'+job.id} className="text-link">View job ↗</Link>}</div></article>}
export function Table({headers,rows,empty='Nothing here yet.'}){if(!rows.length)return <Empty>{empty}</Empty>;return <div className="table-scroll"><table><thead><tr>{headers.map(h=><th key={h}>{h}</th>)}</tr></thead><tbody>{rows.map((r,i)=><tr key={i}>{r.map((cell,j)=><td key={j}>{cell}</td>)}</tr>)}</tbody></table></div>}
