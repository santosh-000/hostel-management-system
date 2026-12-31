import { useCallback, useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import axios from 'axios';
import ArrowBackIosNewRoundedIcon from '@mui/icons-material/ArrowBackIosNewRounded';
import ArrowForwardIosRoundedIcon from '@mui/icons-material/ArrowForwardIosRounded';
import RestaurantMenuRoundedIcon from '@mui/icons-material/RestaurantMenuRounded';
import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  CircularProgress,
  Grid,
  IconButton,
  Stack,
  TextField,
  Typography,
} from '@mui/material';
import Layout from '../../components/Layout';
import {
  getDailyMealMenu,
  getLocalDateKey,
  saveDailyMealMenu,
} from '../../services/mealMenuService';
import type { DailyMealMenuPayload } from '../../services/mealMenuService';

const mealFields: Array<{
  key: keyof DailyMealMenuPayload;
  label: string;
}> = [
  { key: 'breakfast', label: 'Breakfast' },
  { key: 'lunch', label: 'Lunch' },
  { key: 'dinner', label: 'Dinner' },
];

const emptyMenu: DailyMealMenuPayload = {
  breakfast: '',
  lunch: '',
  dinner: '',
};

function shiftDate(dateKey: string, offset: number) {
  const date = new Date(`${dateKey}T12:00:00`);
  if (Number.isNaN(date.getTime())) {
    return dateKey;
  }
  date.setDate(date.getDate() + offset);
  return getLocalDateKey(date);
}

export default function MealMenu() {
  const [date, setDate] = useState(getLocalDateKey);
  const [menu, setMenu] = useState<DailyMealMenuPayload>(emptyMenu);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  const loadMenu = useCallback(async () => {
    setLoading(true);
    setError('');
    setNotice('');
    try {
      const savedMenu = await getDailyMealMenu(date);
      setMenu({
        breakfast: savedMenu.breakfast ?? '',
        lunch: savedMenu.lunch ?? '',
        dinner: savedMenu.dinner ?? '',
      });
    } catch (loadError) {
      console.error('Unable to load daily meal menu:', loadError);
      setError('Could not load the menu for this date.');
      setMenu(emptyMenu);
    } finally {
      setLoading(false);
    }
  }, [date]);

  useEffect(() => {
    void loadMenu();
  }, [loadMenu]);

  const handleSave = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const missingMeals = mealFields
      .filter((field) => !menu[field.key].trim())
      .map((field) => field.label.toLowerCase());
    if (missingMeals.length) {
      setError(`Add menu items for ${missingMeals.join(', ')} before saving.`);
      setNotice('');
      return;
    }

    setSaving(true);
    setError('');
    setNotice('');
    try {
      await saveDailyMealMenu(date, menu);
      setNotice('The food menu has been saved for this day.');
    } catch (saveError) {
      console.error('Unable to save daily meal menu:', saveError);
      const message = axios.isAxiosError<{ message?: string }>(saveError)
        ? saveError.response?.data?.message
        : undefined;
      setError(message ?? 'Could not save the menu. Please try again.');
    } finally {
      setSaving(false);
    }
  };

  return (
    <Layout>
      <Box sx={{ maxWidth: 1050, mx: 'auto' }}>
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.5, mb: 3 }}>
          <RestaurantMenuRoundedIcon color="primary" fontSize="large" />
          <Box>
            <Typography variant="h4" fontWeight={700}>
              Daily Food Menu
            </Typography>
            <Typography color="text.secondary">
              Publish breakfast, lunch, and dinner for residents.
            </Typography>
          </Box>
        </Box>

        <Card sx={{ borderRadius: 3 }}>
          <CardContent sx={{ p: { xs: 2, sm: 3 } }}>
            <Box
              component="form"
              onSubmit={handleSave}
              noValidate
            >
              <Stack
                direction={{ xs: 'column', sm: 'row' }}
                alignItems={{ xs: 'stretch', sm: 'center' }}
                spacing={1}
                sx={{ mb: 3 }}
              >
                <IconButton
                  aria-label="Previous menu day"
                  onClick={() => setDate((current) => shiftDate(current, -1))}
                  disabled={!date || loading || saving}
                >
                  <ArrowBackIosNewRoundedIcon fontSize="small" />
                </IconButton>
                <TextField
                  type="date"
                  label="Menu date"
                  value={date}
                  onChange={(event) => setDate(event.target.value)}
                  InputLabelProps={{ shrink: true }}
                  inputProps={{ 'aria-label': 'Menu date' }}
                  sx={{ minWidth: 220 }}
                />
                <IconButton
                  aria-label="Next menu day"
                  onClick={() => setDate((current) => shiftDate(current, 1))}
                  disabled={!date || loading || saving}
                >
                  <ArrowForwardIosRoundedIcon fontSize="small" />
                </IconButton>
                <Button
                  onClick={() => setDate(getLocalDateKey())}
                  disabled={date === getLocalDateKey() || loading || saving}
                >
                  Today
                </Button>
                <Typography
                  variant="body2"
                  color="text.secondary"
                  sx={{ ml: { sm: 1 } }}
                >
                  {date
                    ? new Date(`${date}T12:00:00`).toLocaleDateString(undefined, {
                        weekday: 'long',
                        month: 'long',
                        day: 'numeric',
                        year: 'numeric',
                      })
                    : 'Choose a menu date'}
                </Typography>
              </Stack>

              {error && (
                <Alert severity="error" sx={{ mb: 2 }}>
                  {error}
                </Alert>
              )}
              {notice && (
                <Alert severity="success" sx={{ mb: 2 }}>
                  {notice}
                </Alert>
              )}

              <Grid container spacing={2}>
                {mealFields.map((field) => (
                  <Grid item xs={12} md={4} key={field.key}>
                    <TextField
                      fullWidth
                      multiline
                      minRows={5}
                      maxRows={12}
                      required
                      label={field.label}
                      placeholder={`Add ${field.label.toLowerCase()} items`}
                      helperText="Add one food item per line."
                      value={menu[field.key]}
                      onChange={(event) =>
                        setMenu((current) => ({
                          ...current,
                          [field.key]: event.target.value,
                        }))
                      }
                      disabled={loading || saving}
                    />
                  </Grid>
                ))}
              </Grid>

              <Box sx={{ mt: 3 }}>
                <Typography variant="h6" fontWeight={700} gutterBottom>
                  Resident preview
                </Typography>
                <Typography variant="body2" color="text.secondary" sx={{ mb: 1.5 }}>
                  This is how the menu will be grouped for the selected day.
                </Typography>
                <Grid container spacing={2}>
                  {mealFields.map((field) => {
                    const items = menu[field.key]
                      .split(/\r?\n/)
                      .map((item) => item.trim())
                      .filter(Boolean);
                    return (
                      <Grid item xs={12} md={4} key={field.key}>
                        <Card variant="outlined" sx={{ height: '100%' }}>
                          <CardContent>
                            <Stack direction="row" spacing={1} alignItems="center">
                              <RestaurantMenuRoundedIcon
                                color="primary"
                                fontSize="small"
                              />
                              <Typography fontWeight={700}>
                                {field.label}
                              </Typography>
                            </Stack>
                            {items.length ? (
                              <Box
                                component="ul"
                                sx={{ pl: 2.5, mb: 0, mt: 1.5 }}
                              >
                                {items.map((item, index) => (
                                  <Typography
                                    component="li"
                                    variant="body2"
                                    key={`${field.key}-${index}`}
                                    sx={{ mb: 0.5 }}
                                  >
                                    {item}
                                  </Typography>
                                ))}
                              </Box>
                            ) : (
                              <Typography
                                variant="body2"
                                color="text.secondary"
                                sx={{ mt: 1.5 }}
                              >
                                No items added yet.
                              </Typography>
                            )}
                          </CardContent>
                        </Card>
                      </Grid>
                    );
                  })}
                </Grid>
              </Box>

              <Box
                sx={{
                  display: 'flex',
                  justifyContent: 'flex-end',
                  mt: 3,
                }}
              >
                <Button
                  type="submit"
                  variant="contained"
                  disabled={loading || saving || !date}
                  startIcon={
                    saving ? <CircularProgress size={18} color="inherit" /> : null
                  }
                >
                  {saving ? 'Saving...' : 'Save daily menu'}
                </Button>
              </Box>
            </Box>
          </CardContent>
        </Card>
      </Box>
    </Layout>
  );
}
