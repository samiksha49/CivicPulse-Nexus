import React from 'react'
import { createRoot } from 'react-dom/client'
import App from './App.jsx'
import './App.css'
import keycloak from './auth/keycloak.js'

async function start() {
  try {
    await keycloak.init({ onLoad: 'check-sso', pkceMethod: 'S256', checkLoginIframe: false })
  } catch (error) {
    console.warn('Keycloak is not available yet. Milestone 1/2 screens remain available; Milestone 3 APIs require login.', error)
  }
  createRoot(document.getElementById('root')).render(<React.StrictMode><App /></React.StrictMode>)
}
start()
