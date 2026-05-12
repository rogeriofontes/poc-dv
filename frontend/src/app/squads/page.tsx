"use client";

import dynamic from "next/dynamic";

const SquadsClient = dynamic(() => import("./client"), {
  ssr: false,
  loading: () => <div className="p-6 text-gray-400">Carregando squads...</div>,
});

export default function Page() {
  return <SquadsClient />;
}
