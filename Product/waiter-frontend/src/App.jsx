import './App.css'
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom'
import WaiterLogin from './pages/WaiterLogin'
import WaiterDashboard from './pages/WaiterDashboard'
import KitchenLogin from './pages/KitchenLogin'
import KitchenDashboard from './pages/KitchenDashboard'
import ManagerLogin from './pages/ManagerLogin'
import ManagerDashboard from './pages/ManagerDashboard'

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
        <Route path="/manager-dashboard" element={<ManagerDashboard/>}/>
      </Routes>
    </Router>
  )
}

export default App
