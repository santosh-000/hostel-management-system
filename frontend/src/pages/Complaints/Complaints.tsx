import { useEffect, useState } from 'react';

import Layout from '../../components/Layout';

import {
  Box,
  Button,
  Card,
  CardActionArea,
  CardContent,
  Chip,
  Alert,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Grid,
  InputAdornment,
  MenuItem,
  Stack,
  TextField,
  ToggleButton,
  ToggleButtonGroup,
  Typography,
  Tooltip,
} from '@mui/material';

import SearchRoundedIcon from '@mui/icons-material/SearchRounded';
import { DataGrid } from '@mui/x-data-grid';
import type {
  GridColDef,
  GridRenderCellParams,
} from '@mui/x-data-grid';
import {
  createComplaint,
  getComplaints,
  updateComplaint,
} from '../../services/complaintService';

interface ComplaintRecord {
  complaintId: string;
  guestName?: string;
  roomNumber?: string | null;
  category: string;
  priority: string;
  description?: string;
  status: string;
}

interface ComplaintRow extends ComplaintRecord {
  id: string;
}

type ComplaintFilter = 'ALL' | 'OPEN' | 'IN_PROGRESS' | 'RESOLVED';
type ComplaintStatus = 'OPEN' | 'IN_PROGRESS' | 'RESOLVED';

export default function Complaints() {
  const isAdmin = localStorage.getItem('role') === 'ADMIN';
  const [open, setOpen] = useState(false);

  const [guestName, setGuestName] =
    useState(() => {
      try {
        const user = JSON.parse(localStorage.getItem('user') || '{}');
        return typeof user.name === 'string' ? user.name : '';
      } catch {
        return '';
      }
    });

  const [roomNumber, setRoomNumber] =
    useState('');

  const [category, setCategory] =
    useState('');

  const [priority, setPriority] =
    useState('MEDIUM');

  const [description, setDescription] =
    useState('');

  const [rows, setRows] = useState<ComplaintRow[]>([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');
  const [searchTerm, setSearchTerm] = useState('');
  const [statusFilter, setStatusFilter] = useState<ComplaintFilter>('ALL');
  const [updatingComplaintId, setUpdatingComplaintId] = useState<string | null>(null);
  const [actionFeedback, setActionFeedback] = useState<{
    severity: 'success' | 'error';
    message: string;
  } | null>(null);

  useEffect(() => {
    void loadComplaints();
  }, []);

  const loadComplaints = async () => {
    setLoading(true);
    setLoadError('');
    try {
      const complaints = await getComplaints();
      setRows(
        complaints.map((complaint: ComplaintRecord) => ({
          id: complaint.complaintId,
          ...complaint,
        })),
      );
    } catch (error) {
      console.error('Unable to load complaints:', error);
      setLoadError('Could not load complaints. Check the connection and try again.');
    } finally {
      setLoading(false);
    }
  };

  const handleSaveComplaint = async () => {
    if (
      (isAdmin && !guestName.trim()) ||
      (isAdmin && !roomNumber.trim()) ||
      !category ||
      !description.trim()
    ) {
      alert(
        'Please fill all required fields',
      );
      return;
    }

    try {
      await createComplaint({
        guestName: isAdmin
          ? guestName
          : guestName || localStorage.getItem('email') || 'Guest',
        roomNumber: roomNumber.trim(),
        category,
        priority,
        description,
      });
      await loadComplaints();
      setGuestName('');
      setRoomNumber('');
      setCategory('');
      setPriority('MEDIUM');
      setDescription('');
      setOpen(false);
    } catch (error) {
      console.error('Unable to create complaint:', error);
      alert('Unable to save the complaint. Please try again.');
    }
  };

  const handleUpdateComplaint = async (
    complaintId: string,
    updates: { status?: ComplaintStatus; priority?: 'LOW' | 'MEDIUM' | 'HIGH' },
  ) => {
    setUpdatingComplaintId(complaintId);
    setActionFeedback(null);
    try {
      const updated = await updateComplaint(complaintId, updates);
      setRows((current) =>
        current.map((complaint) =>
          complaint.id === complaintId
            ? { ...complaint, ...updated, id: complaintId }
            : complaint,
        ),
      );
      setActionFeedback({
        severity: 'success',
        message: `Complaint ${complaintId} updated successfully.`,
      });
    } catch (error) {
      console.error(`Unable to update complaint ${complaintId}:`, error);
      setActionFeedback({
        severity: 'error',
        message: `Could not update complaint ${complaintId}. Please try again.`,
      });
    } finally {
      setUpdatingComplaintId(null);
    }
  };

  const columns: GridColDef<ComplaintRow>[] = [
    {
      field: 'complaintId',
      headerName: 'Complaint ID',
      flex: 1,
    },
    {
      field: 'guestName',
      headerName: 'Guest',
      flex: 1.5,
    },
    {
      field: 'roomNumber',
      headerName: 'Room',
      flex: 1,
    },
    {
      field: 'category',
      headerName: 'Category',
      flex: 1.5,
    },
    {
      field: 'priority',
      headerName: 'Priority',
      flex: 1,
      renderCell: (params: GridRenderCellParams<ComplaintRow, string>) => (
        <Chip
          size="small"
          label={params.value}
          color={
            params.value === 'HIGH'
              ? 'error'
              : params.value ===
                'MEDIUM'
              ? 'warning'
              : 'success'
          }
        />
      ),
    },
    {
      field: 'status',
      headerName: 'Status',
      flex: 1,
      renderCell: (params: GridRenderCellParams<ComplaintRow, string>) => (
        <Chip
          size="small"
          label={String(params.value ?? '').replace('_', ' ')}
          color={
            params.value === 'OPEN'
              ? 'error'
              : params.value ===
                'IN_PROGRESS'
              ? 'warning'
              : 'success'
          }
        />
      ),
    },
    {
      field: 'description',
      headerName: 'Details',
      flex: 2,
      minWidth: 180,
      renderCell: (params: GridRenderCellParams<ComplaintRow, string>) => (
        <Tooltip title={params.value || 'No description provided'}>
          <Typography variant="body2" noWrap sx={{ width: '100%' }}>
            {params.value || 'No description provided'}
          </Typography>
        </Tooltip>
      ),
    },
    ...(isAdmin
      ? [
          {
            field: 'actions',
            headerName: 'Actions',
            minWidth: 280,
            flex: 2,
            sortable: false,
            filterable: false,
            renderCell: (params: GridRenderCellParams<ComplaintRow>) => (
              <Stack direction="row" spacing={1} alignItems="center">
                <TextField
                  select
                  size="small"
                  label="Status"
                  value={params.row.status}
                  disabled={updatingComplaintId === params.row.complaintId}
                  inputProps={{
                    'aria-label': `Change status for complaint ${params.row.complaintId}`,
                  }}
                  onChange={(event) =>
                    void handleUpdateComplaint(params.row.complaintId, {
                      status: event.target.value as ComplaintStatus,
                    })
                  }
                  sx={{ minWidth: 135 }}
                >
                  <MenuItem value="OPEN">Open</MenuItem>
                  <MenuItem value="IN_PROGRESS">In progress</MenuItem>
                  <MenuItem value="RESOLVED">Resolved</MenuItem>
                </TextField>
                <TextField
                  select
                  size="small"
                  label="Priority"
                  value={params.row.priority}
                  disabled={updatingComplaintId === params.row.complaintId}
                  inputProps={{
                    'aria-label': `Change priority for complaint ${params.row.complaintId}`,
                  }}
                  onChange={(event) =>
                    void handleUpdateComplaint(params.row.complaintId, {
                      priority: event.target.value as 'LOW' | 'MEDIUM' | 'HIGH',
                    })
                  }
                  sx={{ minWidth: 120 }}
                >
                  <MenuItem value="LOW">Low</MenuItem>
                  <MenuItem value="MEDIUM">Medium</MenuItem>
                  <MenuItem value="HIGH">High</MenuItem>
                </TextField>
              </Stack>
            ),
          } satisfies GridColDef<ComplaintRow>,
        ]
      : []),
  ];

  const filteredRows = rows.filter((complaint) => {
    const search = searchTerm.trim().toLowerCase();
    const matchesSearch =
      !search ||
      [
        complaint.complaintId,
        complaint.guestName,
        complaint.roomNumber,
        complaint.category,
        complaint.description,
      ].some((value) => String(value ?? '').toLowerCase().includes(search));
    const matchesStatus =
      statusFilter === 'ALL' ||
      complaint.status.toUpperCase() === statusFilter;
    return matchesSearch && matchesStatus;
  });

  const summaryCards = [
    {
      label: 'Total Complaints',
      count: rows.length,
      filter: 'ALL' as const,
      color: 'text.primary',
    },
    {
      label: 'Open',
      count: rows.filter((complaint) => complaint.status.toUpperCase() === 'OPEN').length,
      filter: 'OPEN' as const,
      color: 'error.main',
    },
    {
      label: 'In Progress',
      count: rows.filter((complaint) => complaint.status.toUpperCase() === 'IN_PROGRESS').length,
      filter: 'IN_PROGRESS' as const,
      color: 'warning.main',
    },
    {
      label: 'Resolved',
      count: rows.filter((complaint) => complaint.status.toUpperCase() === 'RESOLVED').length,
      filter: 'RESOLVED' as const,
      color: 'success.main',
    },
  ];

  return (
    <Layout>
      <Typography
        variant="h4"
        fontWeight={700}
        mb={3}
      >
        {isAdmin ? 'Complaints Management' : 'My Complaints'}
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
                border: statusFilter === summary.filter
                  ? '2px solid #2563EB'
                  : '2px solid transparent',
              }}
            >
              <CardActionArea
                onClick={() => setStatusFilter(summary.filter)}
                aria-pressed={statusFilter === summary.filter}
                sx={{ height: '100%', textAlign: 'left' }}
              >
                <CardContent>
                  <Typography>{summary.label}</Typography>
                  <Typography
                    variant="h4"
                    fontWeight={700}
                    color={summary.color}
                  >
                    {loading ? '—' : summary.count}
                  </Typography>
                </CardContent>
              </CardActionArea>
            </Card>
          </Grid>
        ))}
      </Grid>

      {loadError && (
        <Alert
          severity="error"
          sx={{ mb: 2 }}
          action={
            <Button color="inherit" size="small" onClick={() => void loadComplaints()}>
              Retry
            </Button>
          }
        >
          {loadError}
        </Alert>
      )}
      {actionFeedback && (
        <Alert
          severity={actionFeedback.severity}
          onClose={() => setActionFeedback(null)}
          sx={{ mb: 2 }}
        >
          {actionFeedback.message}
        </Alert>
      )}

      <Stack
        direction={{ xs: 'column', lg: 'row' }}
        spacing={2}
        sx={{ mb: 2 }}
      >
        <TextField
          fullWidth
          size="small"
          label="Search complaints"
          placeholder="Guest, room, category, ID, or details"
          value={searchTerm}
          onChange={(event) => setSearchTerm(event.target.value)}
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
          value={statusFilter}
          aria-label="Filter complaints by status"
          onChange={(_, value: ComplaintFilter | null) => {
            if (value) {
              setStatusFilter(value);
            }
          }}
          sx={{ flexShrink: 0, overflowX: 'auto' }}
        >
          <ToggleButton value="ALL">All</ToggleButton>
          <ToggleButton value="OPEN">Open</ToggleButton>
          <ToggleButton value="IN_PROGRESS">In progress</ToggleButton>
          <ToggleButton value="RESOLVED">Resolved</ToggleButton>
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
          Complaints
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
          onClick={() =>
            setOpen(true)
          }
        >
          {isAdmin ? 'Raise Complaint' : 'Report a Problem'}
        </Button>
      </Box>

      <Card>
        <Box sx={{ height: 500 }}>
          {filteredRows.length || loading ? (
            <DataGrid
              rows={filteredRows}
              columns={columns}
              loading={loading}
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
                {rows.length ? 'No matching complaints' : 'No complaints yet'}
              </Typography>
              <Typography variant="body2">
                {rows.length
                  ? 'Try another search or status filter.'
                  : isAdmin
                    ? 'Raise a complaint to get started.'
                    : 'Report a problem when you need help.'}
              </Typography>
              {rows.length > 0 && (
                <Button
                  onClick={() => {
                    setSearchTerm('');
                    setStatusFilter('ALL');
                  }}
                >
                  Clear filters
                </Button>
              )}
            </Box>
          )}
        </Box>
      </Card>

      {/* Add Complaint Dialog */}

      <Dialog
        open={open}
        onClose={() =>
          setOpen(false)
        }
        fullWidth
        maxWidth="md"
      >
        <DialogTitle>
          {isAdmin ? 'Raise Complaint' : 'Report a Problem'}
        </DialogTitle>

        <DialogContent>
          <Grid
            container
            spacing={2}
            sx={{ mt: 1 }}
          >
            {isAdmin && (
              <Grid item xs={12} md={6}>
                <TextField
                  fullWidth
                  required
                  label="Guest Name"
                  value={guestName}
                  onChange={(e) =>
                    setGuestName(e.target.value)
                  }
                />
              </Grid>
            )}

            <Grid item xs={12} md={6}>
              <TextField
                fullWidth
                required={isAdmin}
                label={isAdmin ? 'Room Number' : 'Room Number (optional)'}
                value={roomNumber}
                onChange={(e) =>
                  setRoomNumber(
                    e.target.value,
                  )
                }
              />
            </Grid>

            <Grid item xs={12} md={6}>
              <TextField
                select
                fullWidth
                label="Category"
                value={category}
                onChange={(e) =>
                  setCategory(
                    e.target.value,
                  )
                }
              >
                <MenuItem value="Internet">
                  Internet
                </MenuItem>

                <MenuItem value="Cleaning">
                  Cleaning
                </MenuItem>

                <MenuItem value="Electrical">
                  Electrical
                </MenuItem>

                <MenuItem value="Plumbing">
                  Plumbing
                </MenuItem>

                <MenuItem value="Furniture">
                  Furniture
                </MenuItem>

                <MenuItem value="Other">
                  Other
                </MenuItem>
              </TextField>
            </Grid>

            <Grid item xs={12} md={6}>
              <TextField
                select
                fullWidth
                label="Priority"
                value={priority}
                onChange={(e) =>
                  setPriority(
                    e.target.value,
                  )
                }
              >
                <MenuItem value="LOW">
                  Low
                </MenuItem>

                <MenuItem value="MEDIUM">
                  Medium
                </MenuItem>

                <MenuItem value="HIGH">
                  High
                </MenuItem>
              </TextField>
            </Grid>

            <Grid item xs={12}>
              <TextField
                fullWidth
                multiline
                rows={4}
                label="Description"
                value={description}
                onChange={(e) =>
                  setDescription(
                    e.target.value,
                  )
                }
              />
            </Grid>
          </Grid>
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
              handleSaveComplaint
            }
          >
            Save
          </Button>
        </DialogActions>
      </Dialog>
    </Layout>
  );
}