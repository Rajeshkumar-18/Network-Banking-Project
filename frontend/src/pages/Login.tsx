import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { authApi } from '../services/api';
export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [mode, setMode] = useState<'password' | 'otp'>('password');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [otpSent, setOtpSent] = useState(false);
  const [devOtp, setDevOtp] = useState('');

  const [form, setForm] = useState({
    emailOrMobile: '',
    password: '',
    mobile: '',
    otp: '',
  });

  const handlePasswordLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const response = await authApi.login({
        emailOrMobile: form.emailOrMobile,
        password: form.password,
      });
      login(response);
      navigate('/dashboard');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Login failed');
    } finally {
      setLoading(false);
    }
  };

  const handleSendOtp = async () => {
    setError('');
    setLoading(true);
    try {
      const response = await authApi.sendOtp(form.mobile);
      setOtpSent(true);
      if (response.token?.startsWith('DEV_OTP:')) {
        setDevOtp(response.token.replace('DEV_OTP:', ''));
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to send OTP');
    } finally {
      setLoading(false);
    }
  };

  const handleOtpLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const response = await authApi.verifyOtp(form.mobile, form.otp);
      login(response);
      navigate('/dashboard');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'OTP verification failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <h1>Welcome Back</h1>
        <p className="subtitle">Sign in to your Network Banking account</p>

        <div className="tab-group">
          <button
            type="button"
            className={mode === 'password' ? 'tab active' : 'tab'}
            onClick={() => { setMode('password'); setError(''); }}
          >
            Password Login
          </button>
          <button
            type="button"
            className={mode === 'otp' ? 'tab active' : 'tab'}
            onClick={() => { setMode('otp'); setError(''); }}
          >
            Mobile OTP
          </button>
        </div>

        {error && <div className="error-msg">{error}</div>}

        {mode === 'password' ? (
          <form onSubmit={handlePasswordLogin}>
            <div className="form-group">
              <label>Email or Mobile</label>
              <input
                type="text"
                value={form.emailOrMobile}
                onChange={(e) => setForm({ ...form, emailOrMobile: e.target.value })}
                placeholder="Enter email or 10-digit mobile"
                required
              />
            </div>
            <div className="form-group">
              <label>Password</label>
              <input
                type="password"
                value={form.password}
                onChange={(e) => setForm({ ...form, password: e.target.value })}
                placeholder="Enter password"
                required
              />
            </div>
            <button type="submit" className="btn btn-primary btn-full" disabled={loading}>
              {loading ? 'Signing in...' : 'Sign In'}
            </button>
          </form>
        ) : (
          <form onSubmit={handleOtpLogin}>
            <div className="form-group">
              <label>Mobile Number</label>
              <input
                type="tel"
                value={form.mobile}
                onChange={(e) => setForm({ ...form, mobile: e.target.value })}
                placeholder="10-digit mobile number"
                pattern="\d{10}"
                required
              />
            </div>
            {!otpSent ? (
              <button type="button" className="btn btn-primary btn-full" onClick={handleSendOtp} disabled={loading}>
                {loading ? 'Sending...' : 'Send OTP'}
              </button>
            ) : (
              <>
                {devOtp && <div className="dev-otp">Demo OTP: <strong>{devOtp}</strong></div>}
                <div className="form-group">
                  <label>Enter OTP</label>
                  <input
                    type="text"
                    value={form.otp}
                    onChange={(e) => setForm({ ...form, otp: e.target.value })}
                    placeholder="6-digit OTP"
                    pattern="\d{6}"
                    required
                  />
                </div>
                <button type="submit" className="btn btn-primary btn-full" disabled={loading}>
                  {loading ? 'Verifying...' : 'Verify & Login'}
                </button>
              </>
            )}
          </form>
        )}

        <p className="auth-footer">
          Don't have an account? <Link to="/register">Register here</Link>
        </p>
      </div>
    </div>
  );
}
