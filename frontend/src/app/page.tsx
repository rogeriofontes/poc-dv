"use client";

import dynamic from "next/dynamic";

const DashboardClient = dynamic(() => import("./dashboard-client"), {
  ssr: false,
  loading: () => <div className="p-6 text-gray-400">Carregando dashboard...</div>,
});

export default function Page() {
  return <DashboardClient />;
}
