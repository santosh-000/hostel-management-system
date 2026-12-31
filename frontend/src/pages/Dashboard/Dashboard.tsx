import { useCallback, useEffect, useState } from 'react';
import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  CircularProgress,
  Grid,
  LinearProgress,
  Typography,
} from '@mui/material';
import HotelIcon from '@mui/icons-material/Hotel';
import BookOnlineIcon from '@mui/icons-material/BookOnline';
import PeopleIcon from '@mui/icons-material/People';
import ReportIcon from '@mui/icons-material/Report';
import { getBookings } from '../../services/bookingService';
import { getRooms } from '../../services/roomService';
import { getGuests } from '../../services/guestService';
import { getComplaints } from '../../services/complaintService';
import Layout from '../../components/Layout';

interface RoomRecord {
  roomNumber?: string;
  capacity?: number;
  occupied?: number;
  available?: number;
}

interface BookingRecord {
  bookingId?: string;
  guestName?: string;
  roomNumber?: string;
  checkInDate?: string;
  checkIn?: string;
  checkOutDate?: string | null;
  checkOut?: string | null;
  status?: string;
  bookingStatus?: string;
}

interface GuestRecord {
  status?: string;
}

interface ComplaintRecord {
  complaintId?: string;
  guestName?: string;
  roomNumber?: string;
  category?: string;
  status?: string;
  createdAt?: string;
}

const closedStatuses = new Set(['CHECKED_OUT', 'CANCELLED']);
const complaintOpenStatuses = new Set(['OPEN', 'IN_PROGRESS']);

function statusOf(record: { status?: string; bookingStatus?: string }) {
  return String(record.status ?? record.bookingStatus ?? '').toUpperCase();
}

function dateKey(value?: string | null) {
  return value?.slice(0, 10) ?? '';
}

function formatDate(value?: string | null) {
  if (!value) {
    return 'Date unavailable';
  }

  const date = new Date(
    value.length === 10 ? `${value}T00:00:00` : value,
  );
  return Number.isNaN(date.getTime())
    ? 'Date unavailable'
    : new Intl.DateTimeFormat(undefined, {
        day: 'numeric',
        month: 'short',
      }).format(date);
}

function localTodayKey() {
  const today = new Date();
  const year = today.getFullYear();
  const month = String(today.getMonth() + 1).padStart(2, '0');
  const day = String(today.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}

export default function Dashboard() {
  const [rooms, setRooms] = useState<RoomRecord[]>([]);
  const [bookings, setBookings] = useState<BookingRecord[]>([]);
  const [guests, setGuests] = useState<GuestRecord[]>([]);
  const [complaints, setComplaints] = useState<ComplaintRecord[]>([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState(false);

  const loadDashboard = useCallback(async () => {
    setLoading(true);
    setLoadError(false);
    try {
      const [roomData, bookingData, guestData, complaintData] =
        await Promise.all([
          getRooms(),
          getBookings(),
          getGuests(),
          getComplaints(),
        ]);
      setRooms(roomData);
      setBookings(bookingData);
      setGuests(guestData);
      setComplaints(complaintData);
    } catch (error) {
      console.error('Unable to load dashboard data:', error);
      setLoadError(true);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadDashboard();
  }, [loadDashboard]);

  const activeBookings = bookings.filter(
    (booking) => !closedStatuses.has(statusOf(booking)),
  );
  const checkedInGuests = guests.filter(
    (guest) => guest.status?.toUpperCase() === 'CHECKED_IN',
  );
  const openComplaints = complaints.filter((complaint) =>
    complaintOpenStatuses.has(complaint.status?.toUpperCase() ?? ''),
  );
  const totalCapacity = rooms.reduce(
    (total, room) => total + Math.max(0, Number(room.capacity) || 0),
    0,
  );
  const occupiedBeds = rooms.reduce((total, room) => {
    const capacity = Math.max(0, Number(room.capacity) || 0);
    return total + Math.min(capacity, Math.max(0, Number(room.occupied) || 0));
  }, 0);
  const availableBeds = rooms.reduce((total, room) => {
    const capacity = Math.max(0, Number(room.capacity) || 0);
    const occupied = Math.min(
      capacity,
      Math.max(0, Number(room.occupied) || 0),
    );
    const available = Number(room.available);
    return total + Math.max(
      0,
      Number.isFinite(available) ? available : capacity - occupied,
    );
  }, 0);
  const occupancyRate = totalCapacity
    ? Math.round((occupiedBeds / totalCapacity) * 100)
    : 0;
  const today = localTodayKey();
  const todayCheckIns = bookings.filter(
    (booking) =>
      statusOf(booking) !== 'CANCELLED' &&
      dateKey(booking.checkInDate ?? booking.checkIn) === today,
  ).length;
  const todayCheckOuts = bookings.filter(
    (booking) =>
      statusOf(booking) !== 'CANCELLED' &&
      dateKey(booking.checkOutDate ?? booking.checkOut) === today,
  ).length;

  const metricValue = (value: number) => (
    loading ? '...' : loadError ? '—' : value
  );
  const cards = [
    {
      title: 'Total Rooms',
      value: metricValue(rooms.length),
      detail: 'Registered rooms',
      color: '#2563eb',
      icon: <HotelIcon />,
    },
    {
      title: 'Active Bookings',
      value: metricValue(activeBookings.length),
      detail: 'Not checked out or cancelled',
      color: '#10b981',
      icon: <BookOnlineIcon />,
    },
    {
      title: 'Guests Checked-In',
      value: metricValue(checkedInGuests.length),
      detail: 'Currently checked in',
      color: '#f59e0b',
      icon: <PeopleIcon />,
    },
    {
      title: 'Open Complaints',
      value: metricValue(openComplaints.length),
      detail: 'Open or in progress',
      color: '#ef4444',
      icon: <ReportIcon />,
    },
  ];

  const currentActivity = [
    ...activeBookings.map((booking, index) => ({
      id: `booking-${booking.bookingId ?? index}`,
      title: `Active booking · ${booking.guestName || 'Guest'}`,
      detail: [
        booking.roomNumber ? `Room ${booking.roomNumber}` : '',
        booking.checkInDate || booking.checkIn
          ? `Check-in ${formatDate(booking.checkInDate ?? booking.checkIn)}`
          : '',
      ].filter(Boolean).join(' · '),
      date: dateKey(booking.checkInDate ?? booking.checkIn),
    })),
    ...openComplaints.map((complaint, index) => ({
      id: `complaint-${complaint.complaintId ?? index}`,
      title: `${complaint.category || 'Complaint'} · ${complaint.guestName || 'Guest'}`,
      detail: [
        complaint.roomNumber ? `Room ${complaint.roomNumber}` : '',
        complaint.status?.replace('_', ' ') || 'Open',
      ].filter(Boolean).join(' · '),
      date: dateKey(complaint.createdAt),
    })),
  ]
    .sort((first, second) => second.date.localeCompare(first.date))
    .slice(0, 5);

  return (
    <Layout>
      <Box
        sx={{
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          gap: 2,
          mb: 3,
        }}
      >
        <Box>
          <Typography variant="h4" fontWeight={700}>
            Dashboard
          </Typography>
          <Typography color="text.secondary">
            Live overview of rooms, bookings, guests, and complaints
          </Typography>
        </Box>
        {loading && <CircularProgress size={24} aria-label="Loading dashboard" />}
      </Box>

      {loadError && (
        <Alert
          severity="error"
          sx={{ mb: 3 }}
          action={
            <Button color="inherit" size="small" onClick={() => void loadDashboard()}>
              Retry
            </Button>
          }
        >
          Dashboard data could not be loaded. Check the services and try again.
        </Alert>
      )}

      <Grid container spacing={3}>
        {cards.map((card) => (
          <Grid item xs={12} sm={6} lg={3} key={card.title}>
            <Card
              sx={{
                height: '100%',
                borderRadius: 4,
                boxShadow: '0 10px 30px rgba(0,0,0,0.08)',
                transition: 'transform .2s ease',
                '&:hover': { transform: 'translateY(-4px)' },
              }}
            >
              <CardContent>
                <Box
                  display="flex"
                  justifyContent="space-between"
                  alignItems="center"
                >
                  <Typography color="text.secondary">{card.title}</Typography>
                  <Box sx={{ color: card.color }}>{card.icon}</Box>
                </Box>
                <Typography
                  variant="h3"
                  fontWeight={700}
                  sx={{ mt: 2, color: card.color }}
                >
                  {card.value}
                </Typography>
                <Typography variant="body2" color="text.secondary">
                  {card.detail}
                </Typography>
              </CardContent>
            </Card>
          </Grid>
        ))}
      </Grid>

      <Grid container spacing={3} sx={{ mt: 1, mb: 2 }}>
        <Grid item xs={12} sm={6} lg={3}>
          <QuickStat
            label="Available Beds"
            value={metricValue(availableBeds)}
          />
        </Grid>
        <Grid item xs={12} sm={6} lg={3}>
          <QuickStat
            label="Today's Check-Ins"
            value={metricValue(todayCheckIns)}
          />
        </Grid>
        <Grid item xs={12} sm={6} lg={3}>
          <QuickStat
            label="Today's Check-Outs"
            value={metricValue(todayCheckOuts)}
          />
        </Grid>
        <Grid item xs={12} sm={6} lg={3}>
          <QuickStat
            label="Room Occupancy"
            value={loadError ? '—' : loading ? '...' : `${occupancyRate}%`}
          />
        </Grid>
      </Grid>

      <Grid container spacing={3}>
        <Grid item xs={12} lg={8}>
          <Card sx={{ borderRadius: 4, minHeight: 300 }}>
            <CardContent sx={{ p: 3 }}>
              <Typography variant="h6" fontWeight={700} mb={1}>
                Occupancy Overview
              </Typography>
              <Typography variant="body2" color="text.secondary" mb={3}>
                {loading || loadError
                  ? 'Room occupancy is unavailable'
                  : `${occupiedBeds} of ${totalCapacity} beds are currently occupied`}
              </Typography>
              <Box
                sx={{
                  px: 3,
                  py: 4,
                  borderRadius: 3,
                  bgcolor: '#f5f7fb',
                  textAlign: 'center',
                }}
              >
                <Typography variant="h2" fontWeight={800} color="primary.main">
                  {loadError ? '—' : loading ? '...' : `${occupancyRate}%`}
                </Typography>
                <Typography color="text.secondary" mb={2}>
                  Occupancy rate by beds
                </Typography>
                <LinearProgress
                  variant="determinate"
                  value={loadError || loading ? 0 : occupancyRate}
                  sx={{ height: 10, borderRadius: 5 }}
                  aria-label="Bed occupancy rate"
                />
              </Box>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} lg={4}>
          <Card sx={{ borderRadius: 4, minHeight: 300 }}>
            <CardContent sx={{ p: 3 }}>
              <Typography variant="h6" fontWeight={700} mb={2}>
                Current Activity
              </Typography>
              {loading ? (
                <Box sx={{ display: 'flex', justifyContent: 'center', py: 6 }}>
                  <CircularProgress size={28} />
                </Box>
              ) : loadError ? (
                <Typography color="text.secondary">
                  Activity is unavailable until dashboard data loads.
                </Typography>
              ) : currentActivity.length === 0 ? (
                <Typography color="text.secondary">
                  No active bookings or unresolved complaints.
                </Typography>
              ) : (
                <Box sx={{ display: 'flex', flexDirection: 'column', gap: 1.5 }}>
                  {currentActivity.map((item) => (
                    <ActivityItem
                      key={item.id}
                      title={item.title}
                      detail={item.detail || 'Details unavailable'}
                    />
                  ))}
                </Box>
              )}
            </CardContent>
          </Card>
        </Grid>
      </Grid>
    </Layout>
  );
}

function QuickStat({ label, value }: { label: string; value: string | number }) {
  return (
    <Card sx={{ height: '100%' }}>
      <CardContent>
        <Typography color="text.secondary">{label}</Typography>
        <Typography variant="h5" fontWeight={700} sx={{ mt: 1 }}>
          {value}
        </Typography>
      </CardContent>
    </Card>
  );
}

function ActivityItem({
  title,
  detail,
}: {
  title: string;
  detail: string;
}) {
  return (
    <Box sx={{ p: 1.75, borderRadius: 2, bgcolor: '#f3f4f6' }}>
      <Typography fontWeight={600}>{title}</Typography>
      <Typography variant="body2" color="text.secondary">
        {detail}
      </Typography>
    </Box>
  );
}
