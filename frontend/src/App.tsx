import { useState } from "react";
const API = import.meta.env.VITE_API_BASE_URL || "";

type Finding = { ruleId:string; message:string; severity:'HIGH'|'MEDIUM'|'LOW'; beginLine:number; endLine:number; };

export default function App(){
  const [code,setCode]=useState<string>(`public class A { void x(){ int x = 0; } }`);
  const [findings,setFindings]=useState<Finding[]|null>(null);
  const [loading,setLoading]=useState(false);
  const [demo,setDemo]=useState(false);
  async function analyze(){
    setLoading(true);
    try{
      if(demo || !API){
        setFindings([{ruleId:'UnusedLocalVariable',message:'Avoid unused locals',severity:'LOW',beginLine:1,endLine:1}]);
      } else {
        const r=await fetch(`${API}/api/analyze`,{
          method:'POST',headers:{'Content-Type':'application/json'},
          body: JSON.stringify({language:'java', code})
        });
        setFindings(await r.json());
      }
    } finally { setLoading(false); }
  }
  return (
    <div className="max-w-5xl mx-auto p-6">
      <header className="mb-6">
        <h1 className="text-3xl font-bold">Secure Code Playground</h1>
        <p className="text-slate-600">Static analysis (PMD) for Java. Paste code, get findings.</p>
      </header>

      <div className="grid md:grid-cols-2 gap-6">
        <div className="card">
          <div className="flex items-center justify-between mb-2">
            <h2 className="font-semibold">Source</h2>
            <label className="text-sm">
              <input type="checkbox" className="mr-2" checked={demo} onChange={e=>setDemo(e.target.checked)} />
              Demo mode
            </label>
          </div>
          <textarea className="input h-80 font-mono" value={code} onChange={e=>setCode(e.target.value)} />
          <button className="btn mt-3 bg-black text-white" onClick={analyze} disabled={loading}>
            {loading ? "Analyzing..." : "Analyze"}
          </button>
        </div>
        <div className="card">
          <h2 className="font-semibold mb-2">Findings</h2>
          {!findings?.length && <p className="text-slate-500">No findings yet.</p>}
          <ul className="space-y-3">
            {findings?.map((f,i)=>(
              <li key={i} className="border rounded-xl p-3 bg-slate-50">
                <div className="flex items-center justify-between">
                  <span className="font-semibold">{f.ruleId}</span>
                  <span className={`badge sev-${f.severity}`}>{f.severity}</span>
                </div>
                <p className="text-sm text-slate-700">{f.message}</p>
                <p className="text-xs text-slate-500">Lines {f.beginLine}-{f.endLine}</p>
              </li>
            ))}
          </ul>
        </div>
      </div>
      <footer className="mt-6 text-center text-xs text-slate-500">Tip: set VITE_API_BASE_URL to your Render URL.</footer>
    </div>
  );
}
