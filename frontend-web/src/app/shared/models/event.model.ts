export interface Event {
  id: number;
  title: string;
  description: string;
  date: string;      // ISO string, map to LocalDateTime
  location: string;
  capacity: number;
  organizer: string;
  cancelled: boolean;
}
