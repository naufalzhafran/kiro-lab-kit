export interface LoginResponse {
  token: string;
  fullName: string;
  role: 'CUSTOMER' | 'ADMIN';
}

export interface Biller {
  code: string;
  name: string;
  vaPrefix: string;
}

export interface VirtualAccount {
  vaNumber: string;
  billerCode: string;
  description: string;
  amount: number;
  status: 'PENDING' | 'PAID' | 'EXPIRED';
  createdAt: string;
  expiresAt: string;
  paidAt: string | null;
  bankRef: string | null;
}
