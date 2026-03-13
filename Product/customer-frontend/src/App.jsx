
import './App.css'
import {BrowserRouter as Router, Routes, Route} from 'react-router-dom'
import MenuLanding from './pages/MenuLanding'
import Menu from './pages/Menu'
import CustomerLogin from './pages/CustomerLogin'

function App() {

  return (
    <Router basename="/customer-frontend">
      <Routes>
        <Route path="/" element={<MenuLanding/>}/>
        <Route path="/menu" element={<Menu/>}/>
        <Route path="/customer-login" element={<CustomerLogin/>}/>
      </Routes>
    </Router>
  )
}

export default App
