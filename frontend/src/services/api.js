const API_BASE_URL = '/api';

const api = {
  // Auth endpoints
  login: async (email, password) => {
    const response = await fetch(`${API_BASE_URL}/auth/login`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({ email, password }),
    });
    return response.json();
  },

  register: async (userData) => {
    const response = await fetch(`${API_BASE_URL}/auth/register`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(userData),
    });
    return response.json();
  },

  // User endpoints
  getCurrentUser: async (email) => {
    const token = localStorage.getItem('token');
    const response = await fetch(`${API_BASE_URL}/auth/me?email=${email}`, {
      headers: {
        'Authorization': `Bearer ${token}`,
      },
    });
    return response.json();
  },

  // Attendance endpoints
  clockIn: async (userId) => {
    const token = localStorage.getItem('token');
    const response = await fetch(`${API_BASE_URL}/attendance/clock-in?userId=${userId}`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`,
      },
    });
    return response.json();
  },

  clockOut: async (userId) => {
    const token = localStorage.getItem('token');
    const response = await fetch(`${API_BASE_URL}/attendance/clock-out?userId=${userId}`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`,
      },
    });
    return response.json();
  },

  getAttendance: async (userId) => {
    const token = localStorage.getItem('token');
    const response = await fetch(`${API_BASE_URL}/attendance/user/${userId}`, {
      headers: {
        'Authorization': `Bearer ${token}`,
      },
    });
    return response.json();
  },

  // Leave endpoints
  applyLeave: async (leaveData) => {
    const token = localStorage.getItem('token');
    const params = new URLSearchParams(leaveData);
    const response = await fetch(`${API_BASE_URL}/leave/requests?${params}`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`,
      },
    });
    return response.json();
  },

  getLeaveRequests: async (userId) => {
    const token = localStorage.getItem('token');
    const response = await fetch(`${API_BASE_URL}/leave/requests/user/${userId}`, {
      headers: {
        'Authorization': `Bearer ${token}`,
      },
    });
    return response.json();
  },

  getLeaveTypes: async () => {
    const token = localStorage.getItem('token');
    const response = await fetch(`${API_BASE_URL}/leave/types`, {
      headers: {
        'Authorization': `Bearer ${token}`,
      },
    });
    return response.json();
  },

  // Payroll endpoints
  calculatePayroll: async (config, context) => {
    const token = localStorage.getItem('token');
    const response = await fetch(`${API_BASE_URL}/payroll/calculate`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`,
      },
      body: JSON.stringify({ config, context }),
    });
    return response.json();
  },

  testCalculate: async (config, context) => {
    const token = localStorage.getItem('token');
    const response = await fetch(`${API_BASE_URL}/payroll/test-calculate`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`,
      },
      body: JSON.stringify({ config, context }),
    });
    return response.json();
  },
};

export default api;
