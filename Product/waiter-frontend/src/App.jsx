import './App.css'
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom'
import WaiterLogin from './pages/WaiterLogin'
import WaiterDashboard from './pages/WaiterDashboard'
import KitchenLogin from './pages/KitchenLogin'
import KitchenDashboard from './pages/KitchenDashboard'
import ManagerLogin from './pages/ManagerLogin'

function App() {

  return (
    <Router basename="/waiter">
      <Routes>
        <Route path="/" element={<WaiterLogin/>}/>
        <Route path="/waiter-login" element={<WaiterLogin/>}/>
        <Route path="/waiter-dashboard" element={<WaiterDashboard/>}/>
        <Route path="/kitchen-login" element={<KitchenLogin/>}/>
        <Route path="/kitchen-dashboard" element={<KitchenDashboard/>}/>
        <Route path="/manager-login" element={<ManagerLogin/>}/>
        <Route
          path="/manager-dashboard"
          element={<div style={{ padding: '20px', fontFamily: 'Arial, sans-serif' }}>Manager Dashboard (TODO)</div>}
        />
      </Routes>
    </Router>
  )
}

export default App
