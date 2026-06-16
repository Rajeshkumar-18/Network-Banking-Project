import { useEffect, useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { mutualFundApi } from '../services/api';
import type { InvestmentPlan, UserInvestment } from '../types';

export default function MutualFundsSection() {
  const { user } = useAuth();
  const [plans, setPlans] = useState<InvestmentPlan[]>([]);
  const [investments, setInvestments] = useState<UserInvestment[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showApplyForm, setShowApplyForm] = useState(false);
  const [applyLoading, setApplyLoading] = useState(false);
  const [applyError, setApplyError] = useState('');
  const [successMsg, setSuccessMsg] = useState('');
  const [form, setForm] = useState({ planId: '', investedAmount: '' });

  const loadData = async () => {
    if (!user) return;
    const [plansData, invData] = await Promise.all([
      mutualFundApi.getPlans(),
      mutualFundApi.getUserInvestments(user.userId),
    ]);
    setPlans(plansData);
    setInvestments(invData);
    if (plansData.length > 0 && !form.planId) {
      setForm({ planId: String(plansData[0].id), investedAmount: String(plansData[0].minInvestment) });
    }
    return invData;
  };

  useEffect(() => {
    if (!user) return;
    loadData()
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [user]);

  const selectedPlan = plans.find((p) => p.id === Number(form.planId));

  const handlePlanChange = (planId: string) => {
    const plan = plans.find((p) => p.id === Number(planId));
    setForm({
      planId,
      investedAmount: plan ? String(plan.minInvestment) : '',
    });
  };

  const handleApply = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) return;
    setApplyError('');
    setSuccessMsg('');
    setApplyLoading(true);
    try {
      await mutualFundApi.applyForInvestment({
        userId: user.userId,
        planId: Number(form.planId),
        investedAmount: Number(form.investedAmount),
      });
      await loadData();
      setShowApplyForm(false);
      setSuccessMsg('Your mutual fund investment has been created successfully.');
    } catch (err) {
      setApplyError(err instanceof Error ? err.message : 'Application failed');
    } finally {
      setApplyLoading(false);
    }
  };

  if (loading) return <div className="loading">Loading mutual funds...</div>;
  if (error) return <div className="error-msg">{error}</div>;

  return (
    <div className="section">
      <h2>Mutual Fund Investments</h2>

      {successMsg && <div className="success-msg">{successMsg}</div>}

      <h3>Available Investment Plans</h3>
      <div className="plan-grid">
        {plans.map((plan) => (
          <div key={plan.id} className="plan-card">
            <div className="plan-header">
              <h4>{plan.planName}</h4>
              <span className={`risk ${plan.riskLevel.toLowerCase()}`}>{plan.riskLevel}</span>
            </div>
            <p className="plan-category">{plan.category}</p>
            <p className="plan-desc">{plan.description}</p>
            <div className="plan-stats">
              <div>
                <small>Min Investment</small>
                <p>₹{Number(plan.minInvestment).toLocaleString('en-IN')}</p>
              </div>
              <div>
                <small>Expected Return</small>
                <p>{plan.expectedReturn}% p.a.</p>
              </div>
            </div>
          </div>
        ))}
      </div>

      <h3>Your Investments</h3>
      {investments.length === 0 ? (
        <div className="empty-state">
          <p>You haven't invested in any mutual funds yet.</p>
          {!showApplyForm ? (
            <button type="button" className="btn btn-primary" onClick={() => setShowApplyForm(true)}>
              Start New Investment
            </button>
          ) : (
            <form className="apply-form" onSubmit={handleApply}>
              <h3>Apply for Mutual Fund Investment</h3>
              {applyError && <div className="error-msg">{applyError}</div>}
              <div className="form-group">
                <label>Investment Plan</label>
                <select
                  value={form.planId}
                  onChange={(e) => handlePlanChange(e.target.value)}
                  required
                >
                  {plans.map((plan) => (
                    <option key={plan.id} value={plan.id}>{plan.planName}</option>
                  ))}
                </select>
              </div>
              <div className="form-group">
                <label>Investment Amount (₹)</label>
                <input
                  type="number"
                  min={selectedPlan?.minInvestment || 1000}
                  step="500"
                  value={form.investedAmount}
                  onChange={(e) => setForm({ ...form, investedAmount: e.target.value })}
                  required
                />
                {selectedPlan && (
                  <small className="form-hint">
                    Minimum investment: ₹{Number(selectedPlan.minInvestment).toLocaleString('en-IN')}
                  </small>
                )}
              </div>
              <div className="apply-form-actions">
                <button type="submit" className="btn btn-primary" disabled={applyLoading}>
                  {applyLoading ? 'Submitting...' : 'Submit Investment'}
                </button>
                <button type="button" className="btn btn-secondary" onClick={() => setShowApplyForm(false)}>
                  Cancel
                </button>
              </div>
            </form>
          )}
        </div>
      ) : (
        <div className="table-wrapper">
          <table>
            <thead>
              <tr>
                <th>Plan</th>
                <th>Invested</th>
                <th>Current Value</th>
                <th>Gain/Loss</th>
                <th>Date</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {investments.map((inv) => {
                const gain = Number(inv.currentValue) - Number(inv.investedAmount);
                return (
                  <tr key={inv.id}>
                    <td>{inv.planName}</td>
                    <td>₹{Number(inv.investedAmount).toLocaleString('en-IN')}</td>
                    <td>₹{Number(inv.currentValue).toLocaleString('en-IN')}</td>
                    <td className={gain >= 0 ? 'positive' : 'negative'}>
                      {gain >= 0 ? '+' : ''}₹{gain.toLocaleString('en-IN')}
                    </td>
                    <td>{inv.investmentDate}</td>
                    <td><span className="status active">{inv.status}</span></td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
