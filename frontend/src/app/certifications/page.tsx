"use client";

import dynamic from "next/dynamic";

const CertificationsClient = dynamic(() => import("./client"), {
  ssr: false,
  loading: () => <div className="p-6 text-gray-400">Carregando certificações...</div>,
});

export default function Page() {
  return <CertificationsClient />;
}
