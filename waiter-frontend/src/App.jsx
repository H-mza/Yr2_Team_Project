import './App.css'
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom'
import WaiterLogin from './pages/WaiterLogin'
import WaiterDashboard from './pages/WaiterDashboard'

function App() {

  return (
    <Router>
      <Routes>
        <Route path="/" element={<WaiterLogin/>}/>
        <Route path="/waiter-dashboard" element={<WaiterDashboard/>}/>
      </Routes>
    </Router>
  )
}

export default App
