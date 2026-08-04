export interface Station {
  id: number;
  code: string;
  name: string;
  sequenceOrder: number;
  distanceKm: number;
}

export interface AvailableSeat {
  seatId: number;
  coachNumber: number;
  seatNumber: number;
  fare: number;
  existingBookings: SegmentBooking[];
}

export interface SegmentBooking {
  bookingId: number;
  fromStation: string;
  toStation: string;
  fromOrder: number;
  toOrder: number;
}

export interface SeatMapRow {
  seatId: number;
  coachNumber: number;
  seatNumber: number;
  available: boolean;
  fare: number;
  segments: SegmentBooking[];
}

export interface SeatMap {
  fromStationId: number;
  toStationId: number;
  rows: SeatMapRow[];
}

export interface FareQuote {
  fromStationId: number;
  toStationId: number;
  distanceKm: number;
  fare: number;
}

export interface BookingResponse {
  id: number;
  seatId: number;
  coachNumber: number;
  seatNumber: number;
  fromStation: string;
  toStation: string;
  passengerName: string;
  passengerEmail: string;
  fare: number;
  status: string;
  createdAt: string;
}

export interface AdminStats {
  totalSeats: number;
  confirmedBookings: number;
  totalRevenue: number;
  coachOccupancy: { coachNumber: number; bookedSegments: number; totalSeats: number }[];
}

export interface CreateBookingPayload {
  seatId: number;
  fromStationId: number;
  toStationId: number;
  passengerName: string;
  passengerEmail: string;
}
