import { useState } from 'react';
import type { FormEvent } from 'react';
import SmartToyRoundedIcon from '@mui/icons-material/SmartToyRounded';
import SendRoundedIcon from '@mui/icons-material/SendRounded';
import {
  Alert,
  Box,
  Button,
  CircularProgress,
  Dialog,
  DialogContent,
  DialogTitle,
  Fab,
  IconButton,
  Paper,
  Stack,
  TextField,
  Typography,
} from '@mui/material';
import { getBookings } from '../services/bookingService';
import { getRooms } from '../services/roomService';
import { getGuests } from '../services/guestService';
import { getComplaints } from '../services/complaintService';
import { getDailyMealMenu, getLocalDateKey } from '../services/mealMenuService';

interface RoomRecord {
  roomNumber: string;
  roomType?: string;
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
  guestId?: string;
  guestName?: string;
  email?: string;
  phone?: string;
  checkInDate?: string;
  checkOutDate?: string | null;
  aadhaarNumber?: string;
  organization?: string;
  emergencyContactName?: string;
  emergencyContactPhone?: string;
  address?: string;
  stayType?: string;
  status?: string;
}

interface ComplaintRecord {
  complaintId?: string;
  guestName?: string;
  category?: string;
  roomNumber?: string;
  status?: string;
}

interface ChatMessage {
  id: number;
  role: 'admin' | 'assistant';
  text: string;
}

const isActiveBooking = (booking: BookingRecord) =>
  !['CHECKED_OUT', 'CANCELLED'].includes(
    String(booking.status ?? booking.bookingStatus ?? '').toUpperCase(),
  );

const getAvailableBeds = (room: RoomRecord) => {
  const available = Number(room.available);
  if (room.available != null && Number.isFinite(available)) {
    return Math.max(0, available);
  }
  return Math.max(
    0,
    (Number(room.capacity) || 0) - (Number(room.occupied) || 0),
  );
};

function getOverview(
  rooms: RoomRecord[],
  bookings: BookingRecord[],
  guests: GuestRecord[],
  complaints: ComplaintRecord[],
) {
  const capacity = rooms.reduce(
    (total, room) => total + (Number(room.capacity) || 0),
    0,
  );
  const occupied = rooms.reduce(
    (total, room) => total + (Number(room.occupied) || 0),
    0,
  );
  const availableBeds = rooms.reduce(
    (total, room) => total + getAvailableBeds(room),
    0,
  );
  const activeBookings = bookings.filter(isActiveBooking).length;
  const pendingGuests = guests.filter(
    (guest) => guest.status?.toUpperCase() === 'PENDING_APPROVAL',
  ).length;
  const openComplaints = complaints.filter((complaint) =>
    ['OPEN', 'IN_PROGRESS'].includes(complaint.status?.toUpperCase() ?? ''),
  ).length;

  return [
    `Rooms: ${rooms.length}.`,
    `Beds occupied: ${occupied} of ${capacity}.`,
    `Available beds: ${availableBeds}.`,
    `Registered guests: ${guests.length}.`,
    `Active bookings: ${activeBookings}.`,
    `Guest registrations awaiting approval: ${pendingGuests}.`,
    `Open complaints: ${openComplaints}.`,
  ].join(' ');
}

function formatGuestDetails(guest: GuestRecord) {
  return [
    `Guest ID: ${guest.guestId || 'Not provided'}`,
    `Name: ${guest.guestName || 'Not provided'}`,
    `Email: ${guest.email || 'Not provided'}`,
    `Phone: ${guest.phone || 'Not provided'}`,
    `Stay: ${guest.stayType || 'Not provided'}`,
    `Check-in: ${guest.checkInDate || 'Not provided'}`,
    `Check-out: ${guest.checkOutDate || 'Not provided'}`,
    `Organization: ${guest.organization || 'Not provided'}`,
    `Address: ${guest.address || 'Not provided'}`,
    `Emergency contact: ${guest.emergencyContactName || 'Not provided'}${guest.emergencyContactPhone ? ` (${guest.emergencyContactPhone})` : ''}`,
    `Aadhaar: ${guest.aadhaarNumber || 'Not provided'}`,
    `Status: ${guest.status || 'Not provided'}`,
  ].join('\n');
}

async function answerQuestion(question: string) {
  const text = question.toLowerCase();

  if (/\b(menu|breakfast|lunch|dinner)\b/.test(text)) {
    const menu = await getDailyMealMenu(getLocalDateKey());
    const entries = [
      ['Breakfast', menu.breakfast],
      ['Lunch', menu.lunch],
      ['Dinner', menu.dinner],
    ].map(([label, items]) => `${label}: ${items || 'not posted'}`);
    return `Today's food menu — ${entries.join(' | ')}`;
  }

  const guestQuestion =
    /\b(guest|guests|registration|registrations|resident|residents)\b/.test(text);
  const guestDetailQuestion =
    /\b(phone|mobile|email|aadhaar|address|organization|emergency contact|check-in|check-out|stay type)\b/.test(text);
  const pendingGuestQuestion =
    /\b(pending|awaiting approval|approval)\b/.test(text);
  if (guestQuestion || guestDetailQuestion || pendingGuestQuestion) {
    const guests = await getGuests() as GuestRecord[];
    const pendingOnly = pendingGuestQuestion;
    const availableGuests = pendingOnly
      ? guests.filter(
          (guest) => guest.status?.toUpperCase() === 'PENDING_APPROVAL',
        )
      : guests;
    const mentionedGuest = availableGuests.find((guest) =>
      [guest.guestName, guest.email, guest.guestId].some(
        (value) => value && text.includes(value.toLowerCase()),
      ),
    );
    const selectedGuests = mentionedGuest ? [mentionedGuest] : availableGuests;

    if (!selectedGuests.length) {
      return pendingOnly
        ? 'There are no guest registrations waiting for approval.'
        : mentionedGuest
          ? 'I could not find a matching guest record.'
          : 'There are no guest records.';
    }

    if (mentionedGuest && guestDetailQuestion) {
      let label = 'Guest details';
      let value: string | null | undefined;
      if (/\b(emergency contact|emergency phone)\b/.test(text)) {
        label = 'Emergency contact';
        value = [mentionedGuest.emergencyContactName, mentionedGuest.emergencyContactPhone]
          .filter(Boolean)
          .join(' — ');
      } else if (/\b(phone|mobile|contact number)\b/.test(text)) {
        label = 'Phone number';
        value = mentionedGuest.phone;
      } else if (/\b(email)\b/.test(text)) {
        label = 'Email';
        value = mentionedGuest.email;
      } else if (/\b(aadhaar)\b/.test(text)) {
        label = 'Aadhaar';
        value = mentionedGuest.aadhaarNumber;
      } else if (/\b(address)\b/.test(text)) {
        label = 'Address';
        value = mentionedGuest.address;
      } else if (/\b(organization)\b/.test(text)) {
        label = 'Organization';
        value = mentionedGuest.organization;
      } else if (/\b(check-in)\b/.test(text)) {
        label = 'Check-in';
        value = mentionedGuest.checkInDate;
      } else if (/\b(check-out)\b/.test(text)) {
        label = 'Check-out';
        value = mentionedGuest.checkOutDate;
      } else if (/\b(stay type)\b/.test(text)) {
        label = 'Stay type';
        value = mentionedGuest.stayType;
      }
      return `${mentionedGuest.guestName || 'Guest'} — ${label}: ${value || 'Not provided'}.`;
    }

    const countOnly =
      /\b(how many|count|number of)\b/.test(text) &&
      !/\b(detail|details|information|info|record|records)\b/.test(text);
    if (countOnly) {
      return pendingOnly
        ? `${selectedGuests.length} guest registration${selectedGuests.length === 1 ? '' : 's'} awaiting approval.`
        : `${selectedGuests.length} guest record${selectedGuests.length === 1 ? '' : 's'}.`;
    }

    const heading = mentionedGuest
      ? `Details for ${mentionedGuest.guestName || 'guest'}:`
      : pendingOnly
        ? `Details for ${selectedGuests.length} pending guest registration(s):`
        : `Details for ${selectedGuests.length} guest record(s):`;
    return `${heading}\n\n${selectedGuests
      .map(formatGuestDetails)
      .join('\n\n')}`;
  }

  const roomNumber = text.match(/\broom\s*#?\s*([0-9][a-z0-9-]*)\b/i)?.[1];
  if (roomNumber) {
    const [rooms, bookings] = await Promise.all([
      getRooms() as Promise<RoomRecord[]>,
      getBookings() as Promise<BookingRecord[]>,
    ]);
    const room = rooms.find(
      (item) => item.roomNumber.toLowerCase() === roomNumber.toLowerCase(),
    );
    if (!room) {
      return `I couldn't find room ${roomNumber}.`;
    }
    const occupants = bookings
      .filter(
        (booking) =>
          isActiveBooking(booking) &&
          booking.roomNumber?.toLowerCase() === roomNumber.toLowerCase(),
      )
      .map((booking) => booking.guestName)
      .filter(Boolean);
    const totalBeds = Number(room.capacity) || 0;
    const usedBeds = Number(room.occupied) || occupants.length;
    return [
      `Room ${room.roomNumber}${room.roomType ? ` (${room.roomType})` : ''}:`,
      `${usedBeds} of ${totalBeds} beds occupied,`,
      `${getAvailableBeds(room)} available.`,
      occupants.length ? `Current bookings: ${occupants.join(', ')}.` : '',
    ].filter(Boolean).join(' ');
  }

  if (/\b(complaint|complaints|issue|issues)\b/.test(text)) {
    const complaints = await getComplaints() as ComplaintRecord[];
    const active = complaints.filter((complaint) =>
      ['OPEN', 'IN_PROGRESS'].includes(complaint.status?.toUpperCase() ?? ''),
    );
    if (!active.length) {
      return 'There are no open complaints.';
    }
    return `There are ${active.length} open complaints: ${active
      .slice(0, 5)
      .map(
        (complaint) =>
          `${complaint.category || 'Issue'}${complaint.roomNumber ? ` in room ${complaint.roomNumber}` : ''} (${complaint.status?.replace('_', ' ').toLowerCase()})`,
      )
      .join('; ')}.`;
  }

  if (/\b(check[\s-]?ins?|arrivals?|check[\s-]?outs?|departures?)\b/.test(text)) {
    const bookings = await getBookings() as BookingRecord[];
    const today = getLocalDateKey();
    const checkIns = bookings.filter(
      (booking) =>
        String(booking.status ?? booking.bookingStatus ?? '').toUpperCase() !==
          'CANCELLED' &&
        (booking.checkInDate ?? booking.checkIn)?.slice(0, 10) === today,
    ).length;
    const checkOuts = bookings.filter(
      (booking) =>
        String(booking.status ?? booking.bookingStatus ?? '').toUpperCase() !==
          'CANCELLED' &&
        (booking.checkOutDate ?? booking.checkOut)?.slice(0, 10) === today,
    ).length;
    return `For today: ${checkIns} scheduled check-in${checkIns === 1 ? '' : 's'} and ${checkOuts} scheduled check-out${checkOuts === 1 ? '' : 's'}.`;
  }

  if (/\b(booking|bookings|reservation|reservations)\b/.test(text)) {
    const bookings = await getBookings() as BookingRecord[];
    const active = bookings.filter(isActiveBooking);
    const recent = active
      .slice(0, 5)
      .map(
        (booking) =>
          `${booking.guestName || 'Guest'}${booking.roomNumber ? ` (room ${booking.roomNumber})` : ''}`,
      )
      .join(', ');
    return `${active.length} active booking${active.length === 1 ? '' : 's'}${recent ? `: ${recent}` : '.'}`;
  }

  const [rooms, bookings, guests, complaints] = await Promise.all([
    getRooms() as Promise<RoomRecord[]>,
    getBookings() as Promise<BookingRecord[]>,
    getGuests() as Promise<GuestRecord[]>,
    getComplaints() as Promise<ComplaintRecord[]>,
  ]);
  return `${getOverview(rooms, bookings, guests, complaints)} Try asking about a room, bookings, complaints, pending registrations, today's arrivals, or the food menu.`;
}

export default function AdminAssistant() {
  const [open, setOpen] = useState(false);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [messages, setMessages] = useState<ChatMessage[]>([
    {
      id: 1,
      role: 'assistant',
      text: 'Hi! I can look up live room, booking, registration, complaint, and food-menu information. What do you need?',
    },
  ]);

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const question = input.trim();
    if (!question || loading) {
      return;
    }

    setInput('');
    setLoading(true);
    setMessages((current) => [
      ...current,
      { id: Date.now(), role: 'admin', text: question },
    ]);

    try {
      const answer = await answerQuestion(question);
      setMessages((current) => [
        ...current,
        { id: Date.now() + 1, role: 'assistant', text: answer },
      ]);
    } catch (error) {
      console.error('Unable to answer admin question:', error);
      setMessages((current) => [
        ...current,
        {
          id: Date.now() + 1,
          role: 'assistant',
          text: 'I could not load the live hostel data. Please check that the services are running and try again.',
        },
      ]);
    } finally {
      setLoading(false);
    }
  };

  return (
    <>
      <Fab
        color="primary"
        variant="extended"
        onClick={() => setOpen(true)}
        aria-label="Open admin assistant"
        sx={{
          position: 'fixed',
          right: 24,
          bottom: 24,
          zIndex: (theme) => theme.zIndex.modal - 1,
          gap: 1,
        }}
      >
        <SmartToyRoundedIcon />
        Admin Assistant
      </Fab>
      <Dialog
        open={open}
        onClose={() => setOpen(false)}
        fullWidth
        maxWidth="sm"
        PaperProps={{ sx: { height: { xs: '85dvh', sm: 620 } } }}
      >
        <DialogTitle sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
          <SmartToyRoundedIcon color="primary" />
          Admin Assistant
          <IconButton
            aria-label="Close admin assistant"
            onClick={() => setOpen(false)}
            sx={{ ml: 'auto' }}
          >
            ×
          </IconButton>
        </DialogTitle>
        <DialogContent
          dividers
          sx={{ display: 'flex', flexDirection: 'column', minHeight: 0 }}
        >
          <Alert severity="info" sx={{ mb: 2 }}>
            Uses local query matching and live hostel data; no generative AI provider is connected.
          </Alert>
          <Stack spacing={1.5} sx={{ flex: 1, overflowY: 'auto', pb: 1 }}>
            {messages.map((message) => (
              <Box
                key={message.id}
                sx={{
                  display: 'flex',
                  justifyContent: message.role === 'admin' ? 'flex-end' : 'flex-start',
                }}
              >
                <Paper
                  elevation={0}
                  sx={{
                    maxWidth: '85%',
                    px: 1.75,
                    py: 1.25,
                    borderRadius: 2,
                    bgcolor: message.role === 'admin' ? 'primary.main' : 'grey.100',
                    color: message.role === 'admin' ? 'primary.contrastText' : 'text.primary',
                  }}
                >
                  <Typography variant="body2" sx={{ whiteSpace: 'pre-wrap' }}>
                    {message.text}
                  </Typography>
                </Paper>
              </Box>
            ))}
            {loading && (
              <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                <CircularProgress size={16} />
                <Typography variant="body2" color="text.secondary">
                  Checking live data...
                </Typography>
              </Box>
            )}
          </Stack>
          <Box
            component="form"
            onSubmit={handleSubmit}
            sx={{ display: 'flex', alignItems: 'flex-end', gap: 1, mt: 2 }}
          >
            <TextField
              fullWidth
              multiline
              maxRows={3}
              size="small"
              label="Ask about hostel operations"
              value={input}
              onChange={(event) => setInput(event.target.value)}
              disabled={loading}
            />
            <Button
              type="submit"
              variant="contained"
              aria-label="Send message"
              disabled={loading || !input.trim()}
              sx={{ minWidth: 48, height: 40, px: 1 }}
            >
              <SendRoundedIcon fontSize="small" />
            </Button>
          </Box>
        </DialogContent>
      </Dialog>
    </>
  );
}
