import { createRoot } from 'react-dom/client'
import App from './App.jsx'
import './styles.css'

// Sem <StrictMode>: em desenvolvimento ele monta tudo duas vezes, e as etiquetas <Html> do drei
// (que criam um React root próprio) se perdem nessa desmontagem dupla.
createRoot(document.getElementById('root')).render(<App />)
