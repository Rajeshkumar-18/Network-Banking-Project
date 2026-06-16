import { useEffect, useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { insuranceApi } from '../services/api';
import type { InsurancePolicy } from '../types';

const POLICY_NAMES: Record<string, string[]> = {
  HEALTH: ['NB Family Health Shield', 'NB Individual Health Plan', 'NB Senior Care Health'],
  TERM: ['NB Life Secure Term Plan', 'NB Smart Term Cover', 'NB Income Protection Plan'],
};

export default function InsuranceSection() {
  const { user } = useAuth();
  const [policies, setPolicies] = useState<InsurancePolicy[]>([]);
  const [filter, setFilter] = useState<'ALL' | 'HEALTH' | 'TERM'>('ALL');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showApplyForm, setShowApplyForm] = useState(false);
  const [applyLoading, setApplyLoading] = useState(false);
  const [applyError, setApplyError] = useState('');
  const [successMsg, setSuccessMsg] = useState('');
  const [form, setForm] = useState({
    policyType: 'HEALTH',
    policyName: POLICY_NAMES.HEALTH[0],
    coverageAmount: '500000',
    premiumFrequency: 'YEARLY',
  });

  const loadPolicies = async () => {
    if (!user) return;
    const data = await insuranceApi.getUserPolicies(user.userId);
    setPolicies(data);
    return data;
  };

  useEffect(() => {
    if (!user) return;
    loadPolicies()
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [user]);

  const filtered = filter === 'ALL' ? policies : policies.filter((p) => p.policyType === filter);

  const handlePolicyTypeChange = (policyType: string) => {
    const names = POLICY_NAMES[policyType] || [];
    setForm({ ...form, policyType, policyName: names[0] || '' });
  };

  const handleApply = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) return;
    setApplyError('');
    setSuccessMsg('');
    setApplyLoading(true);
    try {
      await insuranceApi.applyForPolicy({
        userId: user.userId,
        policyType: form.policyType,
        policyName: form.policyName,
        coverageAmount: Number(form.coverageAmount),
        premiumFrequency: form.premiumFrequency,
      });
      await loadPolicies();
      setShowApplyForm(false);
      setSuccessMsg('Your insurance policy has been activated successfully.');
    } catch (err) {
      setApplyError(err instanceof Error ? err.message : 'Application failed');
    } finally {
      setApplyLoading(false);
    }
  };

  if (loading) return <div className="loading">Loading policies...</div>;
  if (error) return <div className="error-msg">{error}</div>;

  return (
    <div className="section">
      <h2>Insurance Policies</h2>

      {successMsg && <div className="success-msg">{successMsg}</div>}

      <div className="filter-tabs">
        {(['ALL', 'HEALTH', 'TERM'] as const).map((type) => (
          <button
            key={type}
            type="button"
            className={filter === type ? 'tab active' : 'tab'}
            onClick={() => setFilter(type)}
          >
            {type === 'ALL' ? 'All Policies' : type === 'HEALTH' ? 'Health Policies' : 'Term Policies'}
          </button>
        ))}
      </div>

      {policies.length === 0 ? (
        <div className="empty-state">
          <p>You don't have any insurance policies yet.</p>
          {!showApplyForm ? (
            <button type="button" className="btn btn-primary" onClick={() => setShowApplyForm(true)}>
              Apply for New Policy
            </button>
          ) : (
            <form className="apply-form" onSubmit={handleApply}>
              <h3>Apply for Insurance</h3>
              {applyError && <div className="error-msg">{applyError}</div>}
              <div className="form-group">
                <label>Policy Type</label>
                <select
                  value={form.policyType}
                  onChange={(e) => handlePolicyTypeChange(e.target.value)}
                  required
                >
                  <option value="HEALTH">Health Insurance</option>
                  <option value="TERM">Term Life Insurance</option>
                </select>
              </div>
              <div className="form-group">
                <label>Policy Plan</label>
                <select
                  value={form.policyName}
                  onChange={(e) => setForm({ ...form, policyName: e.target.value })}
                  required
                >
                  {(POLICY_NAMES[form.policyType] || []).map((name) => (
                    <option key={name} value={name}>{name}</option>
                  ))}
                </select>
              </div>
              <div className="form-group">
                <label>Coverage Amount (₹)</label>
                <input
                  type="number"
                  min="100000"
                  step="50000"
                  value={form.coverageAmount}
                  onChange={(e) => setForm({ ...form, coverageAmount: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Premium Frequency</label>
                <select
                  value={form.premiumFrequency}
                  onChange={(e) => setForm({ ...form, premiumFrequency: e.target.value })}
                  required
                >
                  <option value="MONTHLY">Monthly</option>
                  <option value="QUARTERLY">Quarterly</option>
                  <option value="YEARLY">Yearly</option>
                </select>
              </div>
              <div className="apply-form-actions">
                <button type="submit" className="btn btn-primary" disabled={applyLoading}>
                  {applyLoading ? 'Submitting...' : 'Submit Application'}
                </button>
                <button type="button" className="btn btn-secondary" onClick={() => setShowApplyForm(false)}>
                  Cancel
                </button>
              </div>
            </form>
          )}
        </div>
      ) : filtered.length === 0 ? (
        <p className="empty-state">No {filter.toLowerCase()} policies found.</p>
      ) : (
        <div className="policy-grid">
          {filtered.map((policy) => (
            <div key={policy.id} className={`policy-card ${policy.policyType.toLowerCase()}`}>
              <div className="policy-header">
                <span className="policy-type">{policy.policyType}</span>
                <span className={`status ${policy.status.toLowerCase()}`}>{policy.status}</span>
              </div>
              <h4>{policy.policyName}</h4>
              <p className="policy-number">{policy.policyNumber}</p>
              <div className="policy-details">
                <div>
                  <small>Coverage</small>
                  <p>₹{Number(policy.coverageAmount).toLocaleString('en-IN')}</p>
                </div>
                <div>
                  <small>Premium</small>
                  <p>₹{Number(policy.premiumAmount).toLocaleString('en-IN')} / {policy.premiumFrequency}</p>
                </div>
                <div>
                  <small>Valid Until</small>
                  <p>{policy.endDate}</p>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
