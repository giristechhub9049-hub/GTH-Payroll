import React, { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../services/api'

function Attendance() {
  const navigate = useNavigate()
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  const [attendance, setAttendance] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    fetchAttendance()
  }, [])

  const fetchAttendance = async () => {
    try {
      const response = await api.getAttendance(user.id)
      if (response.success) {
        setAttendance(response.data)
      }
    } catch (err) {
      console.error('Failed to fetch attendance:', err)
    } finally {
      setLoading(false)
    }
  }

  const handleClockIn = async () => {
    try {
      const response = await api.clockIn(user.id)
      if (response.success) {
        alert('Clocked in successfully!')
        fetchAttendance()
      } else {
        alert(response.message || 'Clock in failed')
      }
    } catch (err) {
      alert('Clock in failed. Please try again.')
    }
  }

  const handleClockOut = async () => {
    try {
      const response = await api.clockOut(user.id)
      if (response.success) {
        alert('Clocked out successfully!')
        fetchAttendance()
      } else {
        alert(response.message || 'Clock out failed')
      }
    } catch (err) {
      alert('Clock out failed. Please try again.')
    }
  }

  return (
    <div style={styles.container}>
      <header style={styles.header}>
        <h1>Attendance Management</h1>
        <button onClick={() => navigate('/dashboard')} style={styles.backButton}>Back to Dashboard</button>
      </header>
      <main style={styles.main}>
        <div style={styles.actionButtons}>
          <button onClick={handleClockIn} style={styles.clockInButton}>Clock In</button>
          <button onClick={handleClockOut} style={styles.clockOutButton}>Clock Out</button>
        </div>
        
        <h3>Attendance History</h3>
        {loading ? (
          <p>Loading...</p>
        ) : (
          <table style={styles.table}>
            <thead>
              <tr>
                <th style={styles.th}>Date</th>
                <th style={styles.th}>Clock In</th>
                <th style={styles.th}>Clock Out</th>
                <th style={styles.th}>Total Hours</th>
                <th style={styles.th}>Status</th>
              </tr>
            </thead>
            <tbody>
              {attendance.map((record) => (
                <tr key={record.id}>
                  <td style={styles.td}>{record.date}</td>
                  <td style={styles.td}>{record.clockIn || '-'}</td>
                  <td style={styles.td}>{record.clockOut || '-'}</td>
                  <td style={styles.td}>{record.totalHours || '-'}</td>
                  <td style={styles.td}>{record.status}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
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
  backButton: {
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
  actionButtons: {
    display: 'flex',
    gap: '1rem',
    marginBottom: '2rem',
  },
  clockInButton: {
    padding: '0.75rem 1.5rem',
    backgroundColor: '#28a745',
    color: 'white',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    fontSize: '1rem',
  },
  clockOutButton: {
    padding: '0.75rem 1.5rem',
    backgroundColor: '#dc3545',
    color: 'white',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    fontSize: '1rem',
  },
  table: {
    width: '100%',
    borderCollapse: 'collapse',
    backgroundColor: 'white',
    borderRadius: '8px',
    overflow: 'hidden',
    boxShadow: '0 2px 4px rgba(0,0,0,0.1)',
  },
  th: {
    backgroundColor: '#007bff',
    color: 'white',
    padding: '0.75rem',
    textAlign: 'left',
  },
  td: {
    padding: '0.75rem',
    borderBottom: '1px solid #ddd',
  },
}

export default Attendance
