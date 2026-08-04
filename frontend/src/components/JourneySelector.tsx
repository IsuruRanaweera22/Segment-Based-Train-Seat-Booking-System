import type { Station } from '../types';

interface Props {
  stations: Station[];
  fromId: number | '';
  toId: number | '';
  onFromChange: (id: number | '') => void;
  onToChange: (id: number | '') => void;
}

export default function JourneySelector({
  stations,
  fromId,
  toId,
  onFromChange,
  onToChange,
}: Props) {
  const fromStation = stations.find((s) => s.id === fromId);

  const validDestinations = fromStation
    ? stations.filter((s) => s.sequenceOrder > fromStation.sequenceOrder)
    : stations;

  return (
    <div className="grid-2">
      <div className="field">
        <label htmlFor="from">From</label>
        <select
          id="from"
          value={fromId}
          onChange={(e) => {
            const val = e.target.value ? Number(e.target.value) : '';
            onFromChange(val);
            if (toId && val) {
              const from = stations.find((s) => s.id === val);
              const to = stations.find((s) => s.id === toId);
              if (from && to && from.sequenceOrder >= to.sequenceOrder) {
                onToChange('');
              }
            }
          }}
        >
          <option value="">Select station</option>
          {stations.map((s) => (
            <option key={s.id} value={s.id}>
              {s.name} ({s.code})
            </option>
          ))}
        </select>
      </div>

      <div className="field">
        <label htmlFor="to">To</label>
        <select
          id="to"
          value={toId}
          disabled={!fromId}
          onChange={(e) => onToChange(e.target.value ? Number(e.target.value) : '')}
        >
          <option value="">Select station</option>
          {validDestinations.map((s) => (
            <option key={s.id} value={s.id}>
              {s.name} ({s.code})
            </option>
          ))}
        </select>
      </div>
    </div>
  );
}
