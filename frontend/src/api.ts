import type {
  AdminStats,
  AvailableSeat,
  BookingResponse,
  CreateBookingPayload,
  FareQuote,
  SeatMap,
  Station,
} from './types';

const API_BASE = import.meta.env.VITE_API_URL ?? '';

async function request<T>(path: string, options?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: { 'Content-Type': 'application/json', ...options?.headers },
    ...options,
  });

  if (!response.ok) {
    const body = await response.json().catch(() => ({}));
    throw new Error(body.message ?? 'Something went wrong');
  }

  return response.json();
}

export const api = {
  getStations: () => request<Station[]>('/api/stations'),
  getAvailableSeats: (fromStationId: number, toStationId: number) =>
    request<AvailableSeat[]>(
      `/api/seats/available?fromStationId=${fromStationId}&toStationId=${toStationId}`
    ),
  getSeatMap: (fromStationId: number, toStationId: number) =>
    request<SeatMap>(
      `/api/seats/map?fromStationId=${fromStationId}&toStationId=${toStationId}`
    ),
  getFareQuote: (fromStationId: number, toStationId: number) =>
    request<FareQuote>(
      `/api/fare/quote?fromStationId=${fromStationId}&toStationId=${toStationId}`
    ),
  createBooking: (payload: CreateBookingPayload) =>
    request<BookingResponse>('/api/bookings', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  getAdminStats: () => request<AdminStats>('/api/admin/stats'),
};
