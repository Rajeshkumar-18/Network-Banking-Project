import { useEffect, useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { cardApi } from '../services/api';
import type { Card } from '../types';

export default function CardsSection() {
  const { user } = useAuth();
  const [cards, setCards] = useState<Card[]>([]);
  const [filter, setFilter] = useState<'ALL' | 'CREDIT' | 'DEBIT'>('ALL');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showApplyForm, setShowApplyForm] = useState(false);
  const [applyLoading, setApplyLoading] = useState(false);
  const [applyError, setApplyError] = useState('');
  const [successMsg, setSuccessMsg] = useState('');
  const [form, setForm] = useState({
    cardType: 'DEBIT',
    cardHolderName: '',
    requestedCreditLimit: '50000',
  });

  const loadCards = async () => {
    if (!user) return;
    const data = await cardApi.getUserCards(user.userId);
    setCards(data);
    return data;
  };

  useEffect(() => {
    if (!user) return;
    setForm((prev) => ({ ...prev, cardHolderName: user.fullName }));
    loadCards()
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [user]);

  const filtered = filter === 'ALL' ? cards : cards.filter((c) => c.cardType === filter);

  const handleApply = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) return;
    setApplyError('');
    setSuccessMsg('');
    setApplyLoading(true);
    try {
      const payload: { userId: number; cardType: string; cardHolderName: string; requestedCreditLimit?: number } = {
        userId: user.userId,
        cardType: form.cardType,
        cardHolderName: form.cardHolderName,
      };
      if (form.cardType === 'CREDIT') {
        payload.requestedCreditLimit = Number(form.requestedCreditLimit);
      }
      await cardApi.applyForCard(payload);
      await loadCards();
      setShowApplyForm(false);
      setSuccessMsg(`Your ${form.cardType.toLowerCase()} card application has been approved.`);
    } catch (err) {
      setApplyError(err instanceof Error ? err.message : 'Application failed');
    } finally {
      setApplyLoading(false);
    }
  };

  if (loading) return <div className="loading">Loading cards...</div>;
  if (error) return <div className="error-msg">{error}</div>;

  return (
    <div className="section">
      <h2>Card Details</h2>

      {successMsg && <div className="success-msg">{successMsg}</div>}

      <div className="filter-tabs">
        {(['ALL', 'CREDIT', 'DEBIT'] as const).map((type) => (
          <button
            key={type}
            type="button"
            className={filter === type ? 'tab active' : 'tab'}
            onClick={() => setFilter(type)}
          >
            {type === 'ALL' ? 'All Cards' : `${type} Cards`}
          </button>
        ))}
      </div>

      {cards.length === 0 ? (
        <div className="empty-state">
          <p>You don't have any cards yet.</p>
          {!showApplyForm ? (
            <button type="button" className="btn btn-primary" onClick={() => setShowApplyForm(true)}>
              Apply for New Card
            </button>
          ) : (
            <form className="apply-form" onSubmit={handleApply}>
              <h3>Apply for a New Card</h3>
              {applyError && <div className="error-msg">{applyError}</div>}
              <div className="form-group">
                <label>Card Type</label>
                <select
                  value={form.cardType}
                  onChange={(e) => setForm({ ...form, cardType: e.target.value })}
                  required
                >
                  <option value="DEBIT">Debit Card</option>
                  <option value="CREDIT">Credit Card</option>
                </select>
              </div>
              <div className="form-group">
                <label>Card Holder Name</label>
                <input
                  type="text"
                  value={form.cardHolderName}
                  onChange={(e) => setForm({ ...form, cardHolderName: e.target.value })}
                  required
                />
              </div>
              {form.cardType === 'CREDIT' && (
                <div className="form-group">
                  <label>Requested Credit Limit (₹)</label>
                  <input
                    type="number"
                    min="10000"
                    step="1000"
                    value={form.requestedCreditLimit}
                    onChange={(e) => setForm({ ...form, requestedCreditLimit: e.target.value })}
                    required
                  />
                </div>
              )}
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
        <p className="empty-state">No {filter.toLowerCase()} cards found.</p>
      ) : (
        <div className="card-grid">
          {filtered.map((card) => (
            <div key={card.id} className={`bank-card ${card.cardType.toLowerCase()}`}>
              <div className="card-top">
                <span className="card-type-label">{card.cardType}</span>
                <span className={`status ${card.status.toLowerCase()}`}>{card.status}</span>
              </div>
              <p className="card-number">{card.cardNumber}</p>
              <p className="card-holder">{card.cardHolderName}</p>
              <div className="card-bottom">
                <div>
                  <small>Expires</small>
                  <p>{card.expiryDate}</p>
                </div>
                <div>
                  <small>Available Limit</small>
                  <p>₹{Number(card.availableLimit).toLocaleString('en-IN')}</p>
                </div>
                <div>
                  <small>Credit Limit</small>
                  <p>₹{Number(card.creditLimit).toLocaleString('en-IN')}</p>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
