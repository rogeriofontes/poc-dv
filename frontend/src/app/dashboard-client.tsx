"use client";

import { use, useState } from "react";
import {
  employees as empApi,
  certifications as certApi,
  employeeCertifications as ecApi,
  squads as squadApi,
  vouchers as vchApi,
} from "@/lib/api";
import Card from "@/components/card";
import StatusBadge from "@/components/status-badge";
import {
  Users,
  Award,
  AlertTriangle,
  UsersRound,
  Ticket,
  TrendingUp,
} from "lucide-react";

export default function DashboardClient() {
  const [promise] = useState(() =>
    Promise.all([
      empApi.list(),
      certApi.list(),
      ecApi.list(),
      squadApi.list(),
      vchApi.list(),
    ])
  );
  const [e, c, ec, s, v] = use(promise);
  const emps = e.content;
  const certs = c.content;
  const empCerts = ec.content;
  const sqs = s.content;
  const vchs = v.content;

  const activeEmps = emps.filter((emp) => emp.status === "ACTIVE").length;
  const activeCerts = empCerts.filter(
    (cert) => cert.status === "ACTIVE"
  ).length;
  const expiringSoon = empCerts.filter(
    (cert) => cert.status === "EXPIRING_SOON"
  ).length;
  const expired = empCerts.filter((cert) => cert.status === "EXPIRED").length;
  const availableVouchers = vchs.filter(
    (vch) => vch.status === "AVAILABLE"
  ).length;

  const levelCounts: Record<string, number> = {};
  empCerts.forEach((cert) => {
    const lvl = cert.certification.level;
    levelCounts[lvl] = (levelCounts[lvl] || 0) + 1;
  });

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-gray-900">Dashboard</h1>
        <p className="text-sm text-gray-500">
          Visão geral do programa de certificações AWS
        </p>
      </div>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-6">
        <Card title="Colaboradores Ativos" value={activeEmps} subtitle={`${emps.length} total`} icon={<Users className="h-5 w-5" />} />
        <Card title="Certificações Ativas" value={activeCerts} color="text-green-600" icon={<Award className="h-5 w-5" />} />
        <Card title="Expirando em Breve" value={expiringSoon} color="text-amber-600" icon={<AlertTriangle className="h-5 w-5" />} />
        <Card title="Expiradas" value={expired} color="text-red-600" icon={<AlertTriangle className="h-5 w-5" />} />
        <Card title="Squads" value={sqs.length} icon={<UsersRound className="h-5 w-5" />} />
        <Card title="Vouchers Disponíveis" value={availableVouchers} subtitle={`${vchs.length} total`} icon={<Ticket className="h-5 w-5" />} />
      </div>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
        <div className="rounded-xl border border-gray-200 bg-white p-5 shadow-sm">
          <h2 className="text-sm font-semibold text-gray-700 mb-4 flex items-center gap-2">
            <TrendingUp className="h-4 w-4" />
            Certificações por Nível
          </h2>
          <div className="space-y-3">
            {["FOUNDATIONAL", "ASSOCIATE", "PROFESSIONAL", "SPECIALTY"].map((level) => {
              const count = levelCounts[level] || 0;
              const total = empCerts.length || 1;
              const pct = Math.round((count / total) * 100);
              return (
                <div key={level}>
                  <div className="flex items-center justify-between mb-1">
                    <StatusBadge value={level} />
                    <span className="text-sm font-medium text-gray-700">{count}</span>
                  </div>
                  <div className="h-2 rounded-full bg-gray-100">
                    <div className="h-2 rounded-full bg-orange-400 transition-all" style={{ width: `${pct}%` }} />
                  </div>
                </div>
              );
            })}
          </div>
        </div>

        <div className="rounded-xl border border-gray-200 bg-white p-5 shadow-sm">
          <h2 className="text-sm font-semibold text-gray-700 mb-4 flex items-center gap-2">
            <Award className="h-4 w-4" />
            Certificações Recentes
          </h2>
          {empCerts.length === 0 ? (
            <p className="text-sm text-gray-400">Nenhuma certificação registrada</p>
          ) : (
            <div className="space-y-3">
              {empCerts.slice(0, 5).map((cert) => (
                <div key={cert.id} className="flex items-center justify-between rounded-lg border border-gray-100 p-3">
                  <div>
                    <p className="text-sm font-medium text-gray-800">{cert.certification.name}</p>
                    <p className="text-xs text-gray-500">{cert.certification.code} — obtida em {cert.obtainedAt}</p>
                  </div>
                  <StatusBadge value={cert.status} />
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      <div className="rounded-xl border border-gray-200 bg-white p-5 shadow-sm">
        <h2 className="text-sm font-semibold text-gray-700 mb-4">Catálogo AWS ({certs.length} certificações)</h2>
        <div className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
          {certs.map((cert) => (
            <div key={cert.id} className="rounded-lg border border-gray-100 p-3 hover:border-orange-200 transition-colors">
              <p className="text-sm font-medium text-gray-800">{cert.name}</p>
              <div className="mt-2 flex items-center gap-2">
                <StatusBadge value={cert.level} />
                <span className="text-xs text-gray-500">{cert.code}</span>
              </div>
              <p className="mt-1 text-xs text-gray-400">US$ {cert.examCost} · {cert.validityYears} anos</p>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
