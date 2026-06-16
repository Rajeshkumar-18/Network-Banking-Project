export interface User {
  userId: number;
  fullName: string;
  email: string;
  mobile: string;
  token: string;
}

export interface BankAccount {
  id: number;
  userId: number;
  accountNumber: string;
  accountType: string;
  balance: number;
  status: string;
  openedAt: string;
}

export interface Transaction {
  id: number;
  accountId: number;
  transactionType: string;
  amount: number;
  description: string;
  referenceNumber: string;
  transactionDate: string;
}

export interface Card {
  id: number;
  userId: number;
  cardType: string;
  cardNumber: string;
  cardHolderName: string;
  expiryDate: string;
  creditLimit: number;
  availableLimit: number;
  status: string;
}

export interface InvestmentPlan {
  id: number;
  planName: string;
  category: string;
  minInvestment: number;
  expectedReturn: number;
  riskLevel: string;
  description: string;
}

export interface UserInvestment {
  id: number;
  userId: number;
  planId: number;
  planName: string;
  investedAmount: number;
  currentValue: number;
  investmentDate: string;
  status: string;
}

export interface InsurancePolicy {
  id: number;
  userId: number;
  policyType: string;
  policyNumber: string;
  policyName: string;
  coverageAmount: number;
  premiumAmount: number;
  premiumFrequency: string;
  startDate: string;
  endDate: string;
  status: string;
}

export interface Statement {
  accountNumber: string;
  accountType: string;
  fromDate: string;
  toDate: string;
  currentBalance: number;
  transactions: Transaction[];
  transactionCount: number;
}
