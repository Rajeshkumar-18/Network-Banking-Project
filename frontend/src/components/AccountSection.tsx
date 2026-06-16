import { useEffect, useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { accountApi } from '../services/api';
import type { BankAccount, Transaction, Statement } from '../types';

export default function AccountSection() {
  const { user } = useAuth();
  const [accounts, setAccounts] = useState<BankAccount[]>([]);
  const [selectedAccount, setSelectedAccount] = useState<BankAccount | null>(null);
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [statement, setStatement] = useState<Statement | null>(null);
  const [fromDate, setFromDate] = useState('2024-01-01');
  const [toDate, setToDate] = useState('2025-12-31');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showApplyForm, setShowApplyForm] = useState(false);
  const [applyLoading, setApplyLoading] = useState(false);
  const [applyError, setApplyError] = useState('');
  const [successMsg, setSuccessMsg] = useState('');
  const [accountType, setAccountType] = useState('SAVINGS');

  const loadAccounts = async () => {
    if (!user) return;
    const data = await accountApi.getUserAccounts(user.userId);
    setAccounts(data);
    if (data.length > 0) setSelectedAccount(data[0]);
    return data;
  };

  useEffect(() => {
    if (!user) return;
    loadAccounts()
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [user]);

  useEffect(() => {
    if (!selectedAccount) return;
    accountApi.getTransactions(selectedAccount.id)
      .then((data) => setTransactions(data))
      .catch((err) => setError(err.message));
  }, [selectedAccount]);

  const loadStatement = async () => {
    if (!selectedAccount) return;
    try {
      const data = await accountApi.getStatement(selectedAccount.id, fromDate, toDate);
      setStatement(data);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load statement');
    }
  };

  const handleApply = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user) return;
    setApplyError('');
    setSuccessMsg('');
    setApplyLoading(true);
    try {
      await accountApi.applyForAccount({ userId: user.userId, accountType });
      const data = await loadAccounts();
      setShowApplyForm(false);
      setSuccessMsg(`Your ${accountType.toLowerCase()} account has been opened successfully.`);
      if (data && data.length > 0) setSelectedAccount(data[data.length - 1]);
    } catch (err) {
      setApplyError(err instanceof Error ? err.message : 'Application failed');
    } finally {
      setApplyLoading(false);
    }
  };

  if (loading) return <div className="loading">Loading accounts...</div>;
  if (error) return <div className="error-msg">{error}</div>;

  return (
    <div className="section">
      <h2>Account Details</h2>

      {successMsg && <div className="success-msg">{successMsg}</div>}

      {accounts.length === 0 ? (
        <div className="empty-state">
          <p>You don't have any bank accounts yet.</p>
          {!showApplyForm ? (
            <button type="button" className="btn btn-primary" onClick={() => setShowApplyForm(true)}>
              Apply for New Account
            </button>
          ) : (
            <form className="apply-form" onSubmit={handleApply}>
              <h3>Open a New Account</h3>
              {applyError && <div className="error-msg">{applyError}</div>}
              <div className="form-group">
                <label>Account Type</label>
                <select value={accountType} onChange={(e) => setAccountType(e.target.value)} required>
                  <option value="SAVINGS">Savings Account</option>
                  <option value="CURRENT">Current Account</option>
                  <option value="SALARY">Salary Account</option>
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
      ) : (
        <>
          <div className="account-cards">
            {accounts.map((acc) => (
              <div
                key={acc.id}
                className={`account-card ${selectedAccount?.id === acc.id ? 'selected' : ''}`}
                onClick={() => setSelectedAccount(acc)}
              >
                <span className="account-type">{acc.accountType}</span>
                <p className="account-number">{acc.accountNumber}</p>
                <p className="balance">₹{Number(acc.balance).toLocaleString('en-IN')}</p>
                <span className={`status ${acc.status.toLowerCase()}`}>{acc.status}</span>
              </div>
            ))}
          </div>

          {selectedAccount && (
            <>
              <h3>Recent Transactions</h3>
              <div className="table-wrapper">
                <table>
                  <thead>
                    <tr>
                      <th>Date</th>
                      <th>Type</th>
                      <th>Description</th>
                      <th>Amount</th>
                      <th>Reference</th>
                    </tr>
                  </thead>
                  <tbody>
                    {transactions.length === 0 ? (
                      <tr>
                        <td colSpan={5} className="empty-row">No transactions yet</td>
                      </tr>
                    ) : (
                      transactions.map((tx) => (
                        <tr key={tx.id}>
                          <td>{new Date(tx.transactionDate).toLocaleDateString()}</td>
                          <td><span className={`badge ${tx.transactionType.toLowerCase()}`}>{tx.transactionType}</span></td>
                          <td>{tx.description}</td>
                          <td>₹{Number(tx.amount).toLocaleString('en-IN')}</td>
                          <td>{tx.referenceNumber}</td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>

              <h3>Custom Transaction Statement</h3>
              <div className="statement-form">
                <div className="form-group">
                  <label>From Date</label>
                  <input type="date" value={fromDate} onChange={(e) => setFromDate(e.target.value)} />
                </div>
                <div className="form-group">
                  <label>To Date</label>
                  <input type="date" value={toDate} onChange={(e) => setToDate(e.target.value)} />
                </div>
                <button type="button" className="btn btn-primary" onClick={loadStatement}>
                  Generate Statement
                </button>
              </div>

              {statement && (
                <div className="statement-result">
                  <div className="statement-header">
                    <p><strong>Account:</strong> {statement.accountNumber} ({statement.accountType})</p>
                    <p><strong>Period:</strong> {statement.fromDate} to {statement.toDate}</p>
                    <p><strong>Balance:</strong> ₹{Number(statement.currentBalance).toLocaleString('en-IN')}</p>
                    <p><strong>Transactions:</strong> {statement.transactionCount}</p>
                  </div>
                </div>
              )}
            </>
          )}
        </>
      )}
    </div>
  );
}
