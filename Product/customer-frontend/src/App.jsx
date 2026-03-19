import './App.css'
import {BrowserRouter as Router, Routes, Route} from 'react-router-dom'
import MenuLanding from './pages/MenuLanding'
import Menu from './pages/Menu'
import CustomerLogin from './pages/CustomerLogin'
import OrderSummary from './pages/OrderSummary'
import PaymentScreen from './pages/PaymentScreen'
import ReceiptScreen from './pages/ReceiptScreen';


function App() {

  return (
    <Router basename="/customer">
      <Routes>
        <Route path="/" element={<MenuLanding/>}/>
        <Route path="/menu" element={<Menu/>}/>
        <Route path="/customer-login" element={<CustomerLogin/>}/>
        <Route path="/order-summary" element={<OrderSummary/>}/>
        <Route path="/payment" element={<PaymentScreen/>}/>
        <Route path="/receipt" element={<ReceiptScreen/>}/>
      </Routes>
    </Router>
  )
}

export default App
