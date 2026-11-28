// Food categories used in the donation form and the filters
export const FOOD_CATEGORIES = ['Cooked meals', 'Bakery', 'Fruits and vegetables', 'Dairy', 'Packaged food', 'Other'];

export type Role = 'DONOR' | 'CHARITY' | 'VOLUNTEER' | 'ADMIN';

export interface AuthResponse {
  token: string;
  name: string;
  email: string;
  role: Role;
}

export interface Donation {
  donationId?: number;
  foodType: string;
  category: string;
  quantity: number | null;
  preparedAt: string;
  expiresAt: string;
  pickupLocation: string;
  description?: string;
  imageUrl?: string | null;
  status?: string;
  donorName?: string;
  donorPhone?: string | null;
  charityName?: string | null;
  volunteerName?: string | null;
  removalReason?: string | null;
  createdAt?: string;
}

// DEF-04 fix: every role has its own home page after login
export function homeFor(role: Role): string {
  switch (role) {
    case 'DONOR': return '/donations/mine';
    case 'CHARITY': return '/donations';
    case 'VOLUNTEER': return '/assignments/mine';
    case 'ADMIN': return '/admin/dashboard';
  }
}

// PB-16: a volunteer delivery
export interface Assignment {
  assignmentId: number;
  donationId: number;
  foodType: string;
  quantity: number;
  expiresAt: string;
  donationStatus: string;
  pickupLocation: string;
  donorName: string;
  donorPhone: string | null;
  charityName: string | null;
  charityPhone: string | null;
  charityAddress: string | null;
  volunteerName: string;
  assignedAt: string;
  pickedUpAt: string | null;
  deliveredAt: string | null;
}

// PB-20: one step in a donation's history
export interface HistoryEntry {
  oldStatus: string | null;
  newStatus: string;
  changedByName: string;
  changedByRole: Role;
  changedAt: string;
}

// PB-22: a user in the admin list
export interface UserSummary {
  userId: number;
  name: string;
  email: string;
  phone: string | null;
  role: Role;
  disabled: boolean;
  createdAt: string;
}

export interface Profile {
  userId: number;
  name: string;
  email: string;
  phone: string | null;
  role: Role;
  address: string | null;
  licenseNo: string | null;
}

export interface DonationRequest {
  requestId: number;
  donationId: number;
  foodType: string;
  quantity: number;
  pickupLocation: string;
  expiresAt: string;
  donationStatus: string;
  charityName: string;
  charityPhone: string | null;
  note: string | null;
  status: 'PENDING' | 'APPROVED' | 'REJECTED';
  requestedAt: string;
}

// PB-14: a donation is "near expiry" when it is still available and expires within 3 hours
export const NEAR_EXPIRY_HOURS = 3;

export function isNearExpiry(d: Donation): boolean {
  if (d.status !== 'AVAILABLE') {
    return false;
  }
  const hoursLeft = (new Date(d.expiresAt).getTime() - Date.now()) / 3_600_000;
  return hoursLeft > 0 && hoursLeft <= NEAR_EXPIRY_HOURS;
}

// PB-25: dashboard numbers
export interface Dashboard {
  totalUsers: number;
  usersByRole: Record<string, number>;
  totalDonations: number;
  donationsByStatus: Record<string, number>;
  availableNow: number;
  waitingForVolunteer: number;
  inDelivery: number;
  completedThisMonth: number;
  portionsDelivered: number;
  activeVolunteers: number;
}

// PB-26: one month in the report
export interface MonthlyReportRow {
  month: number;
  monthName: string;
  created: number;
  completed: number;
  cancelled: number;
  expired: number;
  portionsDelivered: number;
}
