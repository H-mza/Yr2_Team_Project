
import './App.css'
import {HashRouter as Router, Routes, Route} from 'react-router-dom'
import MenuLanding from './pages/MenuLanding'
import Menu from './pages/Menu'
import CustomerLogin from './pages/CustomerLogin'
import WaiterLogin from './pages/WaiterLogin'
import WaiterDashboard from './pages/WaiterDashboard'

function App() {

  return (
    <Router>
      <Routes>
        <Route path="/" element={<MenuLanding/>}/>
        <Route path="/menu" element={<Menu/>}/>
        <Route path="/customer-login" element={<CustomerLogin/>}/>
        <Route path="/waiter-login" element={<WaiterLogin/>}/>
        <Route path="/waiter-dashboard" element={<WaiterDashboard/>}/>
      </Routes>
    </Router>
  )
}

export default App
