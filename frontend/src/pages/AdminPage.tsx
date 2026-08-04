import { useEffect, useState } from 'react';
import { api } from '../api';
import type { AdminStats } from '../types';
import './AdminPage.css';

export default function AdminPage() {
  const [stats, setStats] = useState<AdminStats | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api.getAdminStats()
      .then(setStats)
      .catch(() => setError('Unable to load operations data'));
  }, []);

  if (error) {
    return <div className="alert alert-error">{error}</div>;
  }

  if (!stats) {
    return (
      <div className="loading">
        <div className="spinner" />
        Loading dashboard…
      </div>
    );
  }

  return (
    <div className="admin-page">
      <section className="card">
        <h2 className="card-title">Operations overview</h2>
        <p className="card-subtitle">Reserved coach segment bookings and revenue</p>

        <div className="stat-grid">
          <article className="stat-card">
            <span>Reserved seats</span>
            <strong>{stats.totalSeats}</strong>
          </article>
          <article className="stat-card">
            <span>Active bookings</span>
            <strong>{stats.confirmedBookings}</strong>
          </article>
          <article className="stat-card highlight">
            <span>Total revenue</span>
            <strong>LKR {stats.totalRevenue.toFixed(2)}</strong>
          </article>
        </div>
      </section>

      <section className="card">
        <h3 className="card-title">Coach occupancy</h3>
        <p className="card-subtitle">Confirmed segment bookings per reserved coach</p>
        <div className="coach-stats">
          {stats.coachOccupancy.map((c) => (
            <div key={c.coachNumber} className="coach-stat-row">
              <span>Coach {c.coachNumber}</span>
              <div className="bar-track">
                <div
                  className="bar-fill"
                  style={{ width: `${Math.min(100, (c.bookedSegments / c.totalSeats) * 100)}%` }}
                />
              </div>
              <span>{c.bookedSegments} bookings / {c.totalSeats} seats</span>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
