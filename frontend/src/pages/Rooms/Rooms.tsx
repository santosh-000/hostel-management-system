import { useEffect, useState } from 'react';

import Layout from '../../components/Layout';

import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';
import BedOutlinedIcon from '@mui/icons-material/BedOutlined';
import PhoneInTalkOutlinedIcon from '@mui/icons-material/PhoneInTalkOutlined';
import CircularProgress from '@mui/material/CircularProgress';

import {
  getRooms,
  createRoom,
  updateRoom,
  deleteRoom,
} from '../../services/roomService';
import { getBookings } from '../../services/bookingService';
import { getGuests } from '../../services/guestService';
import Tooltip from '@mui/material/Tooltip';

import {
  Box,
  Button,
  Card,
  CardActionArea,
  CardContent,
  Chip,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Grid,
  InputAdornment,
  TextField,
  Typography,
  IconButton,
  ButtonBase,
  Stack,
  ToggleButton,
  ToggleButtonGroup,
} from '@mui/material';

import SearchRoundedIcon from '@mui/icons-material/SearchRounded';
import { DataGrid } from '@mui/x-data-grid';

interface GuestContact {
  guestId?: string;
  guestName?: string;
  email?: string;
  phone?: string;
  status?: string;
}

interface RoomRecord {
  roomNumber: string;
  roomType?: string;
  capacity?: number;
  occupied?: number;
  available?: number;
  price?: number;
  pricePerNight?: number;
  status?: string;
}

interface RoomRow extends RoomRecord {
  id: number;
}

interface BookingOccupant {
  roomNumber?: string;
  guestId?: string;
  guestName?: string;
  email?: string;
  phone?: string;
  status?: string;
  bookingStatus?: string;
}

type RoomFilter = 'ALL' | 'AVAILABLE' | 'OCCUPIED' | 'MAINTENANCE';

export default function Rooms() {
  const [open, setOpen] =
    useState(false);

  const [
    editingRoomNumber,
    setEditingRoomNumber,
  ] = useState<string | null>(
    null,
  );

  const [
  deleteRoomNumber,
  setDeleteRoomNumber,
] = useState<string | null>(
  null,
);

const [
  deleting,
  setDeleting,
] = useState(false);

  const [roomNumber, setRoomNumber] =
    useState('');

  const [roomType, setRoomType] =
    useState('');

  const [capacity, setCapacity] =
    useState('');

  const [price, setPrice] =
    useState('');

  const [rows, setRows] =
    useState<RoomRow[]>([]);

  const [roomSearch, setRoomSearch] = useState('');
  const [roomFilter, setRoomFilter] = useState<RoomFilter>('ALL');

  const [bookings, setBookings] =
    useState<any[]>([]);

  const [guests, setGuests] =
    useState<GuestContact[]>([]);

  const [selectedRoom, setSelectedRoom] =
    useState<RoomRow | null>(null);

  const [activeBedKey, setActiveBedKey] =
    useState<string | null>(null);
  const [selectedBedKey, setSelectedBedKey] =
    useState<string | null>(null);

  useEffect(() => {
    loadRooms();
    loadBookings();
    loadGuests();
  }, []);

  const loadRooms = async () => {
    try {
      const data =
        await getRooms();

      const formattedRows =
        data.map(
          (
            room: RoomRecord,
            index: number,
          ) => ({
            id: index + 1,
            roomNumber:
              room.roomNumber,
            roomType:
              room.roomType,
            capacity:
  room.capacity,

occupied:
  room.occupied ?? 0,

available:
  room.available ??
  room.capacity,

price:
  room.price ??
  room.pricePerNight,
            status:
              room.status,
          }),
        );

      setRows(formattedRows);
    } catch (error) {
      console.error(
        'Error loading rooms:',
        error,
      );
    }
  };

  const loadGuests = async () => {
    try {
      const data = await getGuests();
      setGuests(data);
    } catch (error) {
      console.error('Error loading guest contact details:', error);
    }
  };

  const findGuestForBooking = (booking: BookingOccupant) =>
    guests.find(
      (guest) =>
        booking.guestId &&
        guest.guestId === booking.guestId,
    ) ??
    guests.find(
      (guest) =>
        booking.email &&
        guest.email?.toLowerCase() === booking.email.toLowerCase(),
    ) ??
    guests.find(
      (guest) =>
        booking.guestName &&
        guest.guestName?.trim().toLowerCase() ===
          booking.guestName.trim().toLowerCase(),
    ) ??
    null;

  const getRoomOccupancy = (room: RoomRow) => {
    const capacity = Math.max(0, Number(room.capacity) || 0);
    const activeBookings = bookings.filter(
      (booking) =>
        String(booking.roomNumber) === String(room.roomNumber),
    ).length;
    const occupied = Math.min(
      capacity,
      Math.max(Number(room.occupied) || 0, activeBookings),
    );
    return {
      capacity,
      occupied,
      available: Math.max(0, capacity - occupied),
    };
  };

  const getRoomDisplayStatus = (room: RoomRow) => {
    if (String(room.status).toUpperCase() === 'MAINTENANCE') {
      return 'MAINTENANCE';
    }

    const { capacity, occupied, available } = getRoomOccupancy(room);
    if (capacity > 0 && available === 0) {
      return 'OCCUPIED';
    }
    return occupied > 0 ? 'PARTIALLY_OCCUPIED' : 'AVAILABLE';
  };

  const filteredRows = rows.filter((room) => {
    const search = roomSearch.trim().toLowerCase();
    const matchesSearch =
      !search ||
      String(room.roomNumber).toLowerCase().includes(search) ||
      String(room.roomType).toLowerCase().includes(search);
    const { available, occupied } = getRoomOccupancy(room);
    const status = getRoomDisplayStatus(room);
    const matchesFilter =
      roomFilter === 'ALL' ||
      (roomFilter === 'AVAILABLE' && status !== 'MAINTENANCE' && available > 0) ||
      (roomFilter === 'OCCUPIED' && occupied > 0) ||
      (roomFilter === 'MAINTENANCE' && status === 'MAINTENANCE');
    return matchesSearch && matchesFilter;
  });

  const summaryCards = [
    {
      label: 'Total Rooms',
      count: rows.length,
      filter: 'ALL' as const,
      color: 'text.primary',
    },
    {
      label: 'Rooms with space',
      count: rows.filter(
        (room) =>
          getRoomDisplayStatus(room) !== 'MAINTENANCE' &&
          getRoomOccupancy(room).available > 0,
      ).length,
      filter: 'AVAILABLE' as const,
      color: 'success.main',
    },
    {
      label: 'Rooms with guests',
      count: rows.filter(
        (room) => getRoomOccupancy(room).occupied > 0,
      ).length,
      filter: 'OCCUPIED' as const,
      color: 'warning.main',
    },
    {
      label: 'Maintenance',
      count: rows.filter(
        (room) => getRoomDisplayStatus(room) === 'MAINTENANCE',
      ).length,
      filter: 'MAINTENANCE' as const,
      color: 'error.main',
    },
  ];

  const loadBookings = async () => {
    try {
      const data = await getBookings();
      setBookings(
        data.filter((booking: any) =>
          !['CHECKED_OUT', 'CANCELLED'].includes(
            String(booking.status ?? booking.bookingStatus).toUpperCase(),
          ),
        ),
      );
    } catch (error) {
      console.error('Error loading room occupants:', error);
    }
  };

  const handleEditRoom = (
    room: any,
  ) => {
    setRoomNumber(
      room.roomNumber,
    );

    setRoomType(
      room.roomType,
    );

    setCapacity(
      room.capacity.toString(),
    );

    setPrice(
      room.price.toString(),
    );

    setEditingRoomNumber(
      room.roomNumber,
    );

    setOpen(true);
  };

  const handleDeleteRoom = (
  roomNumber: string,
) => {
  setDeleteRoomNumber(
    roomNumber,
  );
};

const confirmDeleteRoom =
  async () => {
    if (!deleteRoomNumber)
      return;

    try {
      setDeleting(true);

      await deleteRoom(
        deleteRoomNumber,
      );

      await loadRooms();

      setDeleteRoomNumber(
        null,
      );
    } catch (error) {
      console.error(error);
    } finally {
      setDeleting(false);
    }
  };

  const handleSaveRoom =
    async () => {
      if (
        !roomNumber ||
        !roomType ||
        !capacity ||
        !price
      ) {
        alert(
          'Please fill all fields',
        );

        return;
      }

      const roomData = {
  roomNumber,
  roomType,
  capacity:
    Number(capacity),

  occupied: 0,

  available:
    Number(capacity),

  price:
    Number(price),

  status:
    'AVAILABLE',
};

      try {
        if (
          editingRoomNumber
        ) {
          await updateRoom(
            editingRoomNumber,
            roomData,
          );
        } else {
          await createRoom(
            roomData,
          );
        }

        await loadRooms();

        setRoomNumber('');
        setRoomType('');
        setCapacity('');
        setPrice('');

        setEditingRoomNumber(
          null,
        );

        setOpen(false);
      } catch (error) {
        console.error(
          'Error saving room:',
          error,
        );
      }
    };

  const columns = [
    {
      field: 'roomNumber',
      headerName:
        'Room Number',
      flex: 1,
      renderCell: (params: any) => (
        <Button
          variant="text"
          onClick={() => {
            setActiveBedKey(null);
            setSelectedBedKey(null);
            setSelectedRoom(params.row);
          }}
          sx={{
            alignItems: 'flex-start',
            flexDirection: 'column',
            px: 0,
            textTransform: 'none',
          }}
        >
          <Typography fontWeight={700}>
            Room {params.value}
          </Typography>
          <Typography variant="caption" color="primary.main">
            View beds
          </Typography>
        </Button>
      ),
    },
    {
      field: 'roomType',
      headerName:
        'Room Type',
      flex: 1,
    },
    {
      field: 'capacity',
      headerName:
        'Capacity',
      flex: 1,
    },
    {
  field: 'occupied',
  headerName:
    'Occupied',
  flex: 1,
},
{
  field: 'available',
  headerName:
    'Available',
  flex: 1,
},
    {
      field: 'price',
      headerName: 'Price',
      flex: 1,
      renderCell: (
        params: any,
      ) => `₹${params.value}`,
    },
    {
      field: 'status',
      headerName:
        'Status',
      flex: 1,
      renderCell: (params: any) => {
        const status = getRoomDisplayStatus(params.row);
        const label = status.replace('_', ' ');
        return (
          <Chip
            size="small"
            label={label}
            color={
              status === 'AVAILABLE'
                ? 'success'
                : status === 'PARTIALLY_OCCUPIED'
                  ? 'warning'
                  : 'error'
            }
          />
        );
      },
    },
    {
field: 'actions',
headerName: 'Actions',
flex: 1.2,
sortable: false,
 
renderCell: (
params: any,
) => (
<Box
sx={{
display: 'flex',
gap: 1,
alignItems: 'center',
}}
>
<IconButton
size="small"
onClick={() =>
handleEditRoom(
params.row,
)
}
sx={{
backgroundColor:
'#DBEAFE',
color: '#2563EB',
 
'&:hover': {
backgroundColor:
'#BFDBFE',
},
}}
>
<EditIcon
fontSize="small"
/>
</IconButton>
 
<IconButton
size="small"
onClick={() =>
handleDeleteRoom(
params.row
.roomNumber,
)
}
sx={{
backgroundColor:
'#FEE2E2',
color: '#DC2626',
 
'&:hover': {
backgroundColor:
'#FECACA',
},
}}
>
<DeleteIcon
fontSize="small"
/>
</IconButton>
</Box>
),
},
  ];

  return (
    <Layout>
      <Typography
        variant="h4"
        fontWeight={700}
        mb={3}
      >
        Room Management
      </Typography>

      <Grid
        container
        spacing={3}
        mb={3}
      >
        {summaryCards.map((summary) => (
          <Grid item xs={12} sm={6} md={3} key={summary.filter}>
            <Card
              sx={{
                height: '100%',
                border: roomFilter === summary.filter
                  ? '2px solid #2563EB'
                  : '2px solid transparent',
              }}
            >
              <CardActionArea
                onClick={() => setRoomFilter(summary.filter)}
                aria-pressed={roomFilter === summary.filter}
                sx={{ height: '100%', textAlign: 'left' }}
              >
                <CardContent>
                  <Typography>{summary.label}</Typography>
                  <Typography
                    variant="h4"
                    fontWeight={700}
                    color={summary.color}
                  >
                    {summary.count}
                  </Typography>
                </CardContent>
              </CardActionArea>
            </Card>
          </Grid>
        ))}
      </Grid>

      <Stack
        direction={{ xs: 'column', lg: 'row' }}
        spacing={2}
        sx={{ mb: 2 }}
      >
        <TextField
          fullWidth
          size="small"
          label="Search rooms"
          placeholder="Room number or room type"
          value={roomSearch}
          onChange={(event) => setRoomSearch(event.target.value)}
          slotProps={{
            input: {
              startAdornment: (
                <InputAdornment position="start">
                  <SearchRoundedIcon fontSize="small" />
                </InputAdornment>
              ),
            },
          }}
        />
        <ToggleButtonGroup
          exclusive
          size="small"
          value={roomFilter}
          aria-label="Filter rooms"
          onChange={(_, value: RoomFilter | null) => {
            if (value) {
              setRoomFilter(value);
            }
          }}
          sx={{ flexShrink: 0, overflowX: 'auto' }}
        >
          <ToggleButton value="ALL">All</ToggleButton>
          <ToggleButton value="AVAILABLE">Available</ToggleButton>
          <ToggleButton value="OCCUPIED">Occupied</ToggleButton>
          <ToggleButton value="MAINTENANCE">Maintenance</ToggleButton>
        </ToggleButtonGroup>
      </Stack>

      <Box
        display="flex"
        justifyContent="space-between"
        mb={2}
      >
        <Typography
          variant="h5"
          fontWeight={600}
        >
          Rooms
          <Typography
            component="span"
            variant="body2"
            color="text.secondary"
            sx={{ ml: 1 }}
          >
            {filteredRows.length} of {rows.length}
          </Typography>
        </Typography>

        <Button
          variant="contained"
          onClick={() => {
            setEditingRoomNumber(
              null,
            );

            setRoomNumber('');

            setRoomType('');

            setCapacity('');

            setPrice('');

            setOpen(true);
          }}
        >
          Add Room
        </Button>
      </Box>

      <Card>
        <Box
          sx={{
            height: 500,
          }}
        >
          {filteredRows.length ? (
            <DataGrid
              rows={filteredRows}
              columns={columns}
              pageSizeOptions={[5, 10, 20]}
              initialState={{
                pagination: {
                  paginationModel: { page: 0, pageSize: 5 },
                },
              }}
            />
          ) : (
            <Box
              role="status"
              sx={{
                height: '100%',
                display: 'grid',
                placeContent: 'center',
                textAlign: 'center',
                color: 'text.secondary',
                gap: 1,
              }}
            >
              <Typography variant="h6">
                {rows.length ? 'No matching rooms' : 'No rooms found'}
              </Typography>
              <Typography variant="body2">
                {rows.length
                  ? 'Try another search or filter.'
                  : 'Add a room to start managing availability.'}
              </Typography>
              {rows.length > 0 && (
                <Button
                  onClick={() => {
                    setRoomSearch('');
                    setRoomFilter('ALL');
                  }}
                >
                  Clear filters
                </Button>
              )}
            </Box>
          )}
        </Box>
      </Card>

      <Dialog
        open={open}
        onClose={() =>
          setOpen(false)
        }
        fullWidth
      >
        <DialogTitle>
          {editingRoomNumber
            ? 'Edit Room'
            : 'Add New Room'}
        </DialogTitle>

        <DialogContent>
          <TextField
            fullWidth
            margin="normal"
            label="Room Number"
            value={roomNumber}
            onChange={(e) =>
              setRoomNumber(
                e.target.value,
              )
            }
          />

          <TextField
            fullWidth
            margin="normal"
            label="Room Type"
            value={roomType}
            onChange={(e) =>
              setRoomType(
                e.target.value,
              )
            }
          />

          <TextField
            fullWidth
            margin="normal"
            type="number"
            label="Capacity"
            value={capacity}
            onChange={(e) =>
              setCapacity(
                e.target.value,
              )
            }
          />

          <TextField
            fullWidth
            margin="normal"
            type="number"
            label="Price"
            value={price}
            onChange={(e) =>
              setPrice(
                e.target.value,
              )
            }
          />
        </DialogContent>

        <DialogActions>
          <Button
            onClick={() =>
              setOpen(false)
            }
          >
            Cancel
          </Button>

          <Button
            variant="contained"
            onClick={
              handleSaveRoom
            }
          >
            {editingRoomNumber
              ? 'Update'
              : 'Save'}
          </Button>
        </DialogActions>
      </Dialog>
      <Dialog
  open={
    deleteRoomNumber !== null
  }
  onClose={() =>
    setDeleteRoomNumber(
      null,
    )
  }
>
  <DialogTitle>
    Delete Room
  </DialogTitle>

  <DialogContent>
    <Typography>
      Are you sure you want
      to delete room{' '}
      <strong>
        {deleteRoomNumber}
      </strong>
      ?
    </Typography>
  </DialogContent>

  <DialogActions>
    <Button
      disabled={deleting}
      onClick={() =>
        setDeleteRoomNumber(
          null,
        )
      }
    >
      Cancel
    </Button>

    <Button
      color="error"
      variant="contained"
      disabled={deleting}
      onClick={
        confirmDeleteRoom
      }
      startIcon={
        deleting ? (
          <CircularProgress
            size={16}
            color="inherit"
          />
        ) : null
      }
    >
      {deleting
        ? 'Deleting...'
        : 'Delete'}
    </Button>
  </DialogActions>
</Dialog>
  <Dialog
    open={selectedRoom !== null}
    onClose={() => {
      setSelectedRoom(null);
      setActiveBedKey(null);
      setSelectedBedKey(null);
    }}
    fullWidth
    maxWidth="sm"
  >
    {selectedRoom && (
      <>
        <DialogTitle>
          Room {selectedRoom.roomNumber}
          <Typography variant="body2" color="text.secondary">
            Hover over or select an occupied bed for guest details and calling.
          </Typography>
        </DialogTitle>
        <DialogContent>
          {(() => {
            const roomBookings = bookings.filter(
              (booking) =>
                String(booking.roomNumber) ===
                String(selectedRoom.roomNumber),
            );
            const capacity = Math.max(1, Number(selectedRoom.capacity) || 1);
            const occupied = Math.min(
              capacity,
              Math.max(Number(selectedRoom.occupied) || 0, roomBookings.length),
            );

            return (
              <>
                <Stack
                  direction="row"
                  spacing={1}
                  useFlexGap
                  flexWrap="wrap"
                  sx={{ mb: 2 }}
                >
                  <Chip label={selectedRoom.roomType} />
                  <Chip label={`${occupied} of ${capacity} occupied`} />
                  <Chip
                    color={occupied === capacity ? 'warning' : 'success'}
                    label={`${capacity - occupied} available`}
                  />
                </Stack>
                <Box
                  sx={{
                    border: '2px solid',
                    borderColor: 'grey.800',
                    borderRadius: 3,
                    bgcolor: 'grey.50',
                    p: { xs: 2, sm: 3 },
                  }}
                >
                  <Box
                    sx={{
                      display: 'flex',
                      justifyContent: 'space-between',
                      alignItems: 'center',
                      mb: 2,
                      pb: 1,
                      borderBottom: '1px solid',
                      borderColor: 'grey.300',
                    }}
                  >
                    <Typography variant="overline" fontWeight={700}>
                      Sleeping area
                    </Typography>
                    <Typography variant="caption" color="text.secondary">
                      Door
                    </Typography>
                  </Box>
                  <Box
                    sx={{
                      display: 'grid',
                      gridTemplateColumns: 'repeat(auto-fit, minmax(125px, 1fr))',
                      gap: 1.5,
                    }}
                  >
                    {Array.from({ length: capacity }, (_, index) => {
                      const occupant = roomBookings[index];
                      const isOccupied = index < occupied;
                      const bedName = `Bed ${index + 1}`;
                      const bedKey = `${selectedRoom.roomNumber}-${index}`;
                      const guest = occupant
                        ? findGuestForBooking(occupant)
                        : null;
                      const guestName =
                        guest?.guestName || occupant?.guestName?.trim();
                      const phone = String(
                        guest?.phone || occupant?.phone || '',
                      );
                      const callTarget = phone.replace(/[^\d+]/g, '');
                      const tooltip = isOccupied ? (
                        <Stack spacing={0.5}>
                          <Typography variant="subtitle2" fontWeight={700}>
                            {guestName || 'Occupant details unavailable'}
                          </Typography>
                          <Typography variant="caption">
                            {phone ? `Phone: ${phone}` : 'Phone not provided'}
                          </Typography>
                          {callTarget && (
                            <Button
                              component="a"
                              href={`tel:${callTarget}`}
                              size="small"
                              color="inherit"
                              startIcon={<PhoneInTalkOutlinedIcon />}
                              sx={{ alignSelf: 'flex-start', mt: 0.25 }}
                            >
                              Call
                            </Button>
                          )}
                        </Stack>
                      ) : (
                        'Available bed'
                      );

                      return (
                        <Tooltip
                          key={`${selectedRoom.roomNumber}-${index}`}
                          title={tooltip}
                          arrow
                          placement="top"
                          open={activeBedKey === bedKey || selectedBedKey === bedKey}
                          onOpen={() => setActiveBedKey(bedKey)}
                          onClose={() => {
                            setActiveBedKey((current) =>
                              current === bedKey ? null : current,
                            );
                            setSelectedBedKey((current) =>
                              current === bedKey ? null : current,
                            );
                          }}
                        >
                          <ButtonBase
                            aria-label={`${bedName}: ${guestName || (isOccupied ? 'Occupied' : 'Available bed')}${isOccupied ? ', hover or click for guest details and call' : ''}`}
                            onClick={() => {
                              if (isOccupied && occupant) {
                                setSelectedBedKey(bedKey);
                                setActiveBedKey(bedKey);
                              } else {
                                setSelectedBedKey(null);
                              }
                            }}
                            sx={{
                              minHeight: 112,
                              p: 1.5,
                              border: '1px solid',
                              borderColor: isOccupied ? 'warning.light' : 'success.light',
                              borderRadius: 2,
                              bgcolor: isOccupied ? '#FFF7ED' : '#F0FDF4',
                              color: isOccupied ? 'warning.dark' : 'success.dark',
                              display: 'flex',
                              flexDirection: 'column',
                              gap: 0.5,
                              '&:hover': {
                                bgcolor: isOccupied ? '#FFEDD5' : '#DCFCE7',
                              },
                            }}
                          >
                            <BedOutlinedIcon />
                            <Typography variant="subtitle2" fontWeight={700}>
                              {bedName}
                            </Typography>
                            <Typography variant="caption">
                              {isOccupied ? 'Occupied' : 'Available'}
                            </Typography>
                          </ButtonBase>
                        </Tooltip>
                      );
                    })}
                  </Box>
                </Box>
              </>
            );
          })()}
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setSelectedRoom(null)}>Close</Button>
        </DialogActions>
      </>
    )}
  </Dialog>
    </Layout>
  );
}