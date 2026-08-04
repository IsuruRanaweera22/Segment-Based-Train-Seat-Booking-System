import { FormEvent, useState } from 'react';
import type { AvailableSeat, FareQuote } from '../types';

interface Props {
  seat: AvailableSeat;
  quote: FareQuote | null;
  loading: boolean;
  onSubmit: (name: string, email: string) => void;
}

export default function BookingForm({ seat, quote, loading, onSubmit }: Props) {
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');

  const handleSubmit = (e: FormEvent) => {
    e.preventDefault();
    onSubmit(name.trim(), email.trim());
  };

  return (
    <form onSubmit={handleSubmit}>
      <h3 className="card-title">Confirm booking</h3>
      <p className="card-subtitle">
        Coach {seat.coachNumber} · Seat {seat.seatNumber}
      </p>

      <div className="summary-box">
        <div>
          <span>Fare for your segment</span>
          <strong>LKR {(quote?.fare ?? seat.fare).toFixed(2)}</strong>
        </div>
        {seat.existingBookings.length > 0 && (
          <p className="segment-note">
            Other legs on this seat:{' '}
            {seat.existingBookings.map((b) => `${b.fromStation} → ${b.toStation}`).join(' · ')}
          </p>
        )}
      </div>

      <div className="field" style={{ marginTop: '1rem' }}>
        <label htmlFor="name">Passenger name</label>
        <input
          id="name"
          required
          value={name}
          onChange={(e) => setName(e.target.value)}
          placeholder="Full name"
        />
      </div>

      <div className="field" style={{ marginTop: '0.85rem' }}>
        <label htmlFor="email">Email</label>
        <input
          id="email"
          type="email"
          required
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          placeholder="you@example.com"
        />
      </div>

      <button
        type="submit"
        className="btn btn-primary"
        style={{ width: '100%', marginTop: '1.25rem' }}
        disabled={loading}
      >
        {loading ? 'Confirming…' : 'Confirm reservation'}
      </button>
    </form>
  );
}
