import './App.css'
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom'
import WaiterLogin from './pages/WaiterLogin'
import WaiterDashboard from './pages/WaiterDashboard'
import KitchenLogin from './pages/KitchenLogin'
import KitchenDashboard from './pages/KitchenDashboard'

function App() {

  return (
    <Router basename="/waiter-frontend">
      <Routes>
        <Route path="/" element={<WaiterLogin/>}/>
        <Route path="/waiter-login" element={<WaiterLogin/>}/>
        <Route path="/waiter-dashboard" element={<WaiterDashboard/>}/>
        <Route path="/kitchen-login" element={<KitchenLogin/>}/>
        <Route path="/kitchen-dashboard" element={<KitchenDashboard/>}/>
      </Routes>
    </Router>
  )
}

export default App
