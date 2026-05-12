"use client";

import { use, useState, startTransition } from "react";
import {
  certifications as certApi,
  employeeCertifications as ecApi,
  employees as empApi,
  type Certification,
  type EmployeeCertification,
  type Employee,
} from "@/lib/api";
import StatusBadge from "@/components/status-badge";
import { Plus, Award } from "lucide-react";

export default function CertificationsClient() {
  const [certsP, setCertsP] = useState(() => certApi.list());
  const [ecP, setEcP] = useState(() => ecApi.list());
  const [empsP, setEmpsP] = useState(() => empApi.list());

  const certs = use(certsP).content;
  const empCerts = use(ecP).content;
  const emps = use(empsP).content;

  const [showRegister, setShowRegister] = useState(false);
  const [regForm, setRegForm] = useState({ employeeId: "", certificationId: "", obtainedAt: "", credentialNumber: "", score: "" });
  const [saving, setSaving] = useState(false);

  const reload = () => {
    startTransition(() => {
      setCertsP(certApi.list());
      setEcP(ecApi.list());
      setEmpsP(empApi.list());
    });
  };

  const empName = (id: string) => emps.find((e: Employee) => e.id === id)?.fullName || id.slice(0, 8);

  const handleRegister = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    try {
      await ecApi.register({
        employeeId: regForm.employeeId,
        certificationId: regForm.certificationId,
        obtainedAt: regForm.obtainedAt,
        credentialNumber: regForm.credentialNumber || undefined,
        score: regForm.score ? parseInt(regForm.score) : undefined,
      });
      setRegForm({ employeeId: "", certificationId: "", obtainedAt: "", credentialNumber: "", score: "" });
      setShowRegister(false);
      reload();
    } catch (err) {
      alert(err instanceof Error ? err.message : "Erro ao registrar certificação");
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Certificações</h1>
          <p className="text-sm text-gray-500">Catálogo AWS e certificações registradas por colaboradores</p>
        </div>
        <button onClick={() => setShowRegister(!showRegister)} className="flex items-center gap-2 rounded-lg bg-orange-500 px-4 py-2 text-sm font-medium text-white hover:bg-orange-600 transition-colors">
          <Plus className="h-4 w-4" /> Registrar Certificação
        </button>
      </div>

      {showRegister && (
        <form onSubmit={handleRegister} className="rounded-xl border border-gray-200 bg-white p-5 shadow-sm">
          <h3 className="text-sm font-semibold text-gray-700 mb-4">Registrar Certificação de Colaborador</h3>
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
            <select required value={regForm.employeeId} onChange={(e) => setRegForm({ ...regForm, employeeId: e.target.value })} className="rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-orange-400 focus:outline-none">
              <option value="">Selecione o colaborador *</option>
              {emps.filter((e: Employee) => e.status === "ACTIVE").map((e: Employee) => (<option key={e.id} value={e.id}>{e.fullName}</option>))}
            </select>
            <select required value={regForm.certificationId} onChange={(e) => setRegForm({ ...regForm, certificationId: e.target.value })} className="rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-orange-400 focus:outline-none">
              <option value="">Selecione a certificação *</option>
              {certs.map((c: Certification) => (<option key={c.id} value={c.id}>{c.code} — {c.name}</option>))}
            </select>
            <input type="date" required value={regForm.obtainedAt} onChange={(e) => setRegForm({ ...regForm, obtainedAt: e.target.value })} className="rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-orange-400 focus:outline-none" />
            <input placeholder="Número do credential" value={regForm.credentialNumber} onChange={(e) => setRegForm({ ...regForm, credentialNumber: e.target.value })} className="rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-orange-400 focus:outline-none" />
            <input placeholder="Score (ex: 850)" type="number" min="0" max="1000" value={regForm.score} onChange={(e) => setRegForm({ ...regForm, score: e.target.value })} className="rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-orange-400 focus:outline-none" />
          </div>
          <div className="mt-4 flex gap-3">
            <button type="submit" disabled={saving} className="rounded-lg bg-orange-500 px-4 py-2 text-sm font-medium text-white hover:bg-orange-600 disabled:opacity-50">{saving ? "Salvando..." : "Registrar"}</button>
            <button type="button" onClick={() => setShowRegister(false)} className="rounded-lg border border-gray-300 px-4 py-2 text-sm font-medium text-gray-600 hover:bg-gray-50">Cancelar</button>
          </div>
        </form>
      )}

      {empCerts.length > 0 && (
        <div className="rounded-xl border border-gray-200 bg-white shadow-sm overflow-x-auto">
          <div className="px-5 py-4 border-b border-gray-100">
            <h2 className="text-sm font-semibold text-gray-700 flex items-center gap-2"><Award className="h-4 w-4" /> Certificações dos Colaboradores ({empCerts.length})</h2>
          </div>
          <table className="w-full text-left text-sm">
            <thead className="bg-gray-50 text-xs uppercase text-gray-500">
              <tr>
                <th className="px-4 py-3">Colaborador</th>
                <th className="px-4 py-3">Certificação</th>
                <th className="px-4 py-3">Nível</th>
                <th className="px-4 py-3">Obtida em</th>
                <th className="px-4 py-3">Expira em</th>
                <th className="px-4 py-3">Score</th>
                <th className="px-4 py-3">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {empCerts.map((ec: EmployeeCertification) => (
                <tr key={ec.id} className="hover:bg-gray-50">
                  <td className="px-4 py-3 font-medium text-gray-800">{empName(ec.employeeId)}</td>
                  <td className="px-4 py-3"><div><p className="text-gray-800">{ec.certification.name}</p><p className="text-xs text-gray-400">{ec.certification.code}</p></div></td>
                  <td className="px-4 py-3"><StatusBadge value={ec.certification.level} /></td>
                  <td className="px-4 py-3 text-gray-600">{ec.obtainedAt}</td>
                  <td className="px-4 py-3 text-gray-600">{ec.expiresAt}</td>
                  <td className="px-4 py-3 text-gray-600">{ec.score || "—"}</td>
                  <td className="px-4 py-3"><StatusBadge value={ec.status} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <div className="rounded-xl border border-gray-200 bg-white p-5 shadow-sm">
        <h2 className="text-sm font-semibold text-gray-700 mb-4">Catálogo de Certificações AWS ({certs.length})</h2>
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-3">
          {certs.map((c: Certification) => (
            <div key={c.id} className="rounded-lg border border-gray-200 p-4 hover:shadow-md transition-shadow">
              <div className="flex items-start justify-between mb-2">
                <h3 className="text-sm font-semibold text-gray-800">{c.name}</h3>
                <StatusBadge value={c.level} />
              </div>
              <p className="text-xs text-gray-500 mb-3 line-clamp-2">{c.description}</p>
              <div className="flex items-center gap-4 text-xs text-gray-400">
                <span className="font-mono">{c.code}</span>
                <span>US$ {c.examCost}</span>
                <span>{c.validityYears} anos</span>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
