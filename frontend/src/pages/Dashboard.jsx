import React from 'react'
import { useNavigate } from 'react-router-dom'

function Dashboard() {
  const navigate = useNavigate()
  const user = JSON.parse(localStorage.getItem('user') || '{}')

  const handleLogout = () => {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    navigate('/login')
  }

  return (
    <div style={styles.container}>
      <header style={styles.header}>
        <h1>Live Payroll System</h1>
        <div style={styles.userInfo}>
          <span>Welcome, {user.fullName || user.email}</span>
          <button onClick={handleLogout} style={styles.logoutButton}>Logout</button>
        </div>
      </header>
      <main style={styles.main}>
        <h2>Dashboard</h2>
        <div style={styles.cardGrid}>
          <div style={styles.card} onClick={() => navigate('/attendance')}>
            <h3>Attendance</h3>
            <p>Manage your attendance records</p>
          </div>
          <div style={styles.card} onClick={() => navigate('/leave')}>
            <h3>Leave Management</h3>
            <p>Apply and track leave requests</p>
          </div>
          <div style={styles.card} onClick={() => navigate('/payroll')}>
            <h3>Payroll</h3>
            <p>View and manage payroll calculations</p>
          </div>
        </div>
      </main>
    </div>
  )
}

const styles = {
  container: {
    minHeight: '100vh',
    backgroundColor: '#f5f5f5',
  },
  header: {
    backgroundColor: '#007bff',
    color: 'white',
    padding: '1rem 2rem',
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  userInfo: {
    display: 'flex',
    alignItems: 'center',
    gap: '1rem',
  },
  logoutButton: {
    padding: '0.5rem 1rem',
    backgroundColor: 'white',
    color: '#007bff',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
  },
  main: {
    padding: '2rem',
    maxWidth: '1200px',
    margin: '0 auto',
  },
  cardGrid: {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fit, minmax(250px, 1fr))',
    gap: '1.5rem',
    marginTop: '2rem',
  },
  card: {
    backgroundColor: 'white',
    padding: '2rem',
    borderRadius: '8px',
    boxShadow: '0 2px 4px rgba(0,0,0,0.1)',
    cursor: 'pointer',
    transition: 'transform 0.2s',
  },
}

export default Dashboard
