"use client";

import { use, useState, startTransition } from "react";
import {
  squads as squadApi,
  employees as empApi,
  employeeCertifications as ecApi,
  type Squad,
  type Employee,
  type EmployeeCertification,
} from "@/lib/api";
import StatusBadge from "@/components/status-badge";
import { Plus, Users, Award, ChevronDown, ChevronRight } from "lucide-react";

export default function SquadsClient() {
  const [squadsP, setSquadsP] = useState(() => squadApi.list());
  const [empsP, setEmpsP] = useState(() => empApi.list());
  const [ecP, setEcP] = useState(() => ecApi.list());

  const sqs = use(squadsP).content;
  const emps = use(empsP).content;
  const empCerts = use(ecP).content;

  const [expanded, setExpanded] = useState<Set<string>>(new Set());
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ name: "", description: "", department: "" });
  const [saving, setSaving] = useState(false);

  const reload = () => {
    startTransition(() => {
      setSquadsP(squadApi.list());
      setEmpsP(empApi.list());
      setEcP(ecApi.list());
    });
  };

  const empName = (id: string) => emps.find((e: Employee) => e.id === id)?.fullName || id.slice(0, 8);

  const empCertsFor = (employeeId: string) =>
    empCerts.filter((ec: EmployeeCertification) => ec.employeeId === employeeId && ec.status === "ACTIVE");

  const toggleExpand = (id: string) => {
    const next = new Set(expanded);
    if (next.has(id)) next.delete(id);
    else next.add(id);
    setExpanded(next);
  };

  const handleCreate = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    try {
      await squadApi.create(form);
      setForm({ name: "", description: "", department: "" });
      setShowForm(false);
      reload();
    } catch (err) {
      alert(err instanceof Error ? err.message : "Erro ao criar squad");
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Squads</h1>
          <p className="text-sm text-gray-500">Visão das squads e certificações por equipe</p>
        </div>
        <button onClick={() => setShowForm(!showForm)} className="flex items-center gap-2 rounded-lg bg-orange-500 px-4 py-2 text-sm font-medium text-white hover:bg-orange-600 transition-colors">
          <Plus className="h-4 w-4" /> Nova Squad
        </button>
      </div>

      {showForm && (
        <form onSubmit={handleCreate} className="rounded-xl border border-gray-200 bg-white p-5 shadow-sm">
          <h3 className="text-sm font-semibold text-gray-700 mb-4">Criar Squad</h3>
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
            <input placeholder="Nome da squad *" required value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} className="rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-orange-400 focus:outline-none" />
            <input placeholder="Departamento" value={form.department} onChange={(e) => setForm({ ...form, department: e.target.value })} className="rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-orange-400 focus:outline-none" />
            <input placeholder="Descrição" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} className="rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-orange-400 focus:outline-none" />
          </div>
          <div className="mt-4 flex gap-3">
            <button type="submit" disabled={saving} className="rounded-lg bg-orange-500 px-4 py-2 text-sm font-medium text-white hover:bg-orange-600 disabled:opacity-50">{saving ? "Salvando..." : "Salvar"}</button>
            <button type="button" onClick={() => setShowForm(false)} className="rounded-lg border border-gray-300 px-4 py-2 text-sm font-medium text-gray-600 hover:bg-gray-50">Cancelar</button>
          </div>
        </form>
      )}

      {sqs.length === 0 ? (
        <div className="rounded-xl border border-gray-200 bg-white p-10 text-center text-gray-400">Nenhuma squad encontrada</div>
      ) : (
        <div className="space-y-4">
          {sqs.map((squad: Squad) => {
            const isOpen = expanded.has(squad.id);
            const totalCerts = squad.members.reduce((acc, m) => acc + empCertsFor(m.employeeId).length, 0);
            return (
              <div key={squad.id} className="rounded-xl border border-gray-200 bg-white shadow-sm overflow-hidden">
                <button onClick={() => toggleExpand(squad.id)} className="flex w-full items-center justify-between px-5 py-4 hover:bg-gray-50 transition-colors text-left">
                  <div className="flex items-center gap-4">
                    {isOpen ? <ChevronDown className="h-4 w-4 text-gray-400" /> : <ChevronRight className="h-4 w-4 text-gray-400" />}
                    <div>
                      <h3 className="text-sm font-semibold text-gray-800">{squad.name}</h3>
                      <p className="text-xs text-gray-500">{squad.department}{squad.description && ` — ${squad.description}`}</p>
                    </div>
                  </div>
                  <div className="flex items-center gap-4">
                    <div className="flex items-center gap-1 text-xs text-gray-500"><Users className="h-3.5 w-3.5" /> {squad.activeMemberCount}</div>
                    <div className="flex items-center gap-1 text-xs text-gray-500"><Award className="h-3.5 w-3.5" /> {totalCerts} certs</div>
                    <StatusBadge value={squad.status} />
                  </div>
                </button>
                {isOpen && (
                  <div className="border-t border-gray-100 px-5 py-4">
                    {squad.members.length === 0 ? (
                      <p className="text-sm text-gray-400">Nenhum membro na squad</p>
                    ) : (
                      <div className="space-y-3">
                        {squad.members.map((member) => {
                          const memberCerts = empCertsFor(member.employeeId);
                          return (
                            <div key={member.id} className="rounded-lg border border-gray-100 p-3">
                              <div className="flex items-center justify-between mb-2">
                                <div className="flex items-center gap-3">
                                  <span className="text-sm font-medium text-gray-800">{empName(member.employeeId)}</span>
                                  <StatusBadge value={member.role} />
                                </div>
                                <span className="text-xs text-gray-400">Desde {new Date(member.joinedAt).toLocaleDateString("pt-BR")}</span>
                              </div>
                              {memberCerts.length > 0 ? (
                                <div className="flex flex-wrap gap-2">
                                  {memberCerts.map((ec: EmployeeCertification) => (
                                    <span key={ec.id} className="inline-flex items-center gap-1 rounded-full bg-blue-50 px-2.5 py-0.5 text-xs text-blue-700">
                                      <Award className="h-3 w-3" /> {ec.certification.code}
                                    </span>
                                  ))}
                                </div>
                              ) : (
                                <p className="text-xs text-gray-400">Sem certificações ativas</p>
                              )}
                            </div>
                          );
                        })}
                      </div>
                    )}
                  </div>
                )}
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
