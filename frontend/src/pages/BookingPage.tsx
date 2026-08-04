import { useEffect, useMemo, useState } from 'react';
import { api } from '../api';
import type { AvailableSeat, BookingResponse, FareQuote, SeatMap, Station } from '../types';
import JourneySelector from '../components/JourneySelector';
import SeatMapView from '../components/SeatMapView';
import BookingForm from '../components/BookingForm';
import BookingConfirmation from '../components/BookingConfirmation';
import './BookingPage.css';

export default function BookingPage() {
  const [stations, setStations] = useState<Station[]>([]);
  const [fromId, setFromId] = useState<number | ''>('');
  const [toId, setToId] = useState<number | ''>('');
  const [quote, setQuote] = useState<FareQuote | null>(null);
  const [seats, setSeats] = useState<AvailableSeat[]>([]);
  const [seatMap, setSeatMap] = useState<SeatMap | null>(null);
  const [selectedSeatId, setSelectedSeatId] = useState<number | null>(null);
  const [loading, setLoading] = useState(false);
  const [bookingLoading, setBookingLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [confirmation, setConfirmation] = useState<BookingResponse | null>(null);

  useEffect(() => {
    api.getStations().then(setStations).catch(() => setError('Could not load stations'));
  }, []);

  const validJourney = useMemo(() => {
    if (!fromId || !toId) return false;
    const from = stations.find((s) => s.id === fromId);
    const to = stations.find((s) => s.id === toId);
    return !!from && !!to && from.sequenceOrder < to.sequenceOrder;
  }, [fromId, toId, stations]);

  const searchSeats = async () => {
    if (!validJourney || !fromId || !toId) return;
    setLoading(true);
    setError(null);
    setConfirmation(null);
    setSelectedSeatId(null);

    try {
      const [quoteResult, available, map] = await Promise.all([
        api.getFareQuote(fromId, toId),
        api.getAvailableSeats(fromId, toId),
        api.getSeatMap(fromId, toId),
      ]);
      setQuote(quoteResult);
      setSeats(available);
      setSeatMap(map);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Search failed');
      setQuote(null);
      setSeats([]);
      setSeatMap(null);
    } finally {
      setLoading(false);
    }
  };

  const handleBook = async (name: string, email: string) => {
    if (!selectedSeatId || !fromId || !toId) return;
    setBookingLoading(true);
    setError(null);

    try {
      const result = await api.createBooking({
        seatId: selectedSeatId,
        fromStationId: fromId,
        toStationId: toId,
        passengerName: name,
        passengerEmail: email,
      });
      setConfirmation(result);
      await searchSeats();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Booking failed');
    } finally {
      setBookingLoading(false);
    }
  };

  const selectedSeat = seats.find((s) => s.seatId === selectedSeatId);

  return (
    <div className="booking-page">
      <section className="hero card">
        <div className="hero-content">
          <span className="badge badge-gold">Scenic line</span>
          <h2>Book only the distance you travel</h2>
          <p>
            Reserved seats in coaches 1–3 can be shared across non-overlapping segments.
            A seat freed at Kandy becomes available for the next leg to Badulla.
          </p>
        </div>
      </section>

      <section className="card journey-card">
        <h3 className="card-title">Plan your journey</h3>
        <p className="card-subtitle">Select origin and destination along the up-country route</p>

        <JourneySelector
          stations={stations}
          fromId={fromId}
          toId={toId}
          onFromChange={setFromId}
          onToChange={setToId}
        />

        <div className="journey-actions">
          <button
            className="btn btn-primary"
            disabled={!validJourney || loading}
            onClick={searchSeats}
          >
            {loading ? 'Searching…' : 'Find available seats'}
          </button>
          {quote && (
            <div className="fare-preview">
              <span>{quote.distanceKm.toFixed(0)} km</span>
              <strong>LKR {quote.fare.toFixed(2)}</strong>
            </div>
          )}
        </div>

        {error && <div className="alert alert-error">{error}</div>}
      </section>

      {loading && (
        <div className="loading">
          <div className="spinner" />
          Checking seat availability…
        </div>
      )}

      {!loading && seatMap && (
        <div className="results-grid">
          <section className="card">
            <h3 className="card-title">Seat map</h3>
            <p className="card-subtitle">
              {seats.length} seats free for this segment · green = available
            </p>
            <SeatMapView
              map={seatMap}
              selectedSeatId={selectedSeatId}
              onSelect={setSelectedSeatId}
            />
          </section>

          <section className="card booking-panel">
            {confirmation ? (
              <BookingConfirmation booking={confirmation} onNew={() => setConfirmation(null)} />
            ) : selectedSeat ? (
              <BookingForm
                seat={selectedSeat}
                quote={quote}
                loading={bookingLoading}
                onSubmit={handleBook}
              />
            ) : (
              <div className="empty-selection">
                <h3 className="card-title">Select a seat</h3>
                <p className="card-subtitle">
                  Click an available seat on the map to continue with your booking.
                </p>
              </div>
            )}
          </section>
        </div>
      )}
    </div>
  );
}
