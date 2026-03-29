import { NavLink } from 'react-router-dom';
import { useAuthStore } from '../../stores/authStore';

const navItems = [
  { path: '/dashboard', label: 'Dashboard', icon: '📊' },
  { path: '/test-runs', label: 'Test Runs', icon: '🧪' },
  { path: '/test-cases', label: 'Test Cases', icon: '📋' },
  { path: '/flaky-tests', label: 'Flaky Tests', icon: '⚠️' },
];

export default function Sidebar() {
  const { user, logout } = useAuthStore();

  return (
    <aside className="w-64 bg-gray-900 text-white flex flex-col min-h-screen">
      <div className="p-6 border-b border-gray-700">
        <h1 className="text-xl font-bold">QA Insight</h1>
        <p className="text-gray-400 text-xs mt-1">Test Intelligence</p>
      </div>

      <nav className="flex-1 py-4">
        {navItems.map((item) => (
          <NavLink
            key={item.path}
            to={item.path}
            className={({ isActive }) =>
              `flex items-center gap-3 px-6 py-3 text-sm transition ${
                isActive
                  ? 'bg-primary-600 text-white border-r-4 border-primary-300'
                  : 'text-gray-300 hover:bg-gray-800 hover:text-white'
              }`
            }
          >
            <span>{item.icon}</span>
            <span>{item.label}</span>
          </NavLink>
        ))}
      </nav>

      <div className="p-4 border-t border-gray-700">
        <div className="text-sm text-gray-400 mb-2">
          <p className="font-medium text-white">{user?.fullName}</p>
          <p className="text-xs">{user?.role}</p>
        </div>
        <button
          onClick={logout}
          className="w-full text-left text-sm text-gray-400 hover:text-white transition"
        >
          Sign Out
        </button>
      </div>
    </aside>
  );
}
