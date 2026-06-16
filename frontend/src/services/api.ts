import type {
  User,
  BankAccount,
  Transaction,
  Statement,
  Card,
  InvestmentPlan,
  UserInvestment,
  InsurancePolicy,
} from '../types';

const API_BASE = 'http://localhost:8088/api';

async function request<T>(url: string, options?: RequestInit): Promise<T> {
  const token = localStorage.getItem('token');
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...(options?.headers as Record<string, string>),
  };
  if (token && !token.startsWith('DEV_OTP:')) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  const response = await fetch(`${API_BASE}${url}`, { ...options, headers });

  if (!response.ok) {
    const error = await response.json().catch(() => ({ error: 'Request failed' }));
    throw new Error(error.error || 'Request failed');
  }

  return response.json();
}

export const authApi = {
  register: (data: { fullName: string; email: string; mobile: string; password: string }) =>
    request<User>('/auth/register', { method: 'POST', body: JSON.stringify(data) }),

  login: (data: { emailOrMobile: string; password: string }) =>
    request<User>('/auth/login', { method: 'POST', body: JSON.stringify(data) }),

  sendOtp: (mobile: string) =>
    request<{ token?: string; message: string }>('/auth/otp/send', { method: 'POST', body: JSON.stringify({ mobile }) }),

  verifyOtp: (mobile: string, otp: string) =>
    request<User>('/auth/otp/verify', { method: 'POST', body: JSON.stringify({ mobile, otp }) }),
};

export const accountApi = {
  getUserAccounts: (userId: number) => request<BankAccount[]>(`/accounts/user/${userId}`),
  getTransactions: (accountId: number) => request<Transaction[]>(`/accounts/${accountId}/transactions`),
  getStatement: (accountId: number, fromDate: string, toDate: string) =>
    request<Statement>(`/accounts/${accountId}/statement?fromDate=${fromDate}&toDate=${toDate}`),
  applyForAccount: (data: { userId: number; accountType: string }) =>
    request<BankAccount>('/accounts/apply', { method: 'POST', body: JSON.stringify(data) }),
};

export const cardApi = {
  getUserCards: (userId: number) => request<Card[]>(`/cards/user/${userId}`),
  applyForCard: (data: { userId: number; cardType: string; cardHolderName: string; requestedCreditLimit?: number }) =>
    request<Card>('/cards/apply', { method: 'POST', body: JSON.stringify(data) }),
};

export const mutualFundApi = {
  getPlans: () => request<InvestmentPlan[]>('/mutual-funds/plans'),
  getUserInvestments: (userId: number) => request<UserInvestment[]>(`/mutual-funds/user/${userId}/investments`),
  applyForInvestment: (data: { userId: number; planId: number; investedAmount: number }) =>
    request<UserInvestment>('/mutual-funds/apply', { method: 'POST', body: JSON.stringify(data) }),
};

export const insuranceApi = {
  getUserPolicies: (userId: number) => request<InsurancePolicy[]>(`/insurance/user/${userId}`),
  applyForPolicy: (data: {
    userId: number;
    policyType: string;
    policyName: string;
    coverageAmount: number;
    premiumFrequency: string;
  }) => request<InsurancePolicy>('/insurance/apply', { method: 'POST', body: JSON.stringify(data) }),
};
