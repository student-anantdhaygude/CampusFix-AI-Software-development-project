import React, { useEffect, useMemo, useState } from 'react';

const API = 'http://localhost:8080/api';
const initialForm = { title: '', description: '', location: '', reporter: '', priority: 'MEDIUM' };

function App() {
  const [issues, setIssues] = useState([]);
  const [stats, setStats] = useState({ total: 0, open: 0, inProgress: 0, resolved: 0 });
  const [form, setForm] = useState(initialForm);
  const [search, setSearch] = useState('');
  const [filter, setFilter] = useState('ALL');
  const [loading, setLoading] = useState(false);
  const [notice, setNotice] = useState('');
  const [error, setError] = useState('');

  async function loadData() {
    try {
      const [issueRes, statRes] = await Promise.all([fetch(`${API}/issues`), fetch(`${API}/dashboard`)]);
      if (!issueRes.ok || !statRes.ok) throw new Error('Could not load data. Is the Spring Boot API running?');
      setIssues(await issueRes.json()); setStats(await statRes.json()); setError('');
    } catch (e) { setError(e.message); }
  }
  useEffect(() => { loadData(); }, []);

  const visible = useMemo(() => issues.filter(i => {
    const matchesFilter = filter === 'ALL' || i.status === filter;
    const q = search.toLowerCase();
    const matchesSearch = !q || [i.title, i.description, i.location, i.category, i.reporter].some(v => (v || '').toLowerCase().includes(q));
    return matchesFilter && matchesSearch;
  }), [issues, filter, search]);

  function changeField(e) { setForm({ ...form, [e.target.name]: e.target.value }); }
  async function submitIssue(e) {
    e.preventDefault(); setLoading(true); setNotice(''); setError('');
    try {
      const res = await fetch(`${API}/issues`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(form) });
      const data = await res.json();
      if (!res.ok) throw new Error(data.message || 'Unable to submit issue');
      setForm(initialForm); setNotice(`Issue #${data.id} submitted. AI category: ${data.category}.`); await loadData();
    } catch (e) { setError(e.message); } finally { setLoading(false); }
  }
  async function updateIssue(id, changes) {
    try { const res = await fetch(`${API}/issues/${id}`, { method: 'PATCH', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(changes) }); if (!res.ok) throw new Error('Update failed'); await loadData(); }
    catch (e) { setError(e.message); }
  }
  async function deleteIssue(id) {
    if (!window.confirm('Delete this issue?')) return;
    try { const res = await fetch(`${API}/issues/${id}`, { method: 'DELETE' }); if (!res.ok) throw new Error('Delete failed'); await loadData(); }
    catch (e) { setError(e.message); }
  }

  return <div className="app-shell">
    <header className="topbar"><a className="brand" href="#top"><span className="brand-mark">C</span><span>Campus<span className="brand-accent">Fix</span><small>SMART CAMPUS SUPPORT</small></span></a><div className="top-right"><span className="live-dot"/> Issue Management Portal <span className="admin-chip">ADMIN VIEW</span></div></header>
    <main id="top" className="container">
      <section className="hero"><div><div className="eyebrow"><span/> CAMPUS OPERATIONS, SIMPLIFIED</div><h1>Every issue deserves<br/><em>a faster solution.</em></h1><p>Report campus problems, track progress, and use AI-powered triage to help the right team take action.</p><a href="#report" className="primary-link">Report an issue <span>↗</span></a></div><div className="hero-art"><div className="orbit orbit-one"/><div className="orbit orbit-two"/><div className="hero-icon">⌁</div><div className="floating-card card-a"><b>AI TRIAGE</b><span>Issue categorized</span><strong>✓</strong></div><div className="floating-card card-b"><b>LIVE TRACKING</b><span>Resolution updates</span><strong>↗</strong></div><div className="hero-number">01 <small>REPORT</small></div></div></section>

      <section className="stats-grid">
        <Stat label="TOTAL REPORTS" value={stats.total} icon="▤" tone="blue"/><Stat label="OPEN ISSUES" value={stats.open} icon="◷" tone="orange"/><Stat label="IN PROGRESS" value={stats.inProgress} icon="↗" tone="purple"/><Stat label="RESOLVED" value={stats.resolved} icon="✓" tone="green"/>
      </section>

      <div className="content-grid">
        <section className="panel report-panel" id="report"><div className="section-heading"><div><div className="eyebrow">NEW REQUEST</div><h2>Report a campus issue</h2></div><span className="step-tag">01 / 02</span></div><p className="muted">Tell us what's happening. AI will help categorize your report.</p>
          <form onSubmit={submitIssue} className="issue-form">
            <label>Issue title<input name="title" value={form.title} onChange={changeField} placeholder="e.g. Wi-Fi not working in Lab 2" required maxLength="120"/></label>
            <label>Describe the issue<textarea name="description" value={form.description} onChange={changeField} placeholder="Explain what happened and when you noticed it..." rows="4" required maxLength="1800"/></label>
            <div className="form-row"><label>Campus location<input name="location" value={form.location} onChange={changeField} placeholder="Building / room number" required/></label><label>Your name<input name="reporter" value={form.reporter} onChange={changeField} placeholder="Full name" required/></label></div>
            <label>Priority<select name="priority" value={form.priority} onChange={changeField}><option value="LOW">Low</option><option value="MEDIUM">Medium</option><option value="HIGH">High</option><option value="URGENT">Urgent</option></select></label>
            <button className="submit-btn" disabled={loading}>{loading ? 'Submitting...' : 'Submit issue'} <span>→</span></button>
          </form>
          {notice && <div className="notice success">✓ {notice}</div>}{error && <div className="notice error">{error}</div>}
          <div className="ai-note"><span className="ai-spark">✳</span><div><b>AI-powered issue triage</b><small>OpenAI can suggest a next action and categorize your report. A built-in fallback is available when no API key is configured.</small></div></div>
        </section>

        <section className="panel list-panel"><div className="section-heading"><div><div className="eyebrow">CAMPUS ACTIVITY</div><h2>Recent issues</h2></div><span className="count-pill">{visible.length} REPORTS</span></div>
          <div className="toolbar"><div className="search-box"><span>⌕</span><input value={search} onChange={e => setSearch(e.target.value)} placeholder="Search issues..."/></div><select className="filter-select" value={filter} onChange={e => setFilter(e.target.value)}><option value="ALL">All status</option><option value="OPEN">Open</option><option value="IN_PROGRESS">In progress</option><option value="RESOLVED">Resolved</option></select></div>
          <div className="issue-list">{visible.length === 0 ? <div className="empty-state"><span>▤</span><b>No issues found</b><small>Submit a report or change your search filters.</small></div> : visible.map(issue => <article className="issue-card" key={issue.id}><div className="issue-top"><span className={`category category-${(issue.category || 'GENERAL').toLowerCase()}`}>{(issue.category || 'GENERAL').replace('_',' ')}</span><span className={`priority priority-${(issue.priority || 'MEDIUM').toLowerCase()}`}>{issue.priority}</span></div><h3>{issue.title}</h3><p>{issue.description}</p><div className="issue-meta"><span>⌖ {issue.location}</span><span>By {issue.reporter}</span><span>#{issue.id}</span></div>{issue.aiSuggestion && <div className="suggestion"><b>✳ AI SUGGESTION</b><span>{issue.aiSuggestion}</span></div>}<div className="issue-actions"><select aria-label="Update status" value={issue.status} onChange={e => updateIssue(issue.id, { status: e.target.value })}><option value="OPEN">Open</option><option value="IN_PROGRESS">In progress</option><option value="RESOLVED">Resolved</option></select><select aria-label="Update priority" value={issue.priority} onChange={e => updateIssue(issue.id, { priority: e.target.value })}><option value="LOW">Low priority</option><option value="MEDIUM">Medium priority</option><option value="HIGH">High priority</option><option value="URGENT">Urgent</option></select><button className="delete-btn" onClick={() => deleteIssue(issue.id)} title="Delete issue">×</button></div></article>)}</div>
        </section>
      </div>
      <footer><span>© 2026 CampusFix AI</span><span>Built for smarter campus operations</span><span>REACT · SPRING BOOT · MYSQL</span></footer>
    </main>
  </div>;
}
function Stat({label,value,icon,tone}) { return <div className="stat-card"><div className={`stat-icon ${tone}`}>{icon}</div><div><small>{label}</small><strong>{value}</strong></div><span className="stat-arrow">↗</span></div>; }

export default App;
