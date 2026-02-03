
import './App.css'
import {HashRouter as Router, Routes, Route} from 'react-router-dom'
import MenuLanding from './pages/MenuLanding'
import Menu from './pages/Menu'

function App() {

  return (
    <Router>
      <Routes>
        <Route path="/" element={<MenuLanding/>}/>
        <Route path="/menu" element={<Menu/>}/>
      </Routes>
    </Router>
  )
}

export default App
