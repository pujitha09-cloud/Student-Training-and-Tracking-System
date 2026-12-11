import React, { useEffect, useMemo, useState } from 'react';
import { Html5QrcodeScanner } from 'html5-qrcode';
import { QRCodeSVG } from 'qrcode.react';

const API = import.meta.env.VITE_API_URL || 'http://localhost:8081';

function Scanner({ onScan, busy }) {
  useEffect(() => {
    const scanner = new Html5QrcodeScanner('qr-reader', { fps: 10, qrbox: { width: 230, height: 230 } }, false);
    scanner.render((decodedText) => {
      const match = decodedText.match(/STUDENT_TRAINING_BATCH:(\d+)/);
      if (match) {
        scanner.clear().catch(() => {});
        onScan(Number(match[1]));
      }
    }, () => {});
    return () => scanner.clear().catch(() => {});
  }, [onScan]);
  return <section className="panel"><h3>Scan batch attendance QR</h3><p>Allow camera access and scan the QR code displayed by your Admin.</p><div id="qr-reader" /><p className="muted">{busy ? 'Submitting attendance…' : 'Only your own active enrollment can be marked present.'}</p></section>;
}

export default function App() {
  const [credentials, setCredentials] = useState(null);
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState('');
  const [message, setMessage] = useState('');
  const [busy, setBusy] = useState(false);
  const [tab, setTab] = useState('overview');
  const [students, setStudents] = useState([]);
  const [batches, setBatches] = useState([]);
  const [enrollments, setEnrollments] = useState([]);
  const [attendance, setAttendance] = useState([]);
  const [profile, setProfile] = useState(null);
  const [validity, setValidity] = useState(false);
  const [studentForm, setStudentForm] = useState({ name: '', phn: '', email: '', stack: 'Java', attendenceMode: 'Offline' });
  const [batchForm, setBatchForm] = useState({ batchName: '', technology: 'Java', startDate: '', schedule: '', status: 'Active' });
  const [studentId, setStudentId] = useState('');
  const [batchId, setBatchId] = useState('');
  const [loginStudentId, setLoginStudentId] = useState('');
  const [studentPassword, setStudentPassword] = useState('');

  const authHeader = useMemo(() => credentials ? `Basic ${btoa(`${credentials.email}:${credentials.password}`)}` : '', [credentials]);
  async function api(path, options = {}) {
    const headers = { ...(options.body ? { 'Content-Type': 'application/json' } : {}), ...(authHeader ? { Authorization: authHeader } : {}), ...(options.headers || {}) };
    const response = await fetch(`${API}${path}`, { ...options, headers });
    const raw = await response.text();
    let data = null;
    try { data = raw ? JSON.parse(raw) : null; } catch { data = raw; }
    if (!response.ok) throw new Error(data?.error || data?.message || data || `Request failed (${response.status})`);
    return data;
  }
  async function loadAdmin() {
    const [s, b, e, a] = await Promise.all([api('/students'), api('/batches'), api('/enrollments'), api('/attendance')]);
    setStudents(s); setBatches(b); setEnrollments(e); setAttendance(a);
  }
  async function loadStudent() {
    const [p, b, a, v] = await Promise.all([api('/api/student/me/profile'), api('/api/student/me/batches'), api('/api/student/me/attendance'), api('/api/student/me/validity')]);
    setProfile(p); setEnrollments(b); setAttendance(a); setValidity(v);
  }
  async function login(event) {
    event.preventDefault(); setBusy(true); setMessage('');
    const next = { email, password };
    const header = `Basic ${btoa(`${email}:${password}`)}`;
    try {
      const studentResponse = await fetch(`${API}/api/student/me/profile`, { headers: { Authorization: header } });
      if (studentResponse.ok) {
        const p = await studentResponse.json(); setCredentials(next); setRole('STUDENT'); setProfile(p);
        const [b, a, v] = await Promise.all([
          fetch(`${API}/api/student/me/batches`, { headers: { Authorization: header } }).then(r => r.json()),
          fetch(`${API}/api/student/me/attendance`, { headers: { Authorization: header } }).then(r => r.json()),
          fetch(`${API}/api/student/me/validity`, { headers: { Authorization: header } }).then(r => r.json())
        ]);
        setEnrollments(b); setAttendance(a); setValidity(v); setMessage('Student login successful.');
      } else if (studentResponse.status === 403) {
        const adminResponse = await fetch(`${API}/students`, { headers: { Authorization: header } });
        if (!adminResponse.ok) throw new Error(adminResponse.status === 401 ? 'Invalid email or password.' : 'This account does not have Admin access.');
        setStudents(await adminResponse.json()); setCredentials(next); setRole('ADMIN');
        const [b, e, a] = await Promise.all(['/batches', '/enrollments', '/attendance'].map(path => fetch(`${API}${path}`, { headers: { Authorization: header } }).then(async r => { if (!r.ok) throw new Error('Could not load Admin dashboard data.'); return r.json(); })));
        setBatches(b); setEnrollments(e); setAttendance(a); setMessage('Admin login successful.');
      } else if (studentResponse.status === 401) throw new Error('Invalid email or password.');
      else throw new Error('Unable to connect to the backend. Check that Spring Boot is running on port 8081.');
    } catch (error) { setMessage(error.message); }
    finally { setBusy(false); }
  }
  function logout() { setCredentials(null); setRole(''); setProfile(null); setMessage('You have logged out.'); setTab('overview'); }
  async function run(action, successText) {
    setBusy(true); setMessage('');
    try { await action(); setMessage(successText); if (role === 'ADMIN') await loadAdmin(); else if (role === 'STUDENT') await loadStudent(); }
    catch (error) { setMessage(error.message); }
    finally { setBusy(false); }
  }
  async function createStudent(e) { e.preventDefault(); await run(() => api('/students', { method: 'POST', body: JSON.stringify({ ...studentForm, phn: Number(studentForm.phn) }) }), 'Student created.'); setStudentForm({ name: '', phn: '', email: '', stack: 'Java', attendenceMode: 'Offline' }); }
  async function createBatch(e) { e.preventDefault(); await run(() => api('/batches', { method: 'POST', body: JSON.stringify(batchForm) }), 'Batch created.'); setBatchForm({ batchName: '', technology: 'Java', startDate: '', schedule: '', status: 'Active' }); }
  async function enroll(e) { e.preventDefault(); await run(() => api(`/enrollments/${studentId}/${batchId}`, { method: 'POST' }), 'Student enrolled in batch.'); }
  async function createStudentLogin(e) { e.preventDefault(); await run(() => api(`/users/student/${loginStudentId}`, { method: 'POST', body: JSON.stringify({ password: studentPassword }) }), 'Student login created.'); setStudentPassword(''); }
  const markPayment = (id) => run(() => api(`/payments/${id}`, { method: 'POST' }), 'Payment recorded; membership valid for one year from today.');
  const scanBatch = React.useCallback((id) => run(() => api(`/api/student/me/attendance/scan/${id}`, { method: 'POST' }), 'Attendance marked Present.'), [authHeader, role]);

  if (!credentials) return <main className="login-shell"><div className="login-card"><div className="brand-mark">ST</div><p className="eyebrow">TRAINING INSTITUTE PORTAL</p><h1>Welcome back</h1><p className="muted">Sign in using the email and password created by your Admin.</p><form onSubmit={login} className="stack"><label>Email<input type="email" required value={email} onChange={e => setEmail(e.target.value)} placeholder="you@example.com" /></label><label>Password<input type="password" required value={password} onChange={e => setPassword(e.target.value)} placeholder="Enter password" /></label><button disabled={busy}>{busy ? 'Signing in…' : 'Sign in'}</button></form>{message && <p className="notice">{message}</p>}<p className="footnote">Demo Admin is initialized by the backend configuration. Ask your Admin for Student login credentials.</p></div></main>;

  return <div className="app-shell"><aside className="sidebar"><div className="brand"><div className="brand-mark small">ST</div><div><strong>Trackwise</strong><span>Training portal</span></div></div><div className="role-chip">{role} PORTAL</div><nav>{(role === 'ADMIN' ? ['overview', 'students', 'batches', 'enrollments', 'attendance'] : ['overview', 'my batches', 'my attendance', 'scan attendance']).map(item => <button key={item} className={tab === item ? 'nav-active' : 'nav-button'} onClick={() => setTab(item)}>{item.replace(/^./, c => c.toUpperCase())}</button>)}</nav><button className="logout" onClick={logout}>Log out</button></aside>
    <main className="main-content"><header className="topbar"><div><p className="eyebrow">STUDENT TRAINING AND TRACKING SYSTEM</p><h1>{role === 'ADMIN' ? 'Admin workspace' : `Hello, ${profile?.name || 'Student'}`}</h1></div><div className="avatar">{(role === 'ADMIN' ? 'A' : profile?.name?.[0] || 'S').toUpperCase()}</div></header>
      {message && <div className="notice">{message}</div>}
      {tab === 'overview' && (role === 'ADMIN' ? <><div className="stats-grid"><Stat label="Students" value={students.length} /><Stat label="Batches" value={batches.length} /><Stat label="Enrollments" value={enrollments.length} /><Stat label="Attendance records" value={attendance.length} /></div><section className="panel"><h2>Quick actions</h2><div className="action-row"><button onClick={() => setTab('students')}>Manage students</button><button className="secondary" onClick={() => setTab('batches')}>Manage batches</button><button className="secondary" onClick={() => setTab('enrollments')}>Enroll student</button></div></section></> : <><div className="stats-grid"><Stat label="My batches" value={enrollments.length} /><Stat label="Attendance records" value={attendance.length} /><Stat label="Membership" value={validity ? 'Valid' : 'Expired / unpaid'} /></div><section className="panel"><h2>My profile</h2><Info label="Name" value={profile?.name} /><Info label="Email" value={profile?.email} /><Info label="Technology" value={profile?.stack} /><Info label="Membership expires" value={profile?.expiredate || 'Not available'} /></section></>)}
      {tab === 'students' && role === 'ADMIN' && <><section className="panel"><h2>Add student</h2><form className="form-grid" onSubmit={createStudent}><Field label="Full name" value={studentForm.name} onChange={v => setStudentForm({ ...studentForm, name: v })} required /><Field label="Phone" type="number" value={studentForm.phn} onChange={v => setStudentForm({ ...studentForm, phn: v })} required /><Field label="Email" type="email" value={studentForm.email} onChange={v => setStudentForm({ ...studentForm, email: v })} required /><Field label="Technology / stack" value={studentForm.stack} onChange={v => setStudentForm({ ...studentForm, stack: v })} /><Field label="Attendance mode" value={studentForm.attendenceMode} onChange={v => setStudentForm({ ...studentForm, attendenceMode: v })} /><button disabled={busy}>Save student</button></form></section><section className="panel"><h2>Students</h2><DataTable headers={['ID', 'Name', 'Email', 'Technology', 'Payment', 'Validity']} rows={students.map(s => [s.id, s.name, s.email, s.stack, s.paymentStatus || 'Unpaid', s.expiredate || '—'])} /><div className="row-actions">{students.map(s => <button className="tiny" key={s.id} onClick={() => markPayment(s.id)}>Record payment · {s.name}</button>)}</div></section><section className="panel"><h2>Create student login</h2><form className="inline-form" onSubmit={createStudentLogin}><select value={loginStudentId} onChange={e => setLoginStudentId(e.target.value)} required><option value="">Choose student</option>{students.map(s => <option value={s.id} key={s.id}>{s.name} · {s.email}</option>)}</select><input type="password" minLength="8" placeholder="Temporary password (8+ chars)" value={studentPassword} onChange={e => setStudentPassword(e.target.value)} required /><button disabled={busy}>Create login</button></form></section></>}
      {tab === 'batches' && role === 'ADMIN' && <><section className="panel"><h2>Create batch</h2><form className="form-grid" onSubmit={createBatch}><Field label="Batch name" value={batchForm.batchName} onChange={v => setBatchForm({ ...batchForm, batchName: v })} required /><Field label="Technology" value={batchForm.technology} onChange={v => setBatchForm({ ...batchForm, technology: v })} required /><Field label="Start date" type="date" value={batchForm.startDate} onChange={v => setBatchForm({ ...batchForm, startDate: v })} required /><Field label="Schedule" value={batchForm.schedule} onChange={v => setBatchForm({ ...batchForm, schedule: v })} placeholder="Mon-Fri, 9 AM" /><button disabled={busy}>Create batch</button></form></section><section className="panel"><h2>Batch QR codes</h2><p className="muted">Students scan the QR code while logged into their account. A scan marks attendance for that batch only if they are enrolled and their membership is valid.</p><div className="qr-grid">{batches.map(b => <div className="qr-card" key={b.id}><QRCodeSVG value={`STUDENT_TRAINING_BATCH:${b.id}`} size={150} /><strong>{b.batchName}</strong><span>{b.technology} · Batch #{b.id}</span></div>)}</div><DataTable headers={['ID', 'Batch', 'Technology', 'Start date', 'Schedule', 'Status']} rows={batches.map(b => [b.id, b.batchName, b.technology, b.startDate, b.schedule, b.status])} /></section></>}
      {tab === 'enrollments' && role === 'ADMIN' && <section className="panel"><h2>Enroll student in batch</h2><form className="inline-form" onSubmit={enroll}><select value={studentId} onChange={e => setStudentId(e.target.value)} required><option value="">Choose student</option>{students.map(s => <option value={s.id} key={s.id}>{s.name} · #{s.id}</option>)}</select><select value={batchId} onChange={e => setBatchId(e.target.value)} required><option value="">Choose batch</option>{batches.map(b => <option value={b.id} key={b.id}>{b.batchName} · #{b.id}</option>)}</select><button disabled={busy}>Enroll</button></form><h3>Current enrollments</h3><DataTable headers={['ID', 'Student', 'Batch', 'Enrolled on', 'Status']} rows={enrollments.map(e => [e.id, e.student?.name, e.batch?.batchName, e.enrollmentDate, e.status])} /></section>}
      {tab === 'attendance' && role === 'ADMIN' && <section className="panel"><h2>Attendance overview</h2><DataTable headers={['Record', 'Student', 'Batch', 'Date', 'Status']} rows={attendance.map(a => [a.id, a.enrollment?.student?.name, a.enrollment?.batch?.batchName, a.attendanceDate, a.status])} /></section>}
      {tab === 'my batches' && role === 'STUDENT' && <section className="panel"><h2>My batches</h2><DataTable headers={['Batch', 'Technology', 'Start date', 'Schedule', 'Enrollment status']} rows={enrollments.map(e => [e.batch?.batchName, e.batch?.technology, e.batch?.startDate, e.batch?.schedule, e.status])} /></section>}
      {tab === 'my attendance' && role === 'STUDENT' && <section className="panel"><h2>My attendance</h2><DataTable headers={['Batch', 'Date', 'Status']} rows={attendance.map(a => [a.enrollment?.batch?.batchName, a.attendanceDate, a.status])} /></section>}
      {tab === 'scan attendance' && role === 'STUDENT' && <Scanner onScan={scanBatch} busy={busy} />}
      <footer>Student Training & Tracking System · Backend API: {API}</footer>
    </main></div>;
}

function Stat({ label, value }) { return <div className="stat-card"><span>{label}</span><strong>{value}</strong></div>; }
function Info({ label, value }) { return <div className="info-row"><span>{label}</span><strong>{value || '—'}</strong></div>; }
function Field({ label, value, onChange, type = 'text', required = false, placeholder = '' }) { return <label>{label}<input type={type} value={value} onChange={e => onChange(e.target.value)} required={required} placeholder={placeholder} /></label>; }
function DataTable({ headers, rows }) { return <div className="table-wrap"><table><thead><tr>{headers.map(h => <th key={h}>{h}</th>)}</tr></thead><tbody>{rows.length ? rows.map((row, i) => <tr key={i}>{row.map((v, j) => <td key={j}>{v ?? '—'}</td>)}</tr>) : <tr><td colSpan={headers.length} className="empty">No records yet.</td></tr>}</tbody></table></div>; }
