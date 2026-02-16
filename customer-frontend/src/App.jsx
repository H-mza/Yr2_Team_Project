
import './App.css'
import {HashRouter as Router, Routes, Route} from 'react-router-dom'
import MenuLanding from './pages/MenuLanding'
import Menu from './pages/Menu'
import WaiterLogin from './pages/WaiterLogin'

function App() {

  return (
    <Router>
      <Routes>
        <Route path="/" element={<MenuLanding/>}/>
        <Route path="/menu" element={<Menu/>}/>
        <Route path="/waiter-login" element={<WaiterLogin/>}/>
      </Routes>
    </Router>
  )
}

export default App
