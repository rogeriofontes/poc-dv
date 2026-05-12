"use client";

import dynamic from "next/dynamic";

const ExpirationsClient = dynamic(() => import("./client"), {
  ssr: false,
  loading: () => <div className="p-6 text-gray-400">Carregando expirações...</div>,
});

export default function Page() {
  return <ExpirationsClient />;
}
