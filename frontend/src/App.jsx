import React from 'react'
import { Routes, Route, Navigate } from 'react-router-dom'
import { useUserStore } from './stores/userStore'
import Login from './pages/Login'
import MainLayout from './layouts/MainLayout'
import Dashboard from './pages/Dashboard'
import MyAssets from './pages/MyAssets'
import AssetRequests from './pages/AssetRequests'
import AssetRequestCreate from './pages/AssetRequestCreate'
import AssetRequestDetail from './pages/AssetRequestDetail'
import AssetManagement from './pages/admin/AssetManagement'
import AssetCreate from './pages/admin/AssetCreate'
import RequestManagement from './pages/admin/RequestManagement'
import InventoryManagement from './pages/admin/InventoryManagement'
import MaintenanceManagement from './pages/admin/MaintenanceManagement'

const ProtectedRoute = ({ children }) => {
  const { isAuthenticated } = useUserStore()
  
  if (!isAuthenticated) {
    return <Navigate to="/login" replace />
  }
  
  return children
}

function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route
        path="/*"
        element={
          <ProtectedRoute>
            <MainLayout />
          </ProtectedRoute>
        }
      >
        <Route index element={<Navigate to="/dashboard" replace />} />
        <Route path="dashboard" element={<Dashboard />} />
        <Route path="my-assets" element={<MyAssets />} />
        <Route path="requests" element={<AssetRequests />} />
        <Route path="requests/create" element={<AssetRequestCreate />} />
        <Route path="requests/:id" element={<AssetRequestDetail />} />
        
        <Route path="admin/assets" element={<AssetManagement />} />
        <Route path="admin/assets/create" element={<AssetCreate />} />
        <Route path="admin/requests" element={<RequestManagement />} />
        <Route path="admin/inventories" element={<InventoryManagement />} />
        <Route path="admin/maintenance" element={<MaintenanceManagement />} />
      </Route>
    </Routes>
  )
}

export default App
