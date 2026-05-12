"use client";

import { use, useState } from "react";
import {
  employeeCertifications as ecApi,
  employees as empApi,
  type EmployeeCertification,
  type Employee,
} from "@/lib/api";
import StatusBadge from "@/components/status-badge";
import Card from "@/components/card";
import { AlertTriangle, Clock, XCircle } from "lucide-react";

export default function ExpirationsClient() {
  const [dataP] = useState(() => Promise.all([ecApi.list(), empApi.list()]));
  const [ecData, empsData] = use(dataP);
  const empCerts = ecData.content;
  const emps = empsData.content;
  const [filterDays, setFilterDays] = useState(90);

  const empName = (id: string) => emps.find((e: Employee) => e.id === id)?.fullName || id.slice(0, 8);

  const now = new Date();
  const filterDate = new Date(now.getTime() + filterDays * 24 * 60 * 60 * 1000);

  const expiringSoon = empCerts.filter((ec: EmployeeCertification) => {
    const exp = new Date(ec.expiresAt);
    return ec.status !== "EXPIRED" && exp <= filterDate && exp >= now;
  });

  const expired = empCerts.filter((ec: EmployeeCertification) => ec.status === "EXPIRED");

  const allAlerts = [...expired, ...expiringSoon].sort(
    (a, b) => new Date(a.expiresAt).getTime() - new Date(b.expiresAt).getTime()
  );

  const daysUntil = (dateStr: string) => {
    const diff = new Date(dateStr).getTime() - now.getTime();
    return Math.ceil(diff / (1000 * 60 * 60 * 24));
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-gray-900">Expirações</h1>
        <p className="text-sm text-gray-500">Monitoramento de certificações expirando e expiradas</p>
      </div>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
        <Card title="Expirando em Breve" value={expiringSoon.length} color="text-amber-600" subtitle={`Próximos ${filterDays} dias`} icon={<Clock className="h-5 w-5" />} />
        <Card title="Expiradas" value={expired.length} color="text-red-600" icon={<XCircle className="h-5 w-5" />} />
        <Card title="Total em Alerta" value={allAlerts.length} color="text-orange-600" icon={<AlertTriangle className="h-5 w-5" />} />
      </div>

      <div className="flex items-center gap-3">
        <span className="text-sm text-gray-600">Filtrar expirações em:</span>
        {[30, 60, 90, 180, 365].map((d) => (
          <button key={d} onClick={() => setFilterDays(d)} className={`rounded-full px-3 py-1 text-xs font-medium transition-colors ${filterDays === d ? "bg-orange-500 text-white" : "bg-gray-100 text-gray-600 hover:bg-gray-200"}`}>
            {d} dias
          </button>
        ))}
      </div>

      {allAlerts.length === 0 ? (
        <div className="rounded-xl border border-gray-200 bg-white p-10 text-center text-gray-400">
          Nenhuma certificação com alerta de expiração
        </div>
      ) : (
        <div className="overflow-x-auto rounded-xl border border-gray-200 bg-white shadow-sm">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-gray-200 bg-gray-50 text-xs uppercase text-gray-500">
              <tr>
                <th className="px-4 py-3">Urgência</th>
                <th className="px-4 py-3">Colaborador</th>
                <th className="px-4 py-3">Certificação</th>
                <th className="px-4 py-3">Nível</th>
                <th className="px-4 py-3">Obtida em</th>
                <th className="px-4 py-3">Expira em</th>
                <th className="px-4 py-3">Dias</th>
                <th className="px-4 py-3">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {allAlerts.map((ec) => {
                const days = daysUntil(ec.expiresAt);
                const urgencyColor = days < 0 ? "bg-red-500" : days <= 30 ? "bg-red-400" : days <= 60 ? "bg-amber-400" : "bg-yellow-400";
                return (
                  <tr key={ec.id} className="hover:bg-gray-50">
                    <td className="px-4 py-3"><div className={`h-3 w-3 rounded-full ${urgencyColor}`} /></td>
                    <td className="px-4 py-3 font-medium text-gray-800">{empName(ec.employeeId)}</td>
                    <td className="px-4 py-3"><div><p className="text-gray-800">{ec.certification.name}</p><p className="text-xs text-gray-400">{ec.certification.code}</p></div></td>
                    <td className="px-4 py-3"><StatusBadge value={ec.certification.level} /></td>
                    <td className="px-4 py-3 text-gray-600">{ec.obtainedAt}</td>
                    <td className="px-4 py-3 text-gray-600">{ec.expiresAt}</td>
                    <td className="px-4 py-3">
                      <span className={`font-mono text-sm font-bold ${days < 0 ? "text-red-600" : days <= 30 ? "text-red-500" : "text-amber-600"}`}>
                        {days < 0 ? `${Math.abs(days)}d atrás` : `${days}d`}
                      </span>
                    </td>
                    <td className="px-4 py-3"><StatusBadge value={ec.status} /></td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
