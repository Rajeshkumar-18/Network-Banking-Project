import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <nav className="navbar">
      <div className="navbar-brand">
        <span className="logo">NB</span>
        <span>Network Banking</span>
      </div>
      {user && (
        <div className="navbar-right">
          <span className="user-greeting">Welcome, {user.fullName}</span>
          <button type="button" className="btn btn-outline" onClick={handleLogout}>
            Logout
          </button>
        </div>
      )}
      {!user && (
        <div className="navbar-right">
          <Link to="/login" className="nav-link">Login</Link>
          <Link to="/register" className="btn btn-primary">Register</Link>
        </div>
      )}
    </nav>
  );
}
