export type UserRole = 'ORGANISATOR' | 'MEDEWERKER';

export interface AuthUser {
  username: string;
  role: UserRole;
}
