import type { BookingResponse } from '../types';

interface Props {
  booking: BookingResponse;
  onNew: () => void;
}

export default function BookingConfirmation({ booking, onNew }: Props) {
  return (
    <div className="confirmation">
      <div className="alert alert-success">Booking confirmed</div>
      <h3 className="card-title">Reference #{booking.id}</h3>
      <dl className="confirm-details">
        <div><dt>Route</dt><dd>{booking.fromStation} → {booking.toStation}</dd></div>
        <div><dt>Seat</dt><dd>Coach {booking.coachNumber}, Seat {booking.seatNumber}</dd></div>
        <div><dt>Passenger</dt><dd>{booking.passengerName}</dd></div>
        <div><dt>Fare paid</dt><dd>LKR {booking.fare.toFixed(2)}</dd></div>
      </dl>
      <button type="button" className="btn btn-ghost" style={{ width: '100%', marginTop: '1rem' }} onClick={onNew}>
        Book another seat
      </button>
    </div>
  );
}
