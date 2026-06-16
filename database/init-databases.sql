CREATE DATABASE network_banking_auth;
CREATE DATABASE network_banking_account;
CREATE DATABASE network_banking_card;
CREATE DATABASE network_banking_mutualfund;
CREATE DATABASE network_banking_insurance;

GRANT ALL PRIVILEGES ON DATABASE network_banking_auth TO banking_user;
GRANT ALL PRIVILEGES ON DATABASE network_banking_account TO banking_user;
GRANT ALL PRIVILEGES ON DATABASE network_banking_card TO banking_user;
GRANT ALL PRIVILEGES ON DATABASE network_banking_mutualfund TO banking_user;
GRANT ALL PRIVILEGES ON DATABASE network_banking_insurance TO banking_user;
