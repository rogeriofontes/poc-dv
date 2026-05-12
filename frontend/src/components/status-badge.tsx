const COLORS: Record<string, string> = {
  ACTIVE: "bg-green-100 text-green-800",
  INACTIVE: "bg-gray-100 text-gray-600",
  ON_LEAVE: "bg-yellow-100 text-yellow-800",
  EXPIRING_SOON: "bg-amber-100 text-amber-800",
  EXPIRED: "bg-red-100 text-red-800",
  DRAFT: "bg-blue-100 text-blue-700",
  IN_PROGRESS: "bg-indigo-100 text-indigo-700",
  COMPLETED: "bg-green-100 text-green-800",
  CANCELLED: "bg-gray-100 text-gray-500",
  AVAILABLE: "bg-green-100 text-green-800",
  RESERVED: "bg-purple-100 text-purple-800",
  USED: "bg-gray-100 text-gray-600",
  PENDING: "bg-slate-100 text-slate-600",
  FOUNDATIONAL: "bg-sky-100 text-sky-800",
  ASSOCIATE: "bg-blue-100 text-blue-800",
  PROFESSIONAL: "bg-purple-100 text-purple-800",
  SPECIALTY: "bg-orange-100 text-orange-800",
  LEADER: "bg-amber-100 text-amber-800",
  MEMBER: "bg-slate-100 text-slate-600",
};

export default function StatusBadge({ value }: { value: string }) {
  const color = COLORS[value] || "bg-gray-100 text-gray-600";
  return (
    <span
      className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium ${color}`}
    >
      {value.replace(/_/g, " ")}
    </span>
  );
}
