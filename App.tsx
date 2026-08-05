import { Routes, Route, Navigate } from 'react-router-dom';
import { useAuthStore } from './store/authStore';
import Layout from './components/Layout';
import LoginPage from './pages/LoginPage';
import DashboardPage from './pages/DashboardPage';
import ProjectDetailPage from './pages/ProjectDetailPage';
import StrategyEditorPage from './pages/StrategyEditorPage';
import BacktestPage from './pages/BacktestPage';
import OptimizationPage from './pages/OptimizationPage';
import OptimizationResultsPage from './pages/OptimizationResultsPage';

function Protected({ children }: { children: React.ReactNode }) {
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated());
  return isAuthenticated ? <>{children}</> : <Navigate to="/login" replace />;
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route element={<Protected><Layout /></Protected>}>
        <Route path="/" element={<Navigate to="/dashboard" replace />} />
        <Route path="/dashboard" element={<DashboardPage />} />
        <Route path="/projects/:projectId" element={<ProjectDetailPage />} />
        <Route path="/projects/:projectId/strategy" element={<StrategyEditorPage />} />
        <Route path="/projects/:projectId/backtest" element={<BacktestPage />} />
        <Route path="/projects/:projectId/backtest/:runId" element={<BacktestPage />} />
        <Route path="/projects/:projectId/optimization" element={<OptimizationPage />} />
        <Route path="/projects/:projectId/optimization/:runId" element={<OptimizationResultsPage />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
