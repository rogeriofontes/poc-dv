"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import {
  LayoutDashboard,
  Users,
  Shield,
  AlertTriangle,
  UsersRound,
  Award,
} from "lucide-react";

const NAV = [
  { href: "/", label: "Dashboard", icon: LayoutDashboard },
  { href: "/employees", label: "Colaboradores", icon: Users },
  { href: "/certifications", label: "Certificações", icon: Award },
  { href: "/expirations", label: "Expirações", icon: AlertTriangle },
  { href: "/squads", label: "Squads", icon: UsersRound },
];

export default function Sidebar() {
  const pathname = usePathname();

  return (
    <aside className="fixed inset-y-0 left-0 z-30 flex w-60 flex-col border-r border-gray-200 bg-white">
      <div className="flex h-14 items-center gap-2 border-b border-gray-200 px-4">
        <Shield className="h-6 w-6 text-orange-500" />
        <span className="text-sm font-bold tracking-tight">
          AWS Cert Manager
        </span>
      </div>
      <nav className="flex-1 overflow-y-auto p-3 space-y-1">
        {NAV.map(({ href, label, icon: Icon }) => {
          const active =
            href === "/" ? pathname === "/" : pathname.startsWith(href);
          return (
            <Link
              key={href}
              href={href}
              className={`flex items-center gap-3 rounded-md px-3 py-2 text-sm font-medium transition-colors ${
                active
                  ? "bg-orange-50 text-orange-700"
                  : "text-gray-600 hover:bg-gray-100 hover:text-gray-900"
              }`}
            >
              <Icon className="h-4 w-4" />
              {label}
            </Link>
          );
        })}
      </nav>
      <div className="border-t border-gray-200 p-3 text-xs text-gray-400 text-center">
        v0.1.0 — DDD Modular Monolith
      </div>
    </aside>
  );
}
