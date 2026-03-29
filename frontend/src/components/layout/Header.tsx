import { useAuthStore } from '../../stores/authStore';

export default function Header() {
  const user = useAuthStore((s) => s.user);

  return (
    <header className="bg-white border-b border-gray-200 px-6 py-4 flex items-center justify-between">
      <div>
        <h2 className="text-lg font-semibold text-gray-800">Welcome back, {user?.fullName}</h2>
        <p className="text-sm text-gray-500">Tenant: {user?.tenantId}</p>
      </div>
      <div className="flex items-center gap-4">
        <span className="px-3 py-1 bg-primary-100 text-primary-700 rounded-full text-xs font-medium">
          {user?.role}
        </span>
      </div>
    </header>
  );
}
