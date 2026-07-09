import React, { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../services/api'

function Payroll() {
  const navigate = useNavigate()
  const [config, setConfig] = useState({
    name: 'Standard Payroll',
    description: 'Standard payroll configuration',
    components: [
      { id: 1, name: 'Basic_Pay', type: 'FIXED', formula: null, order: 1, isEarning: true },
      { id: 2, name: 'HRA', type: 'CALCULATED', formula: 'Basic_Pay * 0.40', order: 2, isEarning: true },
      { id: 3, name: 'DA', type: 'CALCULATED', formula: 'Basic_Pay * 0.20', order: 3, isEarning: true },
      { id: 4, name: 'Total_Earnings', type: 'CALCULATED', formula: 'Basic_Pay + HRA + DA', order: 4, isEarning: true },
      { id: 5, name: 'Provident_Fund', type: 'CALCULATED', formula: 'Basic_Pay * 0.12', order: 5, isEarning: false },
      { id: 6, name: 'Professional_Tax', type: 'FIXED', formula: '200', order: 6, isEarning: false },
      { id: 7, name: 'Total_Deductions', type: 'CALCULATED', formula: 'Provident_Fund + Professional_Tax', order: 7, isEarning: false },
      { id: 8, name: 'Net_Pay', type: 'CALCULATED', formula: 'Total_Earnings - Total_Deductions', order: 8, isEarning: true },
    ],
  })
  const [context, setContext] = useState({
    Basic_Pay: 50000,
  })
  const [results, setResults] = useState(null)
  const [loading, setLoading] = useState(false)

  const handleTestCalculate = async () => {
    setLoading(true)
    try {
      const response = await api.testCalculate(config, context)
      if (response.success) {
        setResults(response.data)
      } else {
        alert(response.message || 'Calculation failed')
      }
    } catch (err) {
      alert('Calculation failed. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  const handleContextChange = (key, value) => {
    setContext({ ...context, [key]: parseFloat(value) || 0 })
  }

  const handleComponentChange = (index, field, value) => {
    const newComponents = [...config.components]
    newComponents[index][field] = value
    setConfig({ ...config, components: newComponents })
  }

  return (
    <div style={styles.container}>
      <header style={styles.header}>
        <h1>Payroll Spreadsheet Engine</h1>
        <button onClick={() => navigate('/dashboard')} style={styles.backButton}>Back to Dashboard</button>
      </header>
      <main style={styles.main}>
        <div style={styles.section}>
          <h3>Input Context</h3>
          <div style={styles.contextGrid}>
            {Object.entries(context).map(([key, value]) => (
              <div key={key} style={styles.contextItem}>
                <label style={styles.label}>{key}:</label>
                <input
                  type="number"
                  value={value}
                  onChange={(e) => handleContextChange(key, e.target.value)}
                  style={styles.input}
                />
              </div>
            ))}
          </div>
        </div>

        <div style={styles.section}>
          <h3>Payroll Configuration</h3>
          <table style={styles.table}>
            <thead>
              <tr>
                <th style={styles.th}>Order</th>
                <th style={styles.th}>Component Name</th>
                <th style={styles.th}>Type</th>
                <th style={styles.th}>Formula</th>
                <th style={styles.th}>Earning</th>
              </tr>
            </thead>
            <tbody>
              {config.components.map((component, index) => (
                <tr key={component.id}>
                  <td style={styles.td}>
                    <input
                      type="number"
                      value={component.order}
                      onChange={(e) => handleComponentChange(index, 'order', parseInt(e.target.value))}
                      style={styles.smallInput}
                    />
                  </td>
                  <td style={styles.td}>
                    <input
                      type="text"
                      value={component.name}
                      onChange={(e) => handleComponentChange(index, 'name', e.target.value)}
                      style={styles.smallInput}
                    />
                  </td>
                  <td style={styles.td}>
                    <select
                      value={component.type}
                      onChange={(e) => handleComponentChange(index, 'type', e.target.value)}
                      style={styles.smallInput}
                    >
                      <option value="FIXED">Fixed</option>
                      <option value="CALCULATED">Calculated</option>
                    </select>
                  </td>
                  <td style={styles.td}>
                    <input
                      type="text"
                      value={component.formula || ''}
                      onChange={(e) => handleComponentChange(index, 'formula', e.target.value)}
                      style={styles.smallInput}
                      disabled={component.type === 'FIXED'}
                    />
                  </td>
                  <td style={styles.td}>
                    <input
                      type="checkbox"
                      checked={component.isEarning}
                      onChange={(e) => handleComponentChange(index, 'isEarning', e.target.checked)}
                    />
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        <button 
          onClick={handleTestCalculate} 
          style={styles.calculateButton}
          disabled={loading}
        >
          {loading ? 'Calculating...' : 'Test Calculate'}
        </button>

        {results && (
          <div style={styles.section}>
            <h3>Calculation Results</h3>
            <table style={styles.table}>
              <thead>
                <tr>
                  <th style={styles.th}>Component</th>
                  <th style={styles.th}>Value</th>
                </tr>
              </thead>
              <tbody>
                {Object.entries(results).map(([key, value]) => (
                  <tr key={key}>
                    <td style={styles.td}>{key}</td>
                    <td style={styles.td}>{typeof value === 'number' ? value.toFixed(2) : value}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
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
  section: {
    backgroundColor: 'white',
    padding: '2rem',
    borderRadius: '8px',
    boxShadow: '0 2px 4px rgba(0,0,0,0.1)',
    marginBottom: '2rem',
  },
  contextGrid: {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))',
    gap: '1rem',
  },
  contextItem: {
    display: 'flex',
    flexDirection: 'column',
    gap: '0.5rem',
  },
  label: {
    fontWeight: 'bold',
    color: '#333',
  },
  input: {
    padding: '0.5rem',
    border: '1px solid #ddd',
    borderRadius: '4px',
    fontSize: '1rem',
  },
  smallInput: {
    padding: '0.25rem',
    border: '1px solid #ddd',
    borderRadius: '4px',
    fontSize: '0.875rem',
    width: '100%',
  },
  table: {
    width: '100%',
    borderCollapse: 'collapse',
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
  calculateButton: {
    padding: '0.75rem 1.5rem',
    backgroundColor: '#28a745',
    color: 'white',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    fontSize: '1rem',
    marginBottom: '2rem',
  },
}

export default Payroll
