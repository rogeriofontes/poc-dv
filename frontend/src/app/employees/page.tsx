"use client";

import dynamic from "next/dynamic";

const EmployeesClient = dynamic(() => import("./client"), {
  ssr: false,
  loading: () => <div className="p-6 text-gray-400">Carregando colaboradores...</div>,
});

export default function Page() {
  return <EmployeesClient />;
}
