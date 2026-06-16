import { useState } from 'react';
import Navbar from '../components/Navbar';
import AccountSection from '../components/AccountSection';
import CardsSection from '../components/CardsSection';
import MutualFundsSection from '../components/MutualFundsSection';
import InsuranceSection from '../components/InsuranceSection';

type Tab = 'accounts' | 'cards' | 'mutual-funds' | 'insurance';

export default function Dashboard() {
  const [activeTab, setActiveTab] = useState<Tab>('accounts');

  const tabs: { id: Tab; label: string; icon: string }[] = [
    { id: 'accounts', label: 'Accounts', icon: '🏦' },
    { id: 'cards', label: 'Cards', icon: '💳' },
    { id: 'mutual-funds', label: 'Mutual Funds', icon: '📈' },
    { id: 'insurance', label: 'Insurance', icon: '🛡️' },
  ];

  return (
    <div className="dashboard">
      <Navbar />
      <div className="dashboard-content">
        <aside className="sidebar">
          <h3>Services</h3>
          <nav>
            {tabs.map((tab) => (
              <button
                key={tab.id}
                type="button"
                className={activeTab === tab.id ? 'sidebar-item active' : 'sidebar-item'}
                onClick={() => setActiveTab(tab.id)}
              >
                <span className="icon">{tab.icon}</span>
                {tab.label}
              </button>
            ))}
          </nav>
        </aside>
        <main className="main-content">
          {activeTab === 'accounts' && <AccountSection />}
          {activeTab === 'cards' && <CardsSection />}
          {activeTab === 'mutual-funds' && <MutualFundsSection />}
          {activeTab === 'insurance' && <InsuranceSection />}
        </main>
      </div>
    </div>
  );
}
