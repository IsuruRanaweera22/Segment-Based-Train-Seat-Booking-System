import type { SeatMap } from '../types';
import './SeatMapView.css';

interface Props {
  map: SeatMap;
  selectedSeatId: number | null;
  onSelect: (seatId: number) => void;
}

export default function SeatMapView({ map, selectedSeatId, onSelect }: Props) {
  const coaches = [1, 2, 3];

  return (
    <div className="seat-map">
      <div className="seat-legend">
        <span><i className="dot available" /> Available</span>
        <span><i className="dot occupied" /> Booked for segment</span>
        <span><i className="dot selected" /> Selected</span>
      </div>

      {coaches.map((coachNum) => {
        const rows = map.rows.filter((r) => r.coachNumber === coachNum);
        return (
          <div key={coachNum} className="coach-block">
            <div className="coach-label">Coach {coachNum}</div>
            <div className="seat-grid">
              {rows.map((row) => {
                const isSelected = row.seatId === selectedSeatId;
                const className = [
                  'seat',
                  row.available ? 'available' : 'occupied',
                  isSelected ? 'selected' : '',
                ].filter(Boolean).join(' ');

                return (
                  <button
                    key={row.seatId}
                    type="button"
                    className={className}
                    disabled={!row.available}
                    title={
                      row.available
                        ? `Seat ${row.seatNumber} — LKR ${row.fare.toFixed(2)}`
                        : `Occupied: ${row.segments.map((s) => `${s.fromStation}→${s.toStation}`).join(', ')}`
                    }
                    onClick={() => onSelect(row.seatId)}
                  >
                    {row.seatNumber}
                  </button>
                );
              })}
            </div>
          </div>
        );
      })}
    </div>
  );
}
