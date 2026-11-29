import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router-dom'
import { Toaster } from 'sonner'
import './index.css'
import App from './App.tsx'

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <BrowserRouter>
      <App />
      {/* Mensagens de sucesso/erro (toast) de toda a aplicação */}
      <Toaster richColors closeButton position="top-right" />
    </BrowserRouter>
  </StrictMode>,
)
