import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { 
  Car, Shield, User as UserIcon, Calendar, Star, DollarSign, 
  MapPin, LogOut, Navigation, Settings, Users, Activity, CheckCircle, XCircle 
} from 'lucide-react';

axios.defaults.baseURL = 'http://localhost:8080';

const MOCK_LOCATIONS = [
  { name: "Union Square", lat: 37.7749, lng: -122.4194, addr: "Union Square, San Francisco, CA" },
  { name: "Chinatown", lat: 37.7891, lng: -122.4014, addr: "Chinatown, San Francisco, CA" },
  { name: "Golden Gate Park", lat: 37.7694, lng: -122.4862, addr: "Golden Gate Park, San Francisco, CA" },
  { name: "Fisherman's Wharf", lat: 37.8080, lng: -122.4177, addr: "Fisherman's Wharf, San Francisco, CA" }
];

function App() {
  // Auth States
  const [token, setToken] = useState(localStorage.getItem('token') || '');
  const [refreshToken, setRefreshToken] = useState(localStorage.getItem('refreshToken') || '');
  const [userRole, setUserRole] = useState(localStorage.getItem('role') || '');
  const [userEmail, setUserEmail] = useState(localStorage.getItem('email') || '');
  
  // Auth Form
  const [isLogin, setIsLogin] = useState(true);
  const [authRole, setAuthRole] = useState('user'); // 'user' or 'driver'
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [name, setName] = useState('');
  const [phone, setPhone] = useState('');
  const [licenseNumber, setLicenseNumber] = useState('');

  // UI Tab Router
  const [activeTab, setActiveTab] = useState('');

  // Notifications
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  // Core Data States
  const [profile, setProfile] = useState(null);
  const [stats, setStats] = useState(null);
  const [rides, setRides] = useState([]);
  const [vehicles, setVehicles] = useState([]);
  const [usersList, setUsersList] = useState([]);
  const [driversList, setDriversList] = useState([]);
  
  // Passenger Booking Request Form
  const [sourceLoc, setSourceLoc] = useState(MOCK_LOCATIONS[0]);
  const [destLoc, setDestLoc] = useState(MOCK_LOCATIONS[1]);
  const [currentRide, setCurrentRide] = useState(null);

  // Review Form
  const [reviewRating, setReviewRating] = useState(5);
  const [reviewComment, setReviewComment] = useState('');

  // Driver Location / Status Simulator
  const [driverLat, setDriverLat] = useState(37.7749);
  const [driverLng, setDriverLng] = useState(-122.4194);
  const [driverStatus, setDriverStatus] = useState('OFFLINE');

  // Admin Forms
  const [vLicense, setVLicense] = useState('');
  const [vModel, setVModel] = useState('');
  const [vColor, setVColor] = useState('');
  const [vType, setVType] = useState('SEDAN');
  const [assignVehId, setAssignVehId] = useState('');
  const [assignDrvId, setAssignDrvId] = useState('');

  // Apply Auth Header Token
  useEffect(() => {
    if (token) {
      axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;
      localStorage.setItem('token', token);
      localStorage.setItem('refreshToken', refreshToken);
      localStorage.setItem('role', userRole);
      localStorage.setItem('email', userEmail);
      
      // Default views based on roles
      if (userRole === 'ROLE_ADMIN') setActiveTab('admin-stats');
      else if (userRole === 'ROLE_DRIVER') {
        setActiveTab('driver-console');
        fetchDriverProfile();
      } else {
        setActiveTab('book-ride');
        fetchUserProfile();
      }
    } else {
      delete axios.defaults.headers.common['Authorization'];
      localStorage.removeItem('token');
      localStorage.removeItem('refreshToken');
      localStorage.removeItem('role');
      localStorage.removeItem('email');
    }
  }, [token]);

  const clearAlerts = () => {
    setError('');
    setSuccess('');
  };

  const handleLogout = () => {
    setToken('');
    setRefreshToken('');
    setUserRole('');
    setUserEmail('');
    setProfile(null);
    setCurrentRide(null);
    setActiveTab('');
    clearAlerts();
  };

  // ----------------------------------------------------
  // API Core Calls
  // ----------------------------------------------------

  const handleLogin = async (e) => {
    e.preventDefault();
    clearAlerts();
    try {
      const res = await axios.post('/api/auth/login', { email, password });
      const { token: accToken, refreshToken: refToken, roles } = res.data;
      setUserEmail(res.data.email);
      setUserRole(roles[0]);
      setToken(accToken);
      setRefreshToken(refToken);
      setSuccess('Successfully logged in!');
    } catch (err) {
      setError(err.response?.data?.message || 'Login failed. Please verify credentials.');
    }
  };

  const handleRegister = async (e) => {
    e.preventDefault();
    clearAlerts();
    try {
      if (authRole === 'user') {
        await axios.post('/api/auth/register/user', { name, email, password, phone });
        setSuccess('Passenger registered successfully! You can login now.');
      } else {
        await axios.post('/api/auth/register/driver', { name, email, password, phone, licenseNumber });
        setSuccess('Driver registered successfully! You can login now.');
      }
      setIsLogin(true);
    } catch (err) {
      setError(err.response?.data?.message || 'Registration failed. Try again.');
    }
  };

  // -------------------------
  // Passenger Specific APIs
  // -------------------------
  const fetchUserProfile = async () => {
    try {
      const res = await axios.get('/api/users/profile');
      setProfile(res.data);
    } catch (err) {
      setError('Failed to fetch user profile.');
    }
  };

  const updateProfile = async (e) => {
    e.preventDefault();
    clearAlerts();
    try {
      const res = await axios.put('/api/users/profile', { name: profile.name, phone: profile.phone });
      setProfile(res.data);
      setSuccess('Profile updated successfully!');
    } catch (err) {
      setError('Profile update failed.');
    }
  };

  const requestRide = async () => {
    clearAlerts();
    try {
      const res = await axios.post('/api/rides', {
        sourceLatitude: sourceLoc.lat,
        sourceLongitude: sourceLoc.lng,
        destinationLatitude: destLoc.lat,
        destinationLongitude: destLoc.lng,
        sourceAddress: sourceLoc.addr,
        destinationAddress: destLoc.addr
      });
      setCurrentRide(res.data);
      setSuccess('Ride requested! Ready to search for closest available driver.');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to submit ride request.');
    }
  };

  const searchAndMatchDriver = async () => {
    if (!currentRide) return;
    clearAlerts();
    try {
      const res = await axios.post(`/api/rides/${currentRide.id}/match`);
      setCurrentRide(res.data);
      setSuccess('Driver matched successfully!');
    } catch (err) {
      setError(err.response?.data?.message || 'No drivers available nearby.');
    }
  };

  const submitRideReview = async (e) => {
    e.preventDefault();
    if (!currentRide) return;
    clearAlerts();
    try {
      await axios.post(`/api/reviews/ride/${currentRide.id}`, {
        rating: reviewRating,
        comment: reviewComment
      });
      setSuccess('Review submitted! Thank you.');
      setCurrentRide(null);
      setReviewComment('');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to submit review.');
    }
  };

  const cancelCurrentRide = async () => {
    if (!currentRide) return;
    clearAlerts();
    try {
      const res = await axios.post(`/api/rides/${currentRide.id}/cancel`);
      setCurrentRide(null);
      setSuccess('Ride cancelled successfully.');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to cancel ride.');
    }
  };

  const simulatePayment = async (method) => {
    if (!currentRide || !currentRide.payment) return;
    clearAlerts();
    try {
      const res = await axios.post(`/api/payments/${currentRide.payment.id}/simulate`, {
        paymentMethod: method
      });
      // reload status
      const updatedRide = await axios.get(`/api/rides/${currentRide.id}`);
      setCurrentRide(updatedRide.data);
      setSuccess('Payment processed successfully!');
    } catch (err) {
      setError('Payment simulation failed.');
    }
  };

  const fetchPassengerHistory = async () => {
    try {
      const res = await axios.get('/api/users/rides');
      setRides(res.data);
    } catch (err) {
      setError('Failed to load ride history.');
    }
  };

  // -------------------------
  // Driver Specific APIs
  // -------------------------
  const fetchDriverProfile = async () => {
    try {
      const res = await axios.get('/api/drivers/profile');
      setProfile(res.data);
      setDriverStatus(res.data.status);
      setDriverLat(res.data.latitude || 37.7749);
      setDriverLng(res.data.longitude || -122.4194);
    } catch (err) {
      setError('Failed to fetch driver profile.');
    }
  };

  const updateDriverAvailability = async (statusVal) => {
    clearAlerts();
    try {
      const res = await axios.put(`/api/drivers/status?status=${statusVal}`);
      setProfile(res.data);
      setDriverStatus(res.data.status);
      setSuccess(`Status changed to ${statusVal}`);
    } catch (err) {
      setError('Failed to update status.');
    }
  };

  const simulateCoordinates = async () => {
    clearAlerts();
    try {
      const res = await axios.put(`/api/drivers/location?latitude=${driverLat}&longitude=${driverLng}`);
      setProfile(res.data);
      setSuccess(`Coordinates updated: [${driverLat}, ${driverLng}]`);
    } catch (err) {
      setError('Failed to update driver coordinates.');
    }
  };

  const fetchDriverAssignedRides = async () => {
    try {
      const res = await axios.get('/api/drivers/rides');
      setRides(res.data);
    } catch (err) {
      setError('Failed to fetch assigned rides.');
    }
  };

  const acceptRide = async (rideId) => {
    clearAlerts();
    try {
      await axios.post(`/api/rides/${rideId}/accept`);
      setSuccess('Ride accepted!');
      fetchDriverAssignedRides();
    } catch (err) {
      setError('Failed to accept ride.');
    }
  };

  const rejectRide = async (rideId) => {
    clearAlerts();
    try {
      await axios.post(`/api/rides/${rideId}/reject`);
      setSuccess('Ride rejected.');
      fetchDriverAssignedRides();
    } catch (err) {
      setError('Failed to reject ride.');
    }
  };

  const startRide = async (rideId) => {
    clearAlerts();
    try {
      await axios.post(`/api/rides/${rideId}/start`);
      setSuccess('Ride started! Drive safely.');
      fetchDriverAssignedRides();
    } catch (err) {
      setError('Failed to start ride.');
    }
  };

  const completeRide = async (rideId) => {
    clearAlerts();
    try {
      await axios.post(`/api/rides/${rideId}/complete`);
      setSuccess('Ride completed successfully! Pending customer payment.');
      fetchDriverAssignedRides();
    } catch (err) {
      setError('Failed to complete ride.');
    }
  };

  // -------------------------
  // Admin Module APIs
  // -------------------------
  const fetchAdminStats = async () => {
    try {
      const res = await axios.get('/api/admin/stats');
      setStats(res.data);
    } catch (err) {
      setError('Failed to load admin stats.');
    }
  };

  const fetchUsersList = async () => {
    try {
      const res = await axios.get('/api/admin/users');
      setUsersList(res.data);
    } catch (err) {
      setError('Failed to load users list.');
    }
  };

  const fetchDriversList = async () => {
    try {
      const res = await axios.get('/api/admin/drivers');
      setDriversList(res.data);
    } catch (err) {
      setError('Failed to load drivers list.');
    }
  };

  const deleteUser = async (id) => {
    if (!window.confirm("Are you sure you want to delete this user?")) return;
    try {
      await axios.delete(`/api/admin/users/${id}`);
      setSuccess('User deleted.');
      fetchUsersList();
    } catch (err) {
      setError('Failed to delete user.');
    }
  };

  const deleteDriver = async (id) => {
    if (!window.confirm("Are you sure you want to delete this driver?")) return;
    try {
      await axios.delete(`/api/admin/drivers/${id}`);
      setSuccess('Driver deleted.');
      fetchDriversList();
    } catch (err) {
      setError('Failed to delete driver.');
    }
  };

  const fetchVehiclesList = async () => {
    try {
      const res = await axios.get('/api/vehicles');
      setVehicles(res.data);
    } catch (err) {
      setError('Failed to fetch vehicles list.');
    }
  };

  const createVehicle = async (e) => {
    e.preventDefault();
    clearAlerts();
    try {
      await axios.post('/api/vehicles', {
        licensePlate: vLicense,
        model: vModel,
        color: vColor,
        type: vType
      });
      setSuccess('Vehicle created successfully!');
      setVLicense('');
      setVModel('');
      setVColor('');
      fetchVehiclesList();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create vehicle.');
    }
  };

  const assignVehicleToDriver = async (e) => {
    e.preventDefault();
    clearAlerts();
    try {
      await axios.post(`/api/vehicles/assign?vehicleId=${assignVehId}&driverId=${assignDrvId}`);
      setSuccess('Vehicle assigned to driver successfully!');
      setAssignVehId('');
      setAssignDrvId('');
      fetchVehiclesList();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to assign vehicle.');
    }
  };

  const fetchAllRidesAdmin = async () => {
    try {
      const res = await axios.get('/api/rides');
      setRides(res.data);
    } catch (err) {
      setError('Failed to fetch system rides.');
    }
  };

  // React view hook triggers
  useEffect(() => {
    if (!token) return;
    if (activeTab === 'passenger-history') fetchPassengerHistory();
    if (activeTab === 'driver-console') {
      fetchDriverProfile();
      fetchDriverAssignedRides();
    }
    if (activeTab === 'admin-stats') fetchAdminStats();
    if (activeTab === 'admin-accounts') {
      fetchUsersList();
      fetchDriversList();
    }
    if (activeTab === 'admin-vehicles') {
      fetchVehiclesList();
      fetchDriversList();
    }
    if (activeTab === 'admin-activity') fetchAllRidesAdmin();
  }, [activeTab]);


  // ----------------------------------------------------
  // JSX Template Rendering
  // ----------------------------------------------------

  // 1. Auth Page View
  if (!token) {
    return (
      <div className="auth-wrapper">
        <div className="glass-card">
          <div className="auth-header">
            <div className="logo-container" style={{ justifyContent: 'center', marginBottom: '1rem' }}>
              <Car className="logo-icon" size={32} />
              <span>CabGo</span>
            </div>
            <h2 className="auth-title">{isLogin ? 'Welcome Back' : 'Get Started'}</h2>
            <p className="auth-subtitle">Ride booking and scheduling platform</p>
          </div>

          {error && <div className="alert alert-error">{error}</div>}
          {success && <div className="alert alert-success">{success}</div>}

          {!isLogin && (
            <div className="auth-tabs">
              <div className={`auth-tab ${authRole === 'user' ? 'active' : ''}`} onClick={() => setAuthRole('user')}>
                Passenger
              </div>
              <div className={`auth-tab ${authRole === 'driver' ? 'active' : ''}`} onClick={() => setAuthRole('driver')}>
                Driver
              </div>
            </div>
          )}

          <form onSubmit={isLogin ? handleLogin : handleRegister}>
            {!isLogin && (
              <>
                <div className="form-group">
                  <label className="form-label">Full Name</label>
                  <div className="input-wrapper">
                    <UserIcon className="input-icon" size={16} />
                    <input className="form-control" type="text" placeholder="John Doe" required value={name} onChange={e => setName(e.target.value)} />
                  </div>
                </div>
                <div className="form-group">
                  <label className="form-label">Phone Number</label>
                  <div className="input-wrapper">
                    <UserIcon className="input-icon" size={16} />
                    <input className="form-control" type="text" placeholder="1234567890" required value={phone} onChange={e => setPhone(e.target.value)} />
                  </div>
                </div>
                {authRole === 'driver' && (
                  <div className="form-group">
                    <label className="form-label">Driving License Number</label>
                    <div className="input-wrapper">
                      <Shield className="input-icon" size={16} />
                      <input className="form-control" type="text" placeholder="DL-1234567" required value={licenseNumber} onChange={e => setLicenseNumber(e.target.value)} />
                    </div>
                  </div>
                )}
              </>
            )}

            <div className="form-group">
              <label className="form-label">Email Address</label>
              <div className="input-wrapper">
                <UserIcon className="input-icon" size={16} />
                <input className="form-control" type="email" placeholder="email@cabgo.com" required value={email} onChange={e => setEmail(e.target.value)} />
              </div>
            </div>

            <div className="form-group">
              <label className="form-label">Password</label>
              <div className="input-wrapper">
                <Shield className="input-icon" size={16} />
                <input className="form-control" type="password" placeholder="••••••••" required value={password} onChange={e => setPassword(e.target.value)} />
              </div>
            </div>

            <button className="btn btn-primary" style={{ width: '100%', marginTop: '1.5rem' }} type="submit">
              {isLogin ? 'Login Securely' : 'Complete Registration'}
            </button>
          </form>

          <div className="auth-switch">
            {isLogin ? (
              <p>Don't have an account? <span onClick={() => { setIsLogin(false); clearAlerts(); }}>Sign up here</span></p>
            ) : (
              <p>Already have an account? <span onClick={() => { setIsLogin(true); clearAlerts(); }}>Sign in here</span></p>
            )}
          </div>
        </div>
      </div>
    );
  }

  // 2. Logged In Panel Dashboard Layout
  return (
    <div className="app-container">
      {/* Header */}
      <header className="navbar">
        <div className="logo-container">
          <Car className="logo-icon" size={28} />
          <span>CabGo</span>
        </div>
        <div className="nav-links">
          <div className="nav-info">
            <span className="role-badge user">{userRole === 'ROLE_ADMIN' ? 'Admin' : userRole === 'ROLE_DRIVER' ? 'Driver' : 'Passenger'}</span>
            <span style={{ fontSize: '0.9rem', color: '#fff' }}>{userEmail}</span>
          </div>
          <button className="btn btn-secondary" onClick={handleLogout}>
            <LogOut size={16} />
            Logout
          </button>
        </div>
      </header>

      {/* Main Grid split */}
      <div className="dashboard-container">
        {/* Sidebar Navigation */}
        <aside className="sidebar">
          {/* Passenger Navigation */}
          {userRole === 'ROLE_USER' && (
            <>
              <div>
                <h3 className="sidebar-title">Bookings</h3>
                <div className="sidebar-menu">
                  <div className={`sidebar-item ${activeTab === 'book-ride' ? 'active' : ''}`} onClick={() => { setActiveTab('book-ride'); clearAlerts(); }}>
                    <Navigation size={18} />
                    Request Cab
                  </div>
                  <div className={`sidebar-item ${activeTab === 'passenger-history' ? 'active' : ''}`} onClick={() => { setActiveTab('passenger-history'); clearAlerts(); }}>
                    <Calendar size={18} />
                    Trip History
                  </div>
                </div>
              </div>
              <div>
                <h3 className="sidebar-title">Account</h3>
                <div className="sidebar-menu">
                  <div className={`sidebar-item ${activeTab === 'edit-profile' ? 'active' : ''}`} onClick={() => { setActiveTab('edit-profile'); clearAlerts(); }}>
                    <Settings size={18} />
                    Edit Profile
                  </div>
                </div>
              </div>
            </>
          )}

          {/* Driver Navigation */}
          {userRole === 'ROLE_DRIVER' && (
            <>
              <div>
                <h3 className="sidebar-title">Driving Console</h3>
                <div className="sidebar-menu">
                  <div className={`sidebar-item ${activeTab === 'driver-console' ? 'active' : ''}`} onClick={() => { setActiveTab('driver-console'); clearAlerts(); }}>
                    <Activity size={18} />
                    Driver Console
                  </div>
                </div>
              </div>
            </>
          )}

          {/* Admin Navigation */}
          {userRole === 'ROLE_ADMIN' && (
            <>
              <div>
                <h3 className="sidebar-title">Administration</h3>
                <div className="sidebar-menu">
                  <div className={`sidebar-item ${activeTab === 'admin-stats' ? 'active' : ''}`} onClick={() => { setActiveTab('admin-stats'); clearAlerts(); }}>
                    <Activity size={18} />
                    Platform Stats
                  </div>
                  <div className={`sidebar-item ${activeTab === 'admin-accounts' ? 'active' : ''}`} onClick={() => { setActiveTab('admin-accounts'); clearAlerts(); }}>
                    <Users size={18} />
                    Manage Users
                  </div>
                  <div className={`sidebar-item ${activeTab === 'admin-vehicles' ? 'active' : ''}`} onClick={() => { setActiveTab('admin-vehicles'); clearAlerts(); }}>
                    <Car size={18} />
                    Vehicles Catalog
                  </div>
                  <div className={`sidebar-item ${activeTab === 'admin-activity' ? 'active' : ''}`} onClick={() => { setActiveTab('admin-activity'); clearAlerts(); }}>
                    <Calendar size={18} />
                    System Rides
                  </div>
                </div>
              </div>
            </>
          )}
        </aside>

        {/* Dashboard Main Workspace */}
        <main className="main-content">
          {error && <div className="alert alert-error">{error}</div>}
          {success && <div className="alert alert-success">{success}</div>}

          {/* PASSENGER: BOOK RIDE TAB */}
          {userRole === 'ROLE_USER' && activeTab === 'book-ride' && (
            <div className="grid-2col">
              {/* Left pane: request */}
              <div className="glass-card" style={{ maxWidth: '100%' }}>
                <h3 className="card-title">
                  <Navigation size={20} color="#6366f1" />
                  New Booking Request
                </h3>
                
                <div style={{ marginBottom: '1.5rem' }}>
                  <label className="form-label">Select Source Location (Mock)</label>
                  <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap', marginBottom: '0.75rem' }}>
                    {MOCK_LOCATIONS.map((loc, idx) => (
                      <button key={idx} type="button" className={`btn ${sourceLoc.name === loc.name ? 'btn-primary' : 'btn-secondary'}`} onClick={() => setSourceLoc(loc)}>
                        {loc.name}
                      </button>
                    ))}
                  </div>
                  <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>Address: {sourceLoc.addr}</p>
                </div>

                <div style={{ marginBottom: '1.5rem' }}>
                  <label className="form-label">Select Destination Location (Mock)</label>
                  <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap', marginBottom: '0.75rem' }}>
                    {MOCK_LOCATIONS.map((loc, idx) => (
                      <button key={idx} type="button" className={`btn ${destLoc.name === loc.name ? 'btn-primary' : 'btn-secondary'}`} onClick={() => setDestLoc(loc)}>
                        {loc.name}
                      </button>
                    ))}
                  </div>
                  <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>Address: {destLoc.addr}</p>
                </div>

                <button className="btn btn-primary" style={{ width: '100%' }} onClick={requestRide} disabled={sourceLoc.name === destLoc.name}>
                  Calculate Fare & Request Cab
                </button>
              </div>

              {/* Right pane: simulation console */}
              <div className="glass-card" style={{ maxWidth: '100%' }}>
                <h3 className="card-title">
                  <Activity size={20} color="#f43f5e" />
                  Active Ride Progress Simulator
                </h3>

                {!currentRide ? (
                  <div style={{ textAlign: 'center', padding: '3rem 1rem', color: 'var(--text-secondary)' }}>
                    <Navigation size={48} style={{ opacity: 0.3, marginBottom: '1rem' }} />
                    <p>No active booking requests. Configure a trip on the left to start.</p>
                  </div>
                ) : (
                  <div className="ride-console">
                    <div className="ride-status-banner">
                      <span className="pulse-circle"></span>
                      <strong>Status: {currentRide.status}</strong>
                    </div>

                    <div className="ride-details-list">
                      <div className="detail-row">
                        <span className="detail-label">From:</span>
                        <span className="detail-value">{currentRide.sourceAddress}</span>
                      </div>
                      <div className="detail-row">
                        <span className="detail-label">To:</span>
                        <span className="detail-value">{currentRide.destinationAddress}</span>
                      </div>
                      <div className="detail-row">
                        <span className="detail-label">Distance:</span>
                        <span className="detail-value">{currentRide.distanceKm} km</span>
                      </div>
                      <div className="detail-row">
                        <span className="detail-label">Estimated Fare:</span>
                        <span className="detail-value">${currentRide.fare}</span>
                      </div>
                      {currentRide.driver && (
                        <div className="detail-row">
                          <span className="detail-label">Matched Driver:</span>
                          <span className="detail-value">{currentRide.driver.user.name} ({currentRide.driver.licenseNumber})</span>
                        </div>
                      )}
                    </div>

                    {/* Simulation Triggers based on status */}
                    {currentRide.status === 'REQUESTED' && (
                      <button className="btn btn-primary" onClick={searchAndMatchDriver}>
                        Find & Match Available Driver
                      </button>
                    )}

                    {currentRide.status === 'ASSIGNED' && (
                      <div style={{ textAlign: 'center', padding: '1rem', background: 'rgba(255,255,255,0.02)', borderRadius: '8px' }}>
                        <p style={{ marginBottom: '0.75rem', fontSize: '0.9rem' }}>Awaiting driver to accept booking...</p>
                        <p style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>Please head to "Driver Console" (log in as driver@cabgo.com) to accept/reject this trip.</p>
                      </div>
                    )}

                    {currentRide.status === 'COMPLETED' && currentRide.payment && currentRide.payment.status === 'PENDING' && (
                      <div className="glass-card" style={{ background: 'rgba(0,0,0,0.2)', padding: '1.25rem', marginTop: '1rem' }}>
                        <h4 className="card-title" style={{ fontSize: '1rem', marginBottom: '0.75rem' }}>
                          <DollarSign size={16} color="#10b981" />
                          Ride Fare Due: ${currentRide.fare}
                        </h4>
                        <div style={{ display: 'flex', gap: '0.5rem' }}>
                          <button className="btn btn-primary" style={{ flex: 1 }} onClick={() => simulatePayment('CARD')}>Pay with Card</button>
                          <button className="btn btn-secondary" style={{ flex: 1 }} onClick={() => simulatePayment('CASH')}>Pay with Cash</button>
                        </div>
                      </div>
                    )}

                    {currentRide.status === 'COMPLETED' && (!currentRide.payment || currentRide.payment.status === 'COMPLETED') && !currentRide.review && (
                      <form onSubmit={submitRideReview} className="glass-card" style={{ background: 'rgba(0,0,0,0.2)', padding: '1.25rem', marginTop: '1rem' }}>
                        <h4 className="card-title" style={{ fontSize: '1rem', marginBottom: '0.75rem' }}>
                          <Star size={16} color="#f59e0b" />
                          Rate and Review Driver
                        </h4>
                        <div className="rating-selector">
                          {[1, 2, 3, 4, 5].map(star => (
                            <Star key={star} size={24} className={`star ${star <= reviewRating ? 'active' : ''}`} onClick={() => setReviewRating(star)} />
                          ))}
                        </div>
                        <div className="form-group" style={{ margin: '0.75rem 0' }}>
                          <input className="form-control" style={{ paddingLeft: '1rem' }} type="text" placeholder="Write feedback comments..." value={reviewComment} onChange={e => setReviewComment(e.target.value)} required />
                        </div>
                        <button className="btn btn-primary" style={{ width: '100%' }} type="submit">Submit Feedback</button>
                      </form>
                    )}

                    {currentRide.status !== 'COMPLETED' && currentRide.status !== 'CANCELLED' && (
                      <button className="btn btn-accent" onClick={cancelCurrentRide}>
                        Cancel Ride Request
                      </button>
                    )}
                  </div>
                )}
              </div>
            </div>
          )}

          {/* PASSENGER: HISTORY TAB */}
          {userRole === 'ROLE_USER' && activeTab === 'passenger-history' && (
            <div className="glass-card" style={{ maxWidth: '100%' }}>
              <div className="section-header">
                <h2 className="section-title">Your Ride History</h2>
              </div>
              <div className="table-container">
                <table className="custom-table">
                  <thead>
                    <tr>
                      <th>ID</th>
                      <th>Driver</th>
                      <th>From</th>
                      <th>To</th>
                      <th>Fare</th>
                      <th>Status</th>
                      <th>Payment</th>
                    </tr>
                  </thead>
                  <tbody>
                    {rides.length === 0 ? (
                      <tr>
                        <td colSpan="7" style={{ textAlign: 'center', padding: '2rem' }}>No trips registered yet.</td>
                      </tr>
                    ) : (
                      rides.map(r => (
                        <tr key={r.id}>
                          <td>#{r.id}</td>
                          <td>{r.driver ? r.driver.user.name : 'Unassigned'}</td>
                          <td>{r.sourceAddress}</td>
                          <td>{r.destinationAddress}</td>
                          <td>${r.fare}</td>
                          <td>
                            <span className={`status-indicator ${r.status === 'COMPLETED' ? 'success' : r.status === 'CANCELLED' ? 'danger' : 'info'}`}>
                              {r.status}
                            </span>
                          </td>
                          <td>
                            {r.payment ? (
                              <span className={`status-indicator ${r.payment.status === 'COMPLETED' ? 'success' : 'warning'}`}>
                                {r.payment.status} ({r.payment.paymentMethod || 'N/A'})
                              </span>
                            ) : 'N/A'}
                          </td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {/* PASSENGER: EDIT PROFILE TAB */}
          {userRole === 'ROLE_USER' && activeTab === 'edit-profile' && profile && (
            <div className="glass-card" style={{ margin: '0 auto' }}>
              <h3 className="card-title">
                <Settings size={20} color="#6366f1" />
                Update Profile Settings
              </h3>
              <form onSubmit={updateProfile}>
                <div className="form-group">
                  <label className="form-label">Full Name</label>
                  <input className="form-control" style={{ paddingLeft: '1rem' }} type="text" value={profile.name} onChange={e => setProfile({ ...profile, name: e.target.value })} required />
                </div>
                <div className="form-group">
                  <label className="form-label">Phone Number</label>
                  <input className="form-control" style={{ paddingLeft: '1rem' }} type="text" value={profile.phone} onChange={e => setProfile({ ...profile, phone: e.target.value })} required />
                </div>
                <button className="btn btn-primary" style={{ width: '100%', marginTop: '1rem' }} type="submit">
                  Save Settings
                </button>
              </form>
            </div>
          )}

          {/* DRIVER: DRIVER CONSOLE TAB */}
          {userRole === 'ROLE_DRIVER' && activeTab === 'driver-console' && profile && (
            <div className="grid-2col">
              {/* Left pane: profile status location */}
              <div className="glass-card" style={{ maxWidth: '100%' }}>
                <h3 className="card-title">
                  <UserIcon size={20} color="#10b981" />
                  Availability & GPS Location Sim
                </h3>

                <div style={{ marginBottom: '1.5rem' }}>
                  <label className="form-label">Availabilty Status</label>
                  <div style={{ display: 'flex', gap: '0.5rem' }}>
                    {['AVAILABLE', 'BUSY', 'OFFLINE'].map(st => (
                      <button key={st} className={`btn ${driverStatus === st ? 'btn-primary' : 'btn-secondary'}`} style={{ flex: 1 }} onClick={() => updateDriverAvailability(st)}>
                        {st}
                      </button>
                    ))}
                  </div>
                </div>

                <div style={{ borderTop: '1px solid rgba(255,255,255,0.05)', paddingTop: '1.5rem' }}>
                  <h4 className="card-title" style={{ fontSize: '1rem' }}>
                    <MapPin size={16} color="#6366f1" />
                    Simulate Coordinates
                  </h4>
                  <div style={{ display: 'flex', gap: '1rem', marginBottom: '1rem' }}>
                    <div style={{ flex: 1 }}>
                      <label className="form-label">Latitude</label>
                      <input className="form-control" style={{ paddingLeft: '1rem' }} type="number" step="0.0001" value={driverLat} onChange={e => setDriverLat(parseFloat(e.target.value))} />
                    </div>
                    <div style={{ flex: 1 }}>
                      <label className="form-label">Longitude</label>
                      <input className="form-control" style={{ paddingLeft: '1rem' }} type="number" step="0.0001" value={driverLng} onChange={e => setDriverLng(parseFloat(e.target.value))} />
                    </div>
                  </div>
                  
                  {/* Preset Locations */}
                  <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap', marginBottom: '1rem' }}>
                    {MOCK_LOCATIONS.map((loc, idx) => (
                      <button key={idx} type="button" className="btn btn-secondary" style={{ fontSize: '0.8rem', padding: '0.4rem 0.8rem' }} onClick={() => { setDriverLat(loc.lat); setDriverLng(loc.lng); }}>
                        {loc.name}
                      </button>
                    ))}
                  </div>

                  <button className="btn btn-primary" style={{ width: '100%' }} onClick={simulateCoordinates}>
                    Sync GPS coordinates
                  </button>
                </div>

                <div style={{ borderTop: '1px solid rgba(255,255,255,0.05)', paddingTop: '1.5rem', marginTop: '1.5rem' }}>
                  <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem' }}>
                    Driving License: <strong>{profile.licenseNumber}</strong>
                  </p>
                  <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', marginTop: '0.25rem' }}>
                    Average Rating: <span className="star-rating-display"><Star size={14} fill="#f59e0b" /> {profile.rating} / 5</span>
                  </p>
                  <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', marginTop: '0.25rem' }}>
                    Linked Vehicle: <strong>{profile.vehicle ? `${profile.vehicle.color} ${profile.vehicle.model} (${profile.vehicle.licensePlate})` : 'No vehicle linked! Admin must link a vehicle.'}</strong>
                  </p>
                </div>
              </div>

              {/* Right pane: assigned rides list */}
              <div className="glass-card" style={{ maxWidth: '100%' }}>
                <h3 className="card-title">
                  <Activity size={20} color="#f59e0b" />
                  Assigned Jobs Schedule
                </h3>

                <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
                  {rides.filter(r => r.status !== 'CANCELLED' && r.status !== 'COMPLETED').length === 0 ? (
                    <div style={{ textAlign: 'center', padding: '3rem 1rem', color: 'var(--text-secondary)' }}>
                      <CheckCircle size={48} style={{ opacity: 0.3, marginBottom: '1rem' }} />
                      <p>All clean! No active or pending assigned rides.</p>
                    </div>
                  ) : (
                    rides.filter(r => r.status !== 'CANCELLED' && r.status !== 'COMPLETED').map(ride => (
                      <div key={ride.id} className="glass-card" style={{ background: 'rgba(0,0,0,0.15)', padding: '1.25rem', borderLeft: '3px solid var(--primary-color)' }}>
                        <div className="ride-status-banner" style={{ background: 'rgba(255,255,255,0.03)', border: 'none', padding: '0.5rem', marginBottom: '0.75rem' }}>
                          Status: <strong>{ride.status}</strong>
                        </div>
                        <p style={{ fontSize: '0.9rem', marginBottom: '0.25rem' }}>Passenger: <strong>{ride.passenger.name}</strong></p>
                        <p style={{ fontSize: '0.9rem', color: 'var(--text-secondary)', marginBottom: '0.25rem' }}>From: {ride.sourceAddress}</p>
                        <p style={{ fontSize: '0.9rem', color: 'var(--text-secondary)', marginBottom: '0.75rem' }}>To: {ride.destinationAddress}</p>
                        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                          <span style={{ fontWeight: '600', color: 'var(--success-color)' }}>Fare: ${ride.fare}</span>
                          <span style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>Dist: {ride.distanceKm} km</span>
                        </div>

                        {/* Driver Actions */}
                        <div style={{ display: 'flex', gap: '0.5rem', marginTop: '1rem' }}>
                          {ride.status === 'ASSIGNED' && (
                            <>
                              <button className="btn btn-primary" style={{ flex: 1 }} onClick={() => acceptRide(ride.id)}>Accept</button>
                              <button className="btn btn-accent" style={{ flex: 1 }} onClick={() => rejectRide(ride.id)}>Reject</button>
                            </>
                          )}
                          {ride.status === 'ACCEPTED' && (
                            <button className="btn btn-primary" style={{ width: '100%' }} onClick={() => startRide(ride.id)}>Start Ride</button>
                          )}
                          {ride.status === 'STARTED' && (
                            <button className="btn btn-accent" style={{ width: '100%' }} onClick={() => completeRide(ride.id)}>Complete Ride</button>
                          )}
                        </div>
                      </div>
                    ))
                  )}
                </div>
              </div>
            </div>
          )}

          {/* ADMIN: PLATFORM STATS */}
          {userRole === 'ROLE_ADMIN' && activeTab === 'admin-stats' && stats && (
            <div>
              <div className="section-header">
                <h2 className="section-title">Analytics Dashboard</h2>
                <p style={{ color: 'var(--text-secondary)' }}>System statistics and revenue monitors</p>
              </div>

              <div className="stats-grid">
                <div className="stat-card">
                  <div className="stat-icon">
                    <Users size={24} />
                  </div>
                  <div>
                    <div className="stat-label">Total Users</div>
                    <div className="stat-value">{stats.totalUsers}</div>
                  </div>
                </div>
                <div className="stat-card">
                  <div className="stat-icon green">
                    <Car size={24} />
                  </div>
                  <div>
                    <div className="stat-label">Total Drivers</div>
                    <div className="stat-value">{stats.totalDrivers}</div>
                  </div>
                </div>
                <div className="stat-card">
                  <div className="stat-icon amber">
                    <Car size={24} />
                  </div>
                  <div>
                    <div className="stat-label">Available Drivers</div>
                    <div className="stat-value">{stats.totalAvailableDrivers}</div>
                  </div>
                </div>
                <div className="stat-card">
                  <div className="stat-icon rose">
                    <DollarSign size={24} />
                  </div>
                  <div>
                    <div className="stat-label">Total Revenue</div>
                    <div className="stat-value">${stats.totalRevenue}</div>
                  </div>
                </div>
              </div>

              <div className="stats-grid">
                <div className="stat-card">
                  <div className="stat-icon">
                    <Activity size={24} />
                  </div>
                  <div>
                    <div className="stat-label">Total Rides Requests</div>
                    <div className="stat-value">{stats.totalRides}</div>
                  </div>
                </div>
                <div className="stat-card">
                  <div className="stat-icon green">
                    <CheckCircle size={24} />
                  </div>
                  <div>
                    <div className="stat-label">Completed Rides</div>
                    <div className="stat-value">{stats.totalCompletedRides}</div>
                  </div>
                </div>
              </div>
            </div>
          )}

          {/* ADMIN: MANAGE USERS */}
          {userRole === 'ROLE_ADMIN' && activeTab === 'admin-accounts' && (
            <div className="grid-2col">
              {/* Passengers Table */}
              <div className="glass-card" style={{ maxWidth: '100%' }}>
                <h3 className="card-title">Passengers List</h3>
                <div className="table-container">
                  <table className="custom-table">
                    <thead>
                      <tr>
                        <th>ID</th>
                        <th>Name</th>
                        <th>Email</th>
                        <th>Action</th>
                      </tr>
                    </thead>
                    <tbody>
                      {usersList.filter(u => !u.roles.includes('ROLE_DRIVER') && !u.roles.includes('ROLE_ADMIN')).map(passenger => (
                        <tr key={passenger.id}>
                          <td>#{passenger.id}</td>
                          <td>{passenger.name}</td>
                          <td>{passenger.email}</td>
                          <td>
                            <button className="btn btn-accent" style={{ padding: '0.3rem 0.6rem', fontSize: '0.8rem' }} onClick={() => deleteUser(passenger.id)}>Delete</button>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>

              {/* Drivers Table */}
              <div className="glass-card" style={{ maxWidth: '100%' }}>
                <h3 className="card-title">Drivers List</h3>
                <div className="table-container">
                  <table className="custom-table">
                    <thead>
                      <tr>
                        <th>ID</th>
                        <th>Name</th>
                        <th>License</th>
                        <th>Status</th>
                        <th>Action</th>
                      </tr>
                    </thead>
                    <tbody>
                      {driversList.map(drv => (
                        <tr key={drv.id}>
                          <td>#{drv.id}</td>
                          <td>{drv.user.name}</td>
                          <td>{drv.licenseNumber}</td>
                          <td>
                            <span className={`status-indicator ${drv.status === 'AVAILABLE' ? 'success' : drv.status === 'BUSY' ? 'warning' : 'danger'}`}>
                              {drv.status}
                            </span>
                          </td>
                          <td>
                            <button className="btn btn-accent" style={{ padding: '0.3rem 0.6rem', fontSize: '0.8rem' }} onClick={() => deleteDriver(drv.id)}>Delete</button>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
          )}

          {/* ADMIN: VEHICLES CATALOG */}
          {userRole === 'ROLE_ADMIN' && activeTab === 'admin-vehicles' && (
            <div className="grid-2col">
              {/* Left Column: List and Link */}
              <div style={{ display: 'flex', flexDirection: 'column', gap: '2rem' }}>
                {/* Add Vehicle Form */}
                <div className="glass-card" style={{ maxWidth: '100%' }}>
                  <h3 className="card-title">Add New Cab</h3>
                  <form onSubmit={createVehicle}>
                    <div className="form-group">
                      <label className="form-label">License Plate</label>
                      <input className="form-control" style={{ paddingLeft: '1rem' }} type="text" placeholder="SF-CAB-123" value={vLicense} onChange={e => setVLicense(e.target.value)} required />
                    </div>
                    <div className="form-group">
                      <label className="form-label">Model Name</label>
                      <input className="form-control" style={{ paddingLeft: '1rem' }} type="text" placeholder="Toyota Prius" value={vModel} onChange={e => setVModel(e.target.value)} required />
                    </div>
                    <div className="form-group">
                      <label className="form-label">Vehicle Color</label>
                      <input className="form-control" style={{ paddingLeft: '1rem' }} type="text" placeholder="Silver Metallic" value={vColor} onChange={e => setVColor(e.target.value)} required />
                    </div>
                    <div className="form-group">
                      <label className="form-label">Vehicle Type</label>
                      <select className="form-control" style={{ paddingLeft: '1rem' }} value={vType} onChange={e => setVType(e.target.value)}>
                        <option value="SEDAN">SEDAN</option>
                        <option value="SUV">SUV</option>
                        <option value="HATCHBACK">HATCHBACK</option>
                      </select>
                    </div>
                    <button className="btn btn-primary" style={{ width: '100%', marginTop: '1rem' }} type="submit">Create Vehicle</button>
                  </form>
                </div>

                {/* Link Vehicle to Driver Form */}
                <div className="glass-card" style={{ maxWidth: '100%' }}>
                  <h3 className="card-title">Assign Cab to Driver</h3>
                  <form onSubmit={assignVehicleToDriver}>
                    <div className="form-group">
                      <label className="form-label">Select Vehicle</label>
                      <select className="form-control" style={{ paddingLeft: '1rem' }} value={assignVehId} onChange={e => setAssignVehId(e.target.value)} required>
                        <option value="">-- Choose Vehicle --</option>
                        {vehicles.map(v => (
                          <option key={v.id} value={v.id}>{v.licensePlate} - {v.model}</option>
                        ))}
                      </select>
                    </div>
                    <div className="form-group">
                      <label className="form-label">Select Driver</label>
                      <select className="form-control" style={{ paddingLeft: '1rem' }} value={assignDrvId} onChange={e => setAssignDrvId(e.target.value)} required>
                        <option value="">-- Choose Driver --</option>
                        {driversList.map(d => (
                          <option key={d.id} value={d.id}>{d.user.name} ({d.licenseNumber})</option>
                        ))}
                      </select>
                    </div>
                    <button className="btn btn-primary" style={{ width: '100%', marginTop: '1rem' }} type="submit">Assign Cab</button>
                  </form>
                </div>
              </div>

              {/* Right Column: Vehicles List Table */}
              <div className="glass-card" style={{ maxWidth: '100%' }}>
                <h3 className="card-title">Vehicles Catalog</h3>
                <div className="table-container">
                  <table className="custom-table">
                    <thead>
                      <tr>
                        <th>ID</th>
                        <th>Plate</th>
                        <th>Model</th>
                        <th>Color</th>
                        <th>Type</th>
                      </tr>
                    </thead>
                    <tbody>
                      {vehicles.length === 0 ? (
                        <tr>
                          <td colSpan="5" style={{ textAlign: 'center', padding: '2rem' }}>No cabs added to catalog yet.</td>
                        </tr>
                      ) : (
                        vehicles.map(v => (
                          <tr key={v.id}>
                            <td>#{v.id}</td>
                            <td>{v.licensePlate}</td>
                            <td>{v.model}</td>
                            <td>{v.color}</td>
                            <td>{v.type}</td>
                          </tr>
                        ))
                      )}
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
          )}

          {/* ADMIN: RIDE HISTORY ACTIVITY */}
          {userRole === 'ROLE_ADMIN' && activeTab === 'admin-activity' && (
            <div className="glass-card" style={{ maxWidth: '100%' }}>
              <div className="section-header">
                <h2 className="section-title">System Activity Log</h2>
                <p style={{ color: 'var(--text-secondary)' }}>Tracking all cab bookings and matching statuses</p>
              </div>
              <div className="table-container">
                <table className="custom-table">
                  <thead>
                    <tr>
                      <th>ID</th>
                      <th>Rider</th>
                      <th>Driver</th>
                      <th>From Address</th>
                      <th>To Address</th>
                      <th>Fare</th>
                      <th>Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    {rides.length === 0 ? (
                      <tr>
                        <td colSpan="7" style={{ textAlign: 'center', padding: '2rem' }}>No rides registered on the system.</td>
                      </tr>
                    ) : (
                      rides.map(r => (
                        <tr key={r.id}>
                          <td>#{r.id}</td>
                          <td>{r.passenger.name}</td>
                          <td>{r.driver ? r.driver.user.name : 'Unassigned'}</td>
                          <td>{r.sourceAddress}</td>
                          <td>{r.destinationAddress}</td>
                          <td>${r.fare}</td>
                          <td>
                            <span className={`status-indicator ${r.status === 'COMPLETED' ? 'success' : r.status === 'CANCELLED' ? 'danger' : 'info'}`}>
                              {r.status}
                            </span>
                          </td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          )}
        </main>
      </div>
    </div>
  );
}

export default App;
