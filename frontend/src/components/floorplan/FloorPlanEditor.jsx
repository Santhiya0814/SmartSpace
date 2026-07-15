import React, {
  useState, useRef, useCallback, useEffect, useMemo
} from 'react';
import {
  Stage, Layer, Rect, Text, Line, Arc, Group, Transformer, Circle
} from 'react-konva';
import {
  Box, Typography, Button, Chip, Stack, Tooltip, IconButton,
  CircularProgress, Snackbar, Alert, Divider, TextField,
  Select, MenuItem, FormControlLabel, Switch, Paper, Grid,
  Dialog, DialogTitle, DialogContent, DialogActions,
  FormControl, InputLabel
} from '@mui/material';
import SaveIcon           from '@mui/icons-material/Save';
import DownloadIcon       from '@mui/icons-material/Download';
import DataObjectIcon     from '@mui/icons-material/DataObject';
import PictureAsPdfIcon   from '@mui/icons-material/PictureAsPdf';
import UndoIcon           from '@mui/icons-material/Undo';
import RedoIcon           from '@mui/icons-material/Redo';
import RefreshIcon        from '@mui/icons-material/Refresh';
import AddIcon            from '@mui/icons-material/Add';
import DeleteIcon         from '@mui/icons-material/Delete';
import ContentCopyIcon    from '@mui/icons-material/ContentCopy';
import ContentPasteIcon   from '@mui/icons-material/ContentPaste';
import RotateRightIcon    from '@mui/icons-material/RotateRight';
import ZoomInIcon         from '@mui/icons-material/ZoomIn';
import ZoomOutIcon        from '@mui/icons-material/ZoomOut';
import GridOnIcon         from '@mui/icons-material/GridOn';
import GridOffIcon        from '@mui/icons-material/GridOff';
import FitScreenIcon      from '@mui/icons-material/FitScreen';
import EditIcon          from '@mui/icons-material/Edit';
import WarningAmberIcon   from '@mui/icons-material/WarningAmber';
import LightbulbIcon      from '@mui/icons-material/Lightbulb';
import axiosInstance      from '../../api/axiosInstance';
import { CANVAS_W, CANVAS_H } from './FloorPlanCanvas';

// ─── Constants ────────────────────────────────────────────────────────────────
const GRID_SIZE      = 20;          // px per grid cell
const MIN_ROOM_W     = 60;          // px
const MIN_ROOM_H     = 50;          // px
const PIXELS_PER_FT  = CANVAS_W / 80; // 80 ft plot width → px/ft ratio
const HISTORY_LIMIT  = 30;

// Pixels → real sqft conversion using plot area
const pxToSqft = (widthPx, heightPx, plotArea = 1000) => {
  const ratio = plotArea / (CANVAS_W * CANVAS_H);
  return Math.round(widthPx * heightPx * ratio);
};

// Snap a value to the nearest grid cell
const snap = (val, gridSize = GRID_SIZE) =>
  Math.round(val / gridSize) * gridSize;

// Check if two rooms overlap (with 2px tolerance)
const roomsOverlap = (a, b) => {
  const pad = 2;
  return !(
    a.x + a.width  - pad <= b.x + pad ||
    b.x + b.width  - pad <= a.x + pad ||
    a.y + a.height - pad <= b.y + pad ||
    b.y + b.height - pad <= a.y + pad
  );
};

// Check if room is outside canvas bounds
const isOutOfBounds = (room) =>
  room.x < 0 || room.y < 0 ||
  room.x + room.width  > CANVAS_W ||
  room.y + room.height > CANVAS_H;

// Default room templates for "Add Room"
const ROOM_TEMPLATES = [
  { name: 'Bedroom',        width: 120, height: 100, color: '#E3F2FD', doors: 1, windows: 1 },
  { name: 'Living Room',    width: 160, height: 120, color: '#FFF9C4', doors: 1, windows: 2 },
  { name: 'Kitchen',        width: 100, height: 90,  color: '#F3E5F5', doors: 1, windows: 1 },
  { name: 'Bathroom',       width: 70,  height: 60,  color: '#E0F7FA', doors: 1, windows: 0 },
  { name: 'Dining Room',    width: 120, height: 100, color: '#FBE9E7', doors: 1, windows: 1 },
  { name: 'Study',          width: 100, height: 80,  color: '#E8F5E9', doors: 1, windows: 1 },
  { name: 'Balcony',        width: 100, height: 50,  color: '#F1F8E9', doors: 1, windows: 0 },
  { name: 'Corridor',       width: 160, height: 40,  color: '#ECEFF1', doors: 0, windows: 0 },
  { name: 'Pooja Room',     width: 60,  height: 60,  color: '#FFF3E0', doors: 1, windows: 0 },
  { name: 'Store Room',     width: 60,  height: 60,  color: '#EFEBE9', doors: 1, windows: 0 },
];

// Vastu ideal quadrant per room type (for live vastu scoring)
const VASTU_IDEAL = {
  'Kitchen':        { xMin: CANVAS_W * 0.5, yMax: CANVAS_H * 0.5 },  // SE
  'Master Bedroom': { xMax: CANVAS_W * 0.5, yMin: CANVAS_H * 0.5 },  // SW
  'Pooja Room':     { xMax: CANVAS_W * 0.5, yMax: CANVAS_H * 0.5 },  // NE
  'Living Room':    { xMax: CANVAS_W * 0.5, yMax: CANVAS_H * 0.5 },  // NE/N
  'Bathroom':       { xMin: CANVAS_W * 0.5, yMin: CANVAS_H * 0.5 },  // SE/S
};

// ─── Canvas Sub-components ────────────────────────────────────────────────────

/** Dot-grid background */
const GridLayer = ({ gridSize, width, height }) => {
  const dots = useMemo(() => {
    const pts = [];
    for (let x = gridSize; x < width; x += gridSize)
      for (let y = gridSize; y < height; y += gridSize)
        pts.push({ x, y });
    return pts;
  }, [gridSize, width, height]);
  return (
    <>
      {dots.map((d, i) => (
        <Circle key={i} x={d.x} y={d.y} radius={0.8} fill="#B0BEC5" listening={false} />
      ))}
    </>
  );
};

/** Door swing arc drawn at bottom-left of room */
const DoorArc = ({ x, y, size = 14, swing = 'left' }) => {
  const rotation = swing === 'right' ? -90 : 0;
  return (
    <>
      <Line
        points={[x, y, x + (swing === 'right' ? -size : size), y]}
        stroke="#546E7A" strokeWidth={1.5} listening={false}
      />
      <Arc
        x={x} y={y}
        innerRadius={0} outerRadius={size}
        angle={90} rotation={rotation}
        stroke="#546E7A" strokeWidth={1}
        fill="rgba(84,110,122,0.10)"
        listening={false}
      />
    </>
  );
};

/** Window indicator — thick blue line on wall */
const WindowIndicator = ({ x, y, length = 18, wall = 'top' }) => {
  const pts = wall === 'top' || wall === 'bottom'
    ? [x, y, x + length, y]
    : [x, y, x, y + length];
  return (
    <Line points={pts} stroke="#1565C0" strokeWidth={4} lineCap="round" listening={false} />
  );
};

/** Compass rose */
const Compass = ({ x, y, facing = 'NORTH' }) => {
  const dirs  = ['N', 'E', 'S', 'W'];
  const angles = [0, 90, 180, 270];
  const r = 20;
  const facingChar = (facing || 'N').charAt(0).toUpperCase();
  return (
    <>
      <Circle x={x} y={y} radius={r + 4} fill="rgba(255,255,255,0.7)" listening={false} />
      {dirs.map((d, i) => {
        const rad = (angles[i] - 90) * Math.PI / 180;
        const tx  = x + Math.cos(rad) * r;
        const ty  = y + Math.sin(rad) * r;
        return (
          <Text key={d} x={tx - 5} y={ty - 6}
            text={d} fontSize={10}
            fontStyle={d === facingChar ? 'bold' : 'normal'}
            fill={d === facingChar ? '#D32F2F' : '#78909C'}
            listening={false}
          />
        );
      })}
    </>
  );
};

/** Overlap warning badge */
const OverlapBadge = ({ x, y }) => (
  <>
    <Circle x={x} y={y} radius={8} fill="#F44336" listening={false} />
    <Text x={x - 4} y={y - 6} text="!" fontSize={11} fontStyle="bold" fill="#fff" listening={false} />
  </>
);

// ─── Live Metrics Hook ────────────────────────────────────────────────────────

const useMetrics = (rooms, requirement, initVastu) => {
  return useMemo(() => {
    const plotArea   = requirement?.plotArea || 1000;
    const builtRooms = rooms.filter(r => !['Garden', 'Parking', 'Corridor'].includes(r.name));

    // Areas
    const totalBuiltArea = builtRooms.reduce((s, r) => s + (r.area || 0), 0);
    const carpetArea     = Math.round(totalBuiltArea * 0.85);
    const unusedArea     = Math.max(0, plotArea - totalBuiltArea);

    // Counts
    const bedroomCount  = rooms.filter(r => r.name.toLowerCase().includes('bedroom')).length;
    const bathroomCount = rooms.filter(r => r.name.toLowerCase().includes('bath')).length;
    const kitchenCount  = rooms.filter(r => r.name.toLowerCase().includes('kitchen')).length;
    const hallCount     = rooms.filter(r =>
      r.name.toLowerCase().includes('living') || r.name.toLowerCase().includes('hall')
    ).length;

    // Utilization
    const utilization = Math.min(92, Math.max(30, Math.round((totalBuiltArea / plotArea) * 100)));

    // Ventilation: windows + balcony bonus
    const totalWindows = rooms.reduce((s, r) => s + (r.windows || 0), 0);
    const hasBalcony   = rooms.some(r => r.name === 'Balcony');
    const ventilation  = Math.min(100, 15 + totalWindows * 4 + (hasBalcony ? 15 : 0));

    // Natural light: windows on outer walls (rooms near canvas edges)
    const outerRooms = rooms.filter(r =>
      r.x < 40 || r.y < 40 ||
      r.x + r.width > CANVAS_W - 40 ||
      r.y + r.height > CANVAS_H - 40
    );
    const naturalLight = Math.min(100, 20 + outerRooms.reduce((s, r) => s + (r.windows || 0), 0) * 8);

    // Privacy: bedrooms away from entrance (bottom of canvas = entrance)
    const bedrooms = rooms.filter(r => r.name.toLowerCase().includes('bedroom'));
    const privacyScore = bedrooms.length === 0 ? 50 :
      Math.min(100, Math.round(
        bedrooms.reduce((s, r) => s + (r.y / CANVAS_H) * 100, 0) / bedrooms.length
      ));

    // Accessibility: corridors present, no room isolated
    const hasCorridor    = rooms.some(r => r.name === 'Corridor');
    const accessibility  = Math.min(100, 50 + (hasCorridor ? 25 : 0) + (bathroomCount > 0 ? 15 : 0) + (hallCount > 0 ? 10 : 0));

    // Vastu scoring
    let vastuPoints = initVastu || 50;
    rooms.forEach(r => {
      const ideal = VASTU_IDEAL[r.name];
      if (!ideal) return;
      let ok = true;
      if (ideal.xMin !== undefined && r.x < ideal.xMin) ok = false;
      if (ideal.xMax !== undefined && r.x > ideal.xMax) ok = false;
      if (ideal.yMin !== undefined && r.y < ideal.yMin) ok = false;
      if (ideal.yMax !== undefined && r.y > ideal.yMax) ok = false;
      vastuPoints = Math.min(100, vastuPoints + (ok ? 4 : -4));
    });
    const vastuScore = Math.max(0, Math.min(100, vastuPoints));

    // Cost per sqft estimate (INR)
    const budgetMultiplier = requirement?.budget === 'HIGH' ? 2800 :
                             requirement?.budget === 'MEDIUM' ? 2200 : 1800;
    const constructionCostPerSqft = budgetMultiplier;
    const estimatedCost = Math.round((totalBuiltArea * budgetMultiplier) / 100000); // in Lakhs

    return {
      totalBuiltArea, carpetArea, unusedArea,
      bedroomCount, bathroomCount, kitchenCount, hallCount,
      utilization, ventilation, naturalLight,
      privacyScore, accessibility, vastuScore,
      constructionCostPerSqft, estimatedCost,
    };
  }, [rooms, requirement, initVastu]);
};

// ─── Warnings Hook ────────────────────────────────────────────────────────────

const useWarnings = (rooms) => {
  return useMemo(() => {
    const warnings = [];

    // Overlap detection
    for (let i = 0; i < rooms.length; i++) {
      for (let j = i + 1; j < rooms.length; j++) {
        if (roomsOverlap(rooms[i], rooms[j])) {
          warnings.push({
            type: 'overlap',
            message: `"${rooms[i].name}" overlaps with "${rooms[j].name}"`,
            roomIdx: i,
          });
        }
      }
    }

    // Out-of-bounds detection
    rooms.forEach((r, i) => {
      if (isOutOfBounds(r)) {
        warnings.push({
          type: 'bounds',
          message: `"${r.name}" extends outside the plot boundary`,
          roomIdx: i,
        });
      }
    });

    // Tiny room detection
    rooms.forEach((r, i) => {
      if (r.area > 0 && r.area < 40) {
        warnings.push({
          type: 'size',
          message: `"${r.name}" is very small (${r.area} sqft). Minimum recommended: 40 sqft`,
          roomIdx: i,
        });
      }
    });

    return warnings;
  }, [rooms]);
};

// ─── Smart Suggestions Hook ───────────────────────────────────────────────────

const useSuggestions = (rooms, requirement, metrics) => {
  return useMemo(() => {
    const tips = [];
    const names = rooms.map(r => r.name.toLowerCase());

    if (!names.some(n => n.includes('bathroom')))
      tips.push('Add at least one bathroom for a complete floor plan.');

    if (!names.some(n => n.includes('kitchen')))
      tips.push('A kitchen is missing from the layout.');

    if (metrics.ventilation < 50)
      tips.push('Add more windows or a balcony to improve ventilation.');

    if (metrics.privacyScore < 40)
      tips.push('Move bedrooms away from the entrance for better privacy.');

    if (metrics.vastuScore < 50)
      tips.push('Relocate the kitchen to the South-East for better Vastu compliance.');

    if (metrics.utilization > 88)
      tips.push('Space utilization is very high. Consider reducing room sizes for circulation space.');

    if (metrics.utilization < 45)
      tips.push('Large unused area detected. Consider adding more rooms or a garden.');

    if (!names.some(n => n.includes('corridor')) && rooms.length > 4)
      tips.push('Add a corridor to improve room connectivity and accessibility.');

    if (requirement?.hasParking && !names.some(n => n.includes('parking')))
      tips.push('You requested parking but no parking area is in the layout.');

    if (requirement?.hasGarden && !names.some(n => n.includes('garden')))
      tips.push('You requested a garden but no garden area is in the layout.');

    return tips.slice(0, 5);
  }, [rooms, requirement, metrics]);
};

// ─── Property Panel ───────────────────────────────────────────────────────────

const PropertyPanel = ({ room, index, plotArea, onChange, onDelete, onDuplicate, onRotate }) => {
  if (!room) {
    return (
      <Paper elevation={0} sx={{ p: 2, bgcolor: '#f8f9fa', borderRadius: 2, height: '100%' }}>
        <Typography variant="body2" color="text.secondary" sx={{ textAlign: 'center', mt: 4 }}>
          Select a room to edit its properties
        </Typography>
      </Paper>
    );
  }

  const handleField = (field, raw) => {
    const val = field === 'name' || field === 'color' ? raw : Number(raw);
    if (field === 'name' || field === 'color') {
      onChange(index, { [field]: val });
      return;
    }
    if (isNaN(val) || val <= 0) return;

    if (field === 'width') {
      const newW = Math.max(MIN_ROOM_W, val);
      onChange(index, { width: newW, area: pxToSqft(newW, room.height, plotArea) });
    } else if (field === 'height') {
      const newH = Math.max(MIN_ROOM_H, val);
      onChange(index, { height: newH, area: pxToSqft(room.width, newH, plotArea) });
    } else if (field === 'area') {
      // Back-calculate width keeping aspect ratio
      const ratio  = room.width / room.height;
      const newH   = Math.round(Math.sqrt(val / ratio * (CANVAS_W * CANVAS_H) / plotArea));
      const newW   = Math.round(newH * ratio);
      onChange(index, { width: Math.max(MIN_ROOM_W, newW), height: Math.max(MIN_ROOM_H, newH), area: val });
    } else if (field === 'x') {
      onChange(index, { x: Math.max(0, Math.min(CANVAS_W - room.width, val)) });
    } else if (field === 'y') {
      onChange(index, { y: Math.max(0, Math.min(CANVAS_H - room.height, val)) });
    } else if (field === 'doors') {
      onChange(index, { doors: Math.max(0, Math.min(4, val)) });
    } else if (field === 'windows') {
      onChange(index, { windows: Math.max(0, Math.min(6, val)) });
    }
  };

  const rotations = [0, 90, 180, 270];

  return (
    <Paper elevation={0} sx={{ p: 2, bgcolor: '#f8f9fa', borderRadius: 2 }}>
      <Typography variant="subtitle2" fontWeight={700} sx={{ mb: 1.5 }}>
        Properties
      </Typography>

      {/* Name */}
      <TextField
        label="Room Name" size="small" fullWidth
        value={room.name}
        onChange={e => handleField('name', e.target.value)}
        sx={{ mb: 1.5 }}
      />

      {/* Dimensions */}
      <Grid container spacing={1} sx={{ mb: 1.5 }}>
        <Grid item xs={6}>
          <TextField label="Width (px)" size="small" fullWidth type="number"
            value={room.width}
            onChange={e => handleField('width', e.target.value)}
          />
        </Grid>
        <Grid item xs={6}>
          <TextField label="Height (px)" size="small" fullWidth type="number"
            value={room.height}
            onChange={e => handleField('height', e.target.value)}
          />
        </Grid>
        <Grid item xs={12}>
          <TextField label="Area (sqft)" size="small" fullWidth type="number"
            value={room.area}
            onChange={e => handleField('area', e.target.value)}
          />
        </Grid>
      </Grid>

      {/* Position */}
      <Grid container spacing={1} sx={{ mb: 1.5 }}>
        <Grid item xs={6}>
          <TextField label="X (px)" size="small" fullWidth type="number"
            value={room.x}
            onChange={e => handleField('x', e.target.value)}
          />
        </Grid>
        <Grid item xs={6}>
          <TextField label="Y (px)" size="small" fullWidth type="number"
            value={room.y}
            onChange={e => handleField('y', e.target.value)}
          />
        </Grid>
      </Grid>

      {/* Doors & Windows */}
      <Grid container spacing={1} sx={{ mb: 1.5 }}>
        <Grid item xs={6}>
          <TextField label="Doors" size="small" fullWidth type="number"
            value={room.doors || 0}
            onChange={e => handleField('doors', e.target.value)}
            inputProps={{ min: 0, max: 4 }}
          />
        </Grid>
        <Grid item xs={6}>
          <TextField label="Windows" size="small" fullWidth type="number"
            value={room.windows || 0}
            onChange={e => handleField('windows', e.target.value)}
            inputProps={{ min: 0, max: 6 }}
          />
        </Grid>
      </Grid>

      {/* Color */}
      <Box sx={{ mb: 1.5 }}>
        <Typography variant="caption" color="text.secondary">Room Color</Typography>
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mt: 0.5 }}>
          <input
            type="color"
            value={room.color || '#E3F2FD'}
            onChange={e => handleField('color', e.target.value)}
            style={{ width: 36, height: 28, border: 'none', cursor: 'pointer', borderRadius: 4 }}
          />
          <Typography variant="caption">{room.color || '#E3F2FD'}</Typography>
        </Box>
      </Box>

      {/* Rotation */}
      <Box sx={{ mb: 2 }}>
        <Typography variant="caption" color="text.secondary">Rotation</Typography>
        <Stack direction="row" spacing={0.5} sx={{ mt: 0.5 }}>
          {rotations.map(deg => (
            <Button
              key={deg}
              size="small"
              variant={room.rotation === deg ? 'contained' : 'outlined'}
              onClick={() => onRotate(index, deg)}
              sx={{ minWidth: 40, px: 0.5, fontSize: 11 }}
            >
              {deg}°
            </Button>
          ))}
        </Stack>
      </Box>

      {/* Real-world dimensions display */}
      {room.widthFt && room.heightFt && (
        <Box sx={{ mb: 1.5, p: 1, bgcolor: '#e8f5e9', borderRadius: 1 }}>
          <Typography variant="caption" color="success.dark">
            Real size: {room.widthFt}ft × {room.heightFt}ft
          </Typography>
        </Box>
      )}

      <Divider sx={{ my: 1.5 }} />

      {/* Actions */}
      <Stack direction="row" spacing={1}>
        <Tooltip title="Duplicate room">
          <IconButton size="small" onClick={() => onDuplicate(index)} color="primary">
            <ContentCopyIcon fontSize="small" />
          </IconButton>
        </Tooltip>
        <Tooltip title="Delete room">
          <IconButton size="small" onClick={() => onDelete(index)} color="error">
            <DeleteIcon fontSize="small" />
          </IconButton>
        </Tooltip>
      </Stack>
    </Paper>
  );
};

// ─── Metrics Panel ────────────────────────────────────────────────────────────

const MetricRow = ({ label, value, unit = '%', color = '#1976d2' }) => (
  <Box sx={{ mb: 1 }}>
    <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 0.3 }}>
      <Typography variant="caption" color="text.secondary">{label}</Typography>
      <Typography variant="caption" fontWeight={700} color={color}>
        {value}{unit}
      </Typography>
    </Box>
    {unit === '%' && (
      <Box sx={{ height: 5, bgcolor: '#e0e0e0', borderRadius: 3 }}>
        <Box sx={{
          height: '100%', width: `${Math.min(100, value)}%`,
          bgcolor: color, borderRadius: 3,
          transition: 'width 0.4s ease'
        }} />
      </Box>
    )}
  </Box>
);

const MetricsPanel = ({ metrics, warnings, suggestions }) => (
  <Paper elevation={0} sx={{ p: 2, bgcolor: '#f8f9fa', borderRadius: 2 }}>
    <Typography variant="subtitle2" fontWeight={700} sx={{ mb: 1.5 }}>
      Live Metrics
    </Typography>

    <MetricRow label="Space Utilization"  value={metrics.utilization}   color="#1976d2" />
    <MetricRow label="Ventilation"        value={metrics.ventilation}   color="#388e3c" />
    <MetricRow label="Natural Light"      value={metrics.naturalLight}  color="#f57c00" />
    <MetricRow label="Vastu Score"        value={metrics.vastuScore}    color="#7b1fa2" />
    <MetricRow label="Privacy"            value={metrics.privacyScore}  color="#0288d1" />
    <MetricRow label="Accessibility"      value={metrics.accessibility} color="#00796b" />

    <Divider sx={{ my: 1.5 }} />

    <Typography variant="caption" color="text.secondary" display="block">Built-up Area</Typography>
    <Typography variant="body2" fontWeight={600}>{metrics.totalBuiltArea} sqft</Typography>

    <Typography variant="caption" color="text.secondary" display="block" sx={{ mt: 0.5 }}>Carpet Area</Typography>
    <Typography variant="body2" fontWeight={600}>{metrics.carpetArea} sqft</Typography>

    <Typography variant="caption" color="text.secondary" display="block" sx={{ mt: 0.5 }}>Unused Plot Area</Typography>
    <Typography variant="body2" fontWeight={600}>{metrics.unusedArea} sqft</Typography>

    <Typography variant="caption" color="text.secondary" display="block" sx={{ mt: 0.5 }}>Est. Cost</Typography>
    <Typography variant="body2" fontWeight={600}>₹{metrics.estimatedCost}L</Typography>

    <Typography variant="caption" color="text.secondary" display="block" sx={{ mt: 0.5 }}>Cost/sqft</Typography>
    <Typography variant="body2" fontWeight={600}>₹{metrics.constructionCostPerSqft}</Typography>

    <Divider sx={{ my: 1.5 }} />

    {/* Room counts */}
    <Stack direction="row" flexWrap="wrap" gap={0.5} sx={{ mb: 1.5 }}>
      {metrics.bedroomCount  > 0 && <Chip label={`${metrics.bedroomCount} Bed`}  size="small" />}
      {metrics.bathroomCount > 0 && <Chip label={`${metrics.bathroomCount} Bath`} size="small" />}
      {metrics.kitchenCount  > 0 && <Chip label={`${metrics.kitchenCount} Kitchen`} size="small" />}
      {metrics.hallCount     > 0 && <Chip label={`${metrics.hallCount} Hall`}    size="small" />}
    </Stack>

    {/* Warnings */}
    {warnings.length > 0 && (
      <>
        <Typography variant="caption" fontWeight={700} color="error" sx={{ display: 'flex', alignItems: 'center', gap: 0.5 }}>
          <WarningAmberIcon sx={{ fontSize: 14 }} /> Warnings
        </Typography>
        {warnings.map((w, i) => (
          <Typography key={i} variant="caption" color="error" display="block" sx={{ mt: 0.3, pl: 1 }}>
            • {w.message}
          </Typography>
        ))}
        <Box sx={{ mb: 1 }} />
      </>
    )}

    {/* Suggestions */}
    {suggestions.length > 0 && (
      <>
        <Typography variant="caption" fontWeight={700} color="primary" sx={{ display: 'flex', alignItems: 'center', gap: 0.5 }}>
          <LightbulbIcon sx={{ fontSize: 14 }} /> Suggestions
        </Typography>
        {suggestions.map((s, i) => (
          <Typography key={i} variant="caption" color="text.secondary" display="block" sx={{ mt: 0.3, pl: 1 }}>
            • {s}
          </Typography>
        ))}
      </>
    )}
  </Paper>
);

// ─── Add Room Dialog ──────────────────────────────────────────────────────────

const AddRoomDialog = ({ open, onClose, onAdd }) => {
  const [selected, setSelected] = useState(0);
  const [customName, setCustomName] = useState('');

  const handleAdd = () => {
    const tpl = ROOM_TEMPLATES[selected];
    onAdd({
      ...tpl,
      name: customName.trim() || tpl.name,
      x: snap(80), y: snap(80),
      area: pxToSqft(tpl.width, tpl.height, 1000),
      rotation: 0,
      widthFt: 0, heightFt: 0,
      wallThickness: 6, floorType: 'Tile',
      ceilingHeight: 10, locked: false, zIndex: 0,
    });
    setCustomName('');
    onClose();
  };

  return (
    <Dialog open={open} onClose={onClose} maxWidth="xs" fullWidth>
      <DialogTitle>Add Room</DialogTitle>
      <DialogContent>
        <Select
          fullWidth size="small" value={selected}
          onChange={e => setSelected(e.target.value)}
          sx={{ mb: 2, mt: 1 }}
        >
          {ROOM_TEMPLATES.map((t, i) => (
            <MenuItem key={i} value={i}>{t.name}</MenuItem>
          ))}
        </Select>
        <TextField
          label="Custom name (optional)" size="small" fullWidth
          value={customName}
          onChange={e => setCustomName(e.target.value)}
          placeholder={ROOM_TEMPLATES[selected].name}
        />
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose}>Cancel</Button>
        <Button onClick={handleAdd} variant="contained">Add</Button>
      </DialogActions>
    </Dialog>
  );
};

// ─── Main FloorPlanEditor Component ──────────────────────────────────────────

const FloorPlanEditor = ({
  initialRooms      = [],
  savedDesignId,
  recommendationId,
  requirement,
  vastuScore: initVastu       = 0,
  ventilationScore: initVent  = 0,
  spaceUtilization: initUtil  = 0,
  facingDirection             = 'NORTH',
  onRoomsChange,              // optional callback → keeps 3D view in sync
}) => {

  // ── Core state ─────────────────────────────────────────────────────────
  const [rooms,       setRooms]       = useState(() => initialRooms.map(r => ({ ...r })));
  const [past,        setPast]        = useState([]);   // undo stack
  const [future,      setFuture]      = useState([]);   // redo stack
  const [selectedId,  setSelectedId]  = useState(null); // index of selected room
  const [clipboard,   setClipboard]   = useState(null); // copied room
  const [snapEnabled, setSnapEnabled] = useState(true);
  const [gridSize,    setGridSize]    = useState(GRID_SIZE);
  const [showGrid,    setShowGrid]    = useState(true);
  const [zoom,        setZoom]        = useState(1);
  const [stagePos,    setStagePos]    = useState({ x: 0, y: 0 });
  const [addDialogOpen, setAddDialogOpen] = useState(false);
  const [reqState,    setReqState]    = useState(() => requirement ? { ...requirement } : {});
  const [reqDialogOpen, setReqDialogOpen] = useState(false);
  const [saving,      setSaving]      = useState(false);
  const [recalculating, setRecalculating] = useState(false);
  const [snackbar,    setSnackbar]    = useState({ open: false, message: '', severity: 'success' });

  const stageRef       = useRef(null);
  const transformerRef = useRef(null);
  const nodeRefs       = useRef({});
  const fileInputRef   = useRef(null);

  // Sync reqState when requirement prop changes
  useEffect(() => {
    if (requirement) {
      setReqState(prev => ({ ...prev, ...requirement }));
    }
  }, [requirement]);

  // ── Derived state ───────────────────────────────────────────────────────
  const metrics     = useMetrics(rooms, reqState, initVastu);
  const warnings    = useWarnings(rooms);
  const suggestions = useSuggestions(rooms, reqState, metrics);
  const selectedRoom = selectedId !== null ? rooms[selectedId] : null;

  // Notify parent (3D view) whenever rooms change
  useEffect(() => {
    onRoomsChange?.(rooms);
  }, [rooms, onRoomsChange]);

  // ── History helpers ─────────────────────────────────────────────────────
  const commit = useCallback((nextRooms) => {
    setPast(p => [...p.slice(-(HISTORY_LIMIT - 1)), rooms.map(r => ({ ...r }))]);
    setFuture([]);
    setRooms(nextRooms);
  }, [rooms]);

  const handleUndo = useCallback(() => {
    if (past.length === 0) return;
    setFuture(f => [rooms.map(r => ({ ...r })), ...f.slice(0, HISTORY_LIMIT - 1)]);
    setRooms(past[past.length - 1]);
    setPast(p => p.slice(0, -1));
    setSelectedId(null);
  }, [past, rooms]);

  const handleRedo = useCallback(() => {
    if (future.length === 0) return;
    setPast(p => [...p.slice(-(HISTORY_LIMIT - 1)), rooms.map(r => ({ ...r }))]);
    setRooms(future[0]);
    setFuture(f => f.slice(1));
    setSelectedId(null);
  }, [future, rooms]);

  // ── Transformer sync ────────────────────────────────────────────────────
  useEffect(() => {
    if (!transformerRef.current) return;
    if (selectedId === null) {
      transformerRef.current.nodes([]);
      return;
    }
    const node = nodeRefs.current[selectedId];
    if (node) transformerRef.current.nodes([node]);
    else transformerRef.current.nodes([]);
    transformerRef.current.getLayer()?.batchDraw();
  }, [selectedId, rooms]);

  // ── Keyboard shortcuts ──────────────────────────────────────────────────
  useEffect(() => {
    const onKey = (e) => {
      const tag = document.activeElement?.tagName;
      if (tag === 'INPUT' || tag === 'TEXTAREA') return;

      if ((e.ctrlKey || e.metaKey) && e.key === 'z') { e.preventDefault(); handleUndo(); }
      if ((e.ctrlKey || e.metaKey) && e.key === 'y') { e.preventDefault(); handleRedo(); }
      if ((e.ctrlKey || e.metaKey) && e.key === 'c') {
        e.preventDefault();
        if (selectedId !== null) setClipboard({ ...rooms[selectedId] });
      }
      if ((e.ctrlKey || e.metaKey) && e.key === 'v') {
        e.preventDefault();
        if (clipboard) handlePaste();
      }
      if (e.key === 'Delete' || e.key === 'Backspace') {
        if (selectedId !== null) { e.preventDefault(); handleDeleteRoom(selectedId); }
      }
      if (e.key === 'Escape') setSelectedId(null);
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [handleUndo, handleRedo, selectedId, rooms, clipboard]);

  // ── Room CRUD ───────────────────────────────────────────────────────────
  const handleAddRoom = useCallback((roomData) => {
    commit([...rooms, { ...roomData, area: pxToSqft(roomData.width, roomData.height, reqState?.plotArea || 1000) }]);
    setSelectedId(rooms.length);
  }, [rooms, commit, reqState]);

  const handleDeleteRoom = useCallback((idx) => {
    commit(rooms.filter((_, i) => i !== idx));
    setSelectedId(null);
  }, [rooms, commit]);

  const handleDuplicateRoom = useCallback((idx) => {
    const src = rooms[idx];
    const copy = {
      ...src,
      x: snap(src.x + gridSize * 2),
      y: snap(src.y + gridSize * 2),
    };
    commit([...rooms, copy]);
    setSelectedId(rooms.length);
  }, [rooms, commit, gridSize]);

  const handlePaste = useCallback(() => {
    if (!clipboard) return;
    const copy = {
      ...clipboard,
      x: snap(clipboard.x + gridSize * 2),
      y: snap(clipboard.y + gridSize * 2),
    };
    commit([...rooms, copy]);
    setSelectedId(rooms.length);
  }, [clipboard, rooms, commit, gridSize]);

  // ── Property panel change ───────────────────────────────────────────────
  const handlePropertyChange = useCallback((idx, changes) => {
    commit(rooms.map((r, i) => i === idx ? { ...r, ...changes } : r));
  }, [rooms, commit]);

  // ── Rotate ─────────────────────────────────────────────────────────────
  const handleRotate = useCallback((idx, deg) => {
    commit(rooms.map((r, i) => {
      if (i !== idx) return r;
      // Swap width/height for 90/270 degree rotations
      const shouldSwap = (deg === 90 || deg === 270) && (r.rotation === 0 || r.rotation === 180);
      const newW = shouldSwap ? r.height : r.width;
      const newH = shouldSwap ? r.width  : r.height;
      return {
        ...r,
        rotation: deg,
        width: newW, height: newH,
        area: pxToSqft(newW, newH, reqState?.plotArea || 1000),
      };
    }));
  }, [rooms, commit, reqState]);

  // ── Drag ───────────────────────────────────────────────────────────────
  const handleDragEnd = useCallback((idx, e) => {
    const rawX = e.target.x();
    const rawY = e.target.y();
    const x = snapEnabled ? snap(rawX, gridSize) : Math.round(rawX);
    const y = snapEnabled ? snap(rawY, gridSize) : Math.round(rawY);
    // Clamp to canvas
    const room = rooms[idx];
    const cx = Math.max(0, Math.min(CANVAS_W - room.width,  x));
    const cy = Math.max(0, Math.min(CANVAS_H - room.height, y));
    e.target.x(cx);
    e.target.y(cy);
    commit(rooms.map((r, i) => i === idx ? { ...r, x: cx, y: cy } : r));
  }, [rooms, commit, snapEnabled, gridSize]);

  // ── Resize (Transformer) ────────────────────────────────────────────────
  const handleTransformEnd = useCallback((idx, e) => {
    const node   = e.target;
    const scaleX = node.scaleX();
    const scaleY = node.scaleY();
    const rawRot = node.rotation();
    node.scaleX(1);
    node.scaleY(1);
    node.rotation(0); // Reset visual rotation

    // Snap rotation to 90 deg increments
    const snappedRot = (Math.round(rawRot / 90) * 90 % 360 + 360) % 360;

    const rawW = node.width()  * scaleX;
    const rawH = node.height() * scaleY;
    const newW = snapEnabled ? snap(Math.max(MIN_ROOM_W, rawW), gridSize) : Math.max(MIN_ROOM_W, Math.round(rawW));
    const newH = snapEnabled ? snap(Math.max(MIN_ROOM_H, rawH), gridSize) : Math.max(MIN_ROOM_H, Math.round(rawH));
    const newX = snapEnabled ? snap(node.x(), gridSize) : Math.round(node.x());
    const newY = snapEnabled ? snap(node.y(), gridSize) : Math.round(node.y());

    const currentRot = rooms[idx].rotation || 0;
    const diffRot = (snappedRot - currentRot + 360) % 360;
    const shouldSwap = (diffRot === 90 || diffRot === 270);
    const finalW = shouldSwap ? newH : newW;
    const finalH = shouldSwap ? newW : newH;

    commit(rooms.map((r, i) => i === idx ? {
      ...r,
      x: Math.max(0, newX), y: Math.max(0, newY),
      width: finalW, height: finalH,
      rotation: snappedRot,
      area: pxToSqft(finalW, finalH, reqState?.plotArea || 1000),
    } : r));
  }, [rooms, commit, snapEnabled, gridSize, reqState]);

  // ── Zoom & Pan ──────────────────────────────────────────────────────────
  const handleWheel = useCallback((e) => {
    e.evt.preventDefault();
    const stage    = stageRef.current;
    const oldScale = zoom;
    const pointer  = stage.getPointerPosition();
    const scaleBy  = 1.08;
    const newScale = e.evt.deltaY < 0
      ? Math.min(3, oldScale * scaleBy)
      : Math.max(0.3, oldScale / scaleBy);

    const mousePointTo = {
      x: (pointer.x - stagePos.x) / oldScale,
      y: (pointer.y - stagePos.y) / oldScale,
    };
    setZoom(newScale);
    setStagePos({
      x: pointer.x - mousePointTo.x * newScale,
      y: pointer.y - mousePointTo.y * newScale,
    });
  }, [zoom, stagePos]);

  const handleZoomIn  = () => setZoom(z => Math.min(3, +(z * 1.2).toFixed(2)));
  const handleZoomOut = () => setZoom(z => Math.max(0.3, +(z / 1.2).toFixed(2)));
  const handleResetView = () => { setZoom(1); setStagePos({ x: 0, y: 0 }); };

  // ── Save layout to MongoDB ──────────────────────────────────────────────
  const handleSaveLayout = async () => {
    if (!savedDesignId) {
      setSnackbar({ open: true, message: 'Save the design first, then edit the layout.', severity: 'warning' });
      return;
    }
    setSaving(true);
    try {
      const token = localStorage.getItem('token');
      await axiosInstance.put(
        `/api/saved/${savedDesignId}/layout`,
        {
          rooms,
          vastuScore:             metrics.vastuScore,
          ventilationScore:       metrics.ventilation,
          spaceUtilization:       metrics.utilization,
          naturalLightScore:      metrics.naturalLight,
          privacyScore:           metrics.privacyScore,
          accessibilityScore:     metrics.accessibility,
          constructionCostPerSqft: metrics.constructionCostPerSqft,
        },
        { headers: { Authorization: `Bearer ${token}` } }
      );
      setSnackbar({ open: true, message: 'Layout saved to your designs!', severity: 'success' });
    } catch {
      setSnackbar({ open: true, message: 'Failed to save layout.', severity: 'error' });
    } finally {
      setSaving(false);
    }
  };

  // ── Recalculate from backend ────────────────────────────────────────────
  const handleRecalculate = async () => {
    if (!reqState) return;
    setRecalculating(true);
    try {
      const token = localStorage.getItem('token');
      const res   = await axiosInstance.post('/api/recommendation', reqState, {
        headers: { Authorization: `Bearer ${token}` }
      });
      const recs = res.data?.data;
      if (recs?.length > 0) {
        const match = recommendationId
          ? recs.find(r => r.id === recommendationId) || recs[0]
          : recs[0];
        if (match.rooms?.length > 0) {
          commit(match.rooms.map(r => ({ ...r })));
          setSnackbar({ open: true, message: 'Layout regenerated from your requirements.', severity: 'success' });
        }
      }
    } catch {
      setSnackbar({ open: true, message: 'Recalculation failed.', severity: 'error' });
    } finally {
      setRecalculating(false);
    }
  };

  // ── Export ──────────────────────────────────────────────────────────────
  const handleExportPNG = () => {
    if (!stageRef.current) return;
    const uri = stageRef.current.toDataURL({ pixelRatio: 2 });
    Object.assign(document.createElement('a'), { download: 'floor-plan.png', href: uri }).click();
  };

  const handleExportPDF = () => {
    if (!stageRef.current) return;
    const uri = stageRef.current.toDataURL({ pixelRatio: 2 });
    const win = window.open('', '_blank');
    win.document.write(
      `<html><head><title>Floor Plan</title>
       <style>body{margin:0;display:flex;justify-content:center;align-items:center;height:100vh;}
       img{max-width:100%;}</style></head>
       <body><img src="${uri}" onload="window.print();window.close()"/></body></html>`
    );
    win.document.close();
  };

  const handleExportJSON = () => {
    const payload = {
      exportedAt: new Date().toISOString(),
      requirement: reqState,
      facingDirection: reqState?.facingDirection || 'NORTH',
      rooms,
      metrics,
    };
    const blob = new Blob([JSON.stringify(payload, null, 2)], { type: 'application/json' });
    const url  = URL.createObjectURL(blob);
    Object.assign(document.createElement('a'), { download: 'floor-plan.json', href: url }).click();
    URL.revokeObjectURL(url);
  };

  const handleImportJSON = (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = (ev) => {
      try {
        const data = JSON.parse(ev.target.result);
        const imported = data.rooms || data; // support both wrapped and bare arrays
        if (Array.isArray(imported) && imported.length > 0) {
          commit(imported);
          setSnackbar({ open: true, message: 'Floor plan imported successfully.', severity: 'success' });
        } else {
          setSnackbar({ open: true, message: 'Invalid JSON: no rooms found.', severity: 'error' });
        }
      } catch {
        setSnackbar({ open: true, message: 'Failed to parse JSON file.', severity: 'error' });
      }
    };
    reader.readAsText(file);
    e.target.value = '';
  };

  // ── Render ──────────────────────────────────────────────────────────────
  return (
    <Box sx={{ display: 'flex', flexDirection: 'column', gap: 1 }}>

      {/* ── Toolbar ── */}
      <Paper elevation={1} sx={{ p: 1 }}>
        <Stack direction="row" flexWrap="wrap" gap={0.5} alignItems="center">

          {/* Add / Delete / Duplicate */}
          <Tooltip title="Add Room (A)">
            <Button size="small" startIcon={<AddIcon />} variant="outlined"
              onClick={() => setAddDialogOpen(true)}>Room</Button>
          </Tooltip>
          <Tooltip title="Delete selected (Del)">
            <span>
              <IconButton size="small" disabled={selectedId === null}
                onClick={() => handleDeleteRoom(selectedId)} color="error">
                <DeleteIcon fontSize="small" />
              </IconButton>
            </span>
          </Tooltip>
          <Tooltip title="Duplicate selected (Ctrl+C → Ctrl+V)">
            <span>
              <IconButton size="small" disabled={selectedId === null}
                onClick={() => handleDuplicateRoom(selectedId)} color="primary">
                <ContentCopyIcon fontSize="small" />
              </IconButton>
            </span>
          </Tooltip>
          <Tooltip title="Paste (Ctrl+V)">
            <span>
              <IconButton size="small" disabled={!clipboard}
                onClick={handlePaste} color="primary">
                <ContentPasteIcon fontSize="small" />
              </IconButton>
            </span>
          </Tooltip>

          <Divider orientation="vertical" flexItem sx={{ mx: 0.5 }} />

          {/* Rotate */}
          <Tooltip title="Rotate 90° clockwise">
            <span>
              <IconButton size="small" disabled={selectedId === null}
                onClick={() => {
                  const cur = rooms[selectedId]?.rotation || 0;
                  handleRotate(selectedId, (cur + 90) % 360);
                }}>
                <RotateRightIcon fontSize="small" />
              </IconButton>
            </span>
          </Tooltip>

          <Divider orientation="vertical" flexItem sx={{ mx: 0.5 }} />

          {/* Undo / Redo */}
          <Tooltip title="Undo (Ctrl+Z)">
            <span>
              <IconButton size="small" disabled={past.length === 0} onClick={handleUndo}>
                <UndoIcon fontSize="small" />
              </IconButton>
            </span>
          </Tooltip>
          <Tooltip title="Redo (Ctrl+Y)">
            <span>
              <IconButton size="small" disabled={future.length === 0} onClick={handleRedo}>
                <RedoIcon fontSize="small" />
              </IconButton>
            </span>
          </Tooltip>

          <Divider orientation="vertical" flexItem sx={{ mx: 0.5 }} />

          {/* Zoom */}
          <Tooltip title="Zoom In">
            <IconButton size="small" onClick={handleZoomIn}><ZoomInIcon fontSize="small" /></IconButton>
          </Tooltip>
          <Typography variant="caption" sx={{ minWidth: 36, textAlign: 'center' }}>
            {Math.round(zoom * 100)}%
          </Typography>
          <Tooltip title="Zoom Out">
            <IconButton size="small" onClick={handleZoomOut}><ZoomOutIcon fontSize="small" /></IconButton>
          </Tooltip>
          <Tooltip title="Reset View">
            <IconButton size="small" onClick={handleResetView}><FitScreenIcon fontSize="small" /></IconButton>
          </Tooltip>

          <Divider orientation="vertical" flexItem sx={{ mx: 0.5 }} />

          {/* Snap grid toggle */}
          <Tooltip title={snapEnabled ? 'Snap ON — click to disable' : 'Snap OFF — click to enable'}>
            <IconButton size="small" onClick={() => setSnapEnabled(s => !s)}
              color={snapEnabled ? 'primary' : 'default'}>
              {snapEnabled ? <GridOnIcon fontSize="small" /> : <GridOffIcon fontSize="small" />}
            </IconButton>
          </Tooltip>
          <Tooltip title={showGrid ? 'Hide grid' : 'Show grid'}>
            <IconButton size="small" onClick={() => setShowGrid(s => !s)}>
              <GridOnIcon fontSize="small" sx={{ opacity: showGrid ? 1 : 0.3 }} />
            </IconButton>
          </Tooltip>

          <Divider orientation="vertical" flexItem sx={{ mx: 0.5 }} />

          {/* Recalculate */}
          <Tooltip title="Regenerate layout from requirements">
            <span>
              <Button size="small"
                startIcon={recalculating ? <CircularProgress size={12} /> : <RefreshIcon />}
                onClick={handleRecalculate} disabled={recalculating || !reqState}
                variant="outlined">
                Recalc
              </Button>
            </span>
          </Tooltip>
          <Tooltip title="Edit House Requirements">
            <Button size="small" startIcon={<EditIcon />} onClick={() => setReqDialogOpen(true)} variant="outlined">
              Edit Req
            </Button>
          </Tooltip>

          <Divider orientation="vertical" flexItem sx={{ mx: 0.5 }} />

          {/* Export */}
          <Tooltip title="Export PNG"><IconButton size="small" onClick={handleExportPNG}><DownloadIcon fontSize="small" /></IconButton></Tooltip>
          <Tooltip title="Export PDF"><IconButton size="small" onClick={handleExportPDF}><PictureAsPdfIcon fontSize="small" /></IconButton></Tooltip>
          <Tooltip title="Export JSON"><IconButton size="small" onClick={handleExportJSON}><DataObjectIcon fontSize="small" /></IconButton></Tooltip>
          <Tooltip title="Import JSON">
            <IconButton size="small" onClick={() => fileInputRef.current?.click()}>
              <DataObjectIcon fontSize="small" sx={{ transform: 'scaleX(-1)' }} />
            </IconButton>
          </Tooltip>
          <input ref={fileInputRef} type="file" accept=".json" hidden onChange={handleImportJSON} />

          <Box sx={{ flex: 1 }} />

          {/* Save */}
          <Button
            size="small" variant="contained"
            startIcon={saving ? <CircularProgress size={12} color="inherit" /> : <SaveIcon />}
            onClick={handleSaveLayout} disabled={saving}
          >
            Save
          </Button>
        </Stack>
      </Paper>

      {/* ── Hint bar ── */}
      <Typography variant="caption" color="text.secondary">
        Click to select · Drag to move · Handles to resize · Scroll to zoom · {snapEnabled ? `Snap ${gridSize}px ON` : 'Snap OFF'} · Del to delete · Ctrl+Z/Y undo/redo
      </Typography>

      {/* ── Main layout: canvas + side panels ── */}
      <Box sx={{ display: 'flex', gap: 1.5, alignItems: 'flex-start' }}>

        {/* Canvas */}
        <Box sx={{
          border: '2px solid #90A4AE', borderRadius: 2,
          overflow: 'hidden', bgcolor: '#ECEFF1', flex: '0 0 auto',
          cursor: 'grab',
        }}>
          <Stage
            ref={stageRef}
            width={CANVAS_W}
            height={CANVAS_H}
            scaleX={zoom}
            scaleY={zoom}
            x={stagePos.x}
            y={stagePos.y}
            draggable={selectedId === null}
            onDragEnd={e => setStagePos({ x: e.target.x(), y: e.target.y() })}
            onWheel={handleWheel}
            onMouseDown={e => { if (e.target === e.target.getStage()) setSelectedId(null); }}
          >
            <Layer>
              {/* Background */}
              <Rect x={0} y={0} width={CANVAS_W} height={CANVAS_H} fill="#F5F5F0" />

              {/* Grid */}
              {showGrid && <GridLayer gridSize={gridSize} width={CANVAS_W} height={CANVAS_H} />}

              {/* Plot boundary */}
              <Rect x={4} y={4} width={CANVAS_W - 8} height={CANVAS_H - 8}
                fill="transparent" stroke="#B0BEC5" strokeWidth={2} dash={[6, 3]} />

              {/* Rooms */}
              {rooms.map((room, i) => {
                const isSelected = selectedId === i;
                const hasOverlap = warnings.some(w => w.type === 'overlap' && w.roomIdx === i);
                const outOfBounds = isOutOfBounds(room);

                return (
                  <Group
                    key={`room-${i}`}
                    ref={node => { nodeRefs.current[i] = node; }}
                    x={room.x} y={room.y}
                    draggable={!room.locked}
                    onDragEnd={e => handleDragEnd(i, e)}
                    onTransformEnd={e => handleTransformEnd(i, e)}
                    onClick={() => setSelectedId(i)}
                    onTap={() => setSelectedId(i)}
                  >
                    {/* Room body */}
                    <Rect
                      width={room.width} height={room.height}
                      fill={room.color || '#E3F2FD'}
                      stroke={outOfBounds ? '#F44336' : isSelected ? '#1565C0' : '#455A64'}
                      strokeWidth={isSelected ? 2.5 : room.name === 'Corridor' ? 0.5 : 1.5}
                      opacity={room.name === 'Corridor' ? 0.6 : 1}
                      shadowEnabled={isSelected}
                      shadowColor="#1565C0" shadowBlur={12} shadowOpacity={0.3}
                    />

                    {/* Door arcs */}
                    {(room.doors || 0) > 0 && !['Corridor', 'Garden', 'Parking'].includes(room.name) && (
                      <DoorArc x={6} y={room.height - 6} size={14} swing="left" />
                    )}
                    {(room.doors || 0) > 1 && (
                      <DoorArc x={room.width - 6} y={room.height - 6} size={14} swing="right" />
                    )}

                    {/* Window indicators */}
                    {(room.windows || 0) > 0 && !['Corridor', 'Parking'].includes(room.name) &&
                      Array.from({ length: Math.min(room.windows, 3) }).map((_, wi) => {
                        const positions = [0.25, 0.55, 0.75];
                        const wx = room.width * positions[wi];
                        return (
                          <WindowIndicator key={wi} x={wx} y={0} length={16} wall="top" />
                        );
                      })
                    }

                    {/* Room name */}
                    <Text
                      x={4} y={room.height / 2 - 12}
                      width={room.width - 8}
                      text={room.name}
                      fontSize={room.width < 90 || room.height < 70 ? 9 : 11}
                      fontStyle="bold" fill="#263238" align="center" wrap="word"
                      listening={false}
                    />
                    {/* Area */}
                    <Text
                      x={4} y={room.height / 2 + 2}
                      width={room.width - 8}
                      text={`${room.area} sqft`}
                      fontSize={room.width < 90 ? 8 : 9}
                      fill="#546E7A" align="center"
                      listening={false}
                    />
                    {/* Real-world ft label */}
                    {room.widthFt > 0 && room.heightFt > 0 && (
                      <Text
                        x={4} y={room.height / 2 + 14}
                        width={room.width - 8}
                        text={`${room.widthFt}×${room.heightFt}ft`}
                        fontSize={8} fill="#78909C" align="center"
                        listening={false}
                      />
                    )}

                    {/* Overlap warning badge */}
                    {hasOverlap && <OverlapBadge x={room.width - 10} y={10} />}
                  </Group>
                );
              })}

              {/* Transformer */}
              <Transformer
                ref={transformerRef}
                rotateEnabled={true}
                boundBoxFunc={(_, newBox) => ({
                  ...newBox,
                  width:  Math.max(MIN_ROOM_W, newBox.width),
                  height: Math.max(MIN_ROOM_H, newBox.height),
                })}
                anchorSize={8}
                anchorCornerRadius={2}
                borderStroke="#1565C0"
                anchorStroke="#1565C0"
                anchorFill="#fff"
              />

              {/* Compass */}
              <Compass x={CANVAS_W - 36} y={36} facing={facingDirection} />

              {/* Scale bar */}
              <Line points={[16, CANVAS_H - 16, 66, CANVAS_H - 16]} stroke="#78909C" strokeWidth={2} />
              <Text x={16} y={CANVAS_H - 30} text="~10 ft" fontSize={9} fill="#78909C" />
            </Layer>
          </Stage>
        </Box>

        {/* ── Right panels ── */}
        <Box sx={{ display: 'flex', flexDirection: 'column', gap: 1.5, minWidth: 220, maxWidth: 240 }}>
          <PropertyPanel
            room={selectedRoom}
            index={selectedId}
            plotArea={reqState?.plotArea || 1000}
            onChange={handlePropertyChange}
            onDelete={handleDeleteRoom}
            onDuplicate={handleDuplicateRoom}
            onRotate={handleRotate}
          />
          <MetricsPanel
            metrics={metrics}
            warnings={warnings}
            suggestions={suggestions}
          />
        </Box>
      </Box>

      {/* ── Legend ── */}
      <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 1, mt: 0.5 }}>
        {rooms.map((room, i) => (
          <Box key={i}
            sx={{ display: 'flex', alignItems: 'center', gap: 0.5, cursor: 'pointer',
                  opacity: selectedId === i ? 1 : 0.75 }}
            onClick={() => setSelectedId(i)}
          >
            <Box sx={{ width: 12, height: 12, bgcolor: room.color || '#E3F2FD',
                       border: `1px solid ${selectedId === i ? '#1565C0' : '#546E7A'}`,
                       borderRadius: 0.5 }} />
            <Typography variant="caption" color="text.secondary">{room.name}</Typography>
          </Box>
        ))}
      </Box>

      {/* ── Add Room Dialog ── */}
      <AddRoomDialog
        open={addDialogOpen}
        onClose={() => setAddDialogOpen(false)}
        onAdd={handleAddRoom}
      />

      {/* ── House Requirements Dialog ── */}
      <HouseRequirementsDialog
        open={reqDialogOpen}
        onClose={() => setReqDialogOpen(false)}
        req={reqState}
        onSave={setReqState}
      />

      {/* ── Snackbar ── */}
      <Snackbar
        open={snackbar.open} autoHideDuration={4000}
        onClose={() => setSnackbar(s => ({ ...s, open: false }))}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'center' }}
      >
        <Alert severity={snackbar.severity} sx={{ width: '100%' }}>{snackbar.message}</Alert>
      </Snackbar>
    </Box>
  );
};

const HouseRequirementsDialog = ({ open, onClose, req, onSave }) => {
  const safeReq = req || {};
  const [formData, setFormData] = useState(() => ({ ...safeReq }));

  useEffect(() => {
    setFormData({ ...(req || {}) });
  }, [req, open]);

  const handleChange = (field, val) => {
    setFormData(prev => ({ ...prev, [field]: val }));
  };

  const handleSaveSubmit = () => {
    onSave(formData);
    onClose();
  };

  return (
    <Dialog open={open} onClose={onClose} maxWidth="sm" fullWidth>
      <DialogTitle>Edit House Requirements</DialogTitle>
      <DialogContent>
        <Grid container spacing={2} sx={{ mt: 0.5 }}>
          <Grid item xs={6}>
            <TextField
              label="Plot Area (sqft)" type="number" fullWidth size="small"
              value={formData.plotArea ?? ''}
              onChange={e => handleChange('plotArea', parseFloat(e.target.value) || 0)}
            />
          </Grid>
          <Grid item xs={6}>
            <TextField
              label="Budget (Lakhs INR)" type="number" fullWidth size="small"
              value={formData.budget ?? ''}
              onChange={e => handleChange('budget', parseFloat(e.target.value) || 0)}
            />
          </Grid>
          <Grid item xs={6}>
            <FormControl fullWidth size="small">
              <InputLabel>BHK Type</InputLabel>
              <Select
                label="BHK Type"
                value={formData.bhkType || '2BHK'}
                onChange={e => handleChange('bhkType', e.target.value)}
              >
                <MenuItem value="1BHK">1 BHK</MenuItem>
                <MenuItem value="2BHK">2 BHK</MenuItem>
                <MenuItem value="3BHK">3 BHK</MenuItem>
                <MenuItem value="4BHK">4 BHK</MenuItem>
                <MenuItem value="5BHK">5 BHK</MenuItem>
              </Select>
            </FormControl>
          </Grid>
          <Grid item xs={6}>
            <TextField
              label="Family Size" type="number" fullWidth size="small"
              value={formData.familySize || ''}
              onChange={e => handleChange('familySize', parseInt(e.target.value, 10) || 0)}
            />
          </Grid>
          <Grid item xs={6}>
            <FormControl fullWidth size="small">
              <InputLabel>Floors</InputLabel>
              <Select
                label="Floors"
                value={formData.floors || 1}
                onChange={e => handleChange('floors', parseInt(e.target.value, 10) || 1)}
              >
                <MenuItem value={1}>1 Floor</MenuItem>
                <MenuItem value={2}>2 Floors</MenuItem>
                <MenuItem value={3}>3 Floors</MenuItem>
              </Select>
            </FormControl>
          </Grid>
          <Grid item xs={6}>
            <FormControl fullWidth size="small">
              <InputLabel>Bathrooms</InputLabel>
              <Select
                label="Bathrooms"
                value={formData.bathrooms || 1}
                onChange={e => handleChange('bathrooms', parseInt(e.target.value, 10) || 1)}
              >
                <MenuItem value={1}>1 Bathroom</MenuItem>
                <MenuItem value={2}>2 Bathrooms</MenuItem>
                <MenuItem value={3}>3 Bathrooms</MenuItem>
                <MenuItem value={4}>4 Bathrooms</MenuItem>
              </Select>
            </FormControl>
          </Grid>
          <Grid item xs={6}>
            <FormControl fullWidth size="small">
              <InputLabel>Facing Direction</InputLabel>
              <Select
                label="Facing Direction"
                value={formData.facingDirection || 'NORTH'}
                onChange={e => handleChange('facingDirection', e.target.value)}
              >
                <MenuItem value="NORTH">North</MenuItem>
                <MenuItem value="SOUTH">South</MenuItem>
                <MenuItem value="EAST">East</MenuItem>
                <MenuItem value="WEST">West</MenuItem>
              </Select>
            </FormControl>
          </Grid>
          <Grid item xs={6}>
            <FormControl fullWidth size="small">
              <InputLabel>Kitchen Style</InputLabel>
              <Select
                label="Kitchen Style"
                value={formData.kitchenPreference || 'MODERN'}
                onChange={e => handleChange('kitchenPreference', e.target.value)}
              >
                <MenuItem value="MODERN">Modern (Open)</MenuItem>
                <MenuItem value="TRADITIONAL">Traditional (Closed)</MenuItem>
                <MenuItem value="LUXURY">Luxury</MenuItem>
              </Select>
            </FormControl>
          </Grid>
          <Grid item xs={6}>
            <FormControlLabel
              control={<Switch checked={!!formData.hasParking} onChange={e => handleChange('hasParking', e.target.checked)} />}
              label="Parking"
            />
          </Grid>
          <Grid item xs={6}>
            <FormControlLabel
              control={<Switch checked={!!formData.hasGarden} onChange={e => handleChange('hasGarden', e.target.checked)} />}
              label="Garden"
            />
          </Grid>
          <Grid item xs={6}>
            <FormControlLabel
              control={<Switch checked={!!formData.hasBalcony} onChange={e => handleChange('hasBalcony', e.target.checked)} />}
              label="Balcony"
            />
          </Grid>
          <Grid item xs={6}>
            <FormControlLabel
              control={<Switch checked={!!formData.futureExpansion} onChange={e => handleChange('futureExpansion', e.target.checked)} />}
              label="Future Expansion"
            />
          </Grid>
          <Grid item xs={12}>
            <TextField
              label="Special / Vastu Requirements" fullWidth size="small" multiline rows={2}
              value={formData.specialRequirements || ''}
              onChange={e => handleChange('specialRequirements', e.target.value)}
            />
          </Grid>
        </Grid>
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose}>Cancel</Button>
        <Button onClick={handleSaveSubmit} variant="contained">Apply Settings</Button>
      </DialogActions>
    </Dialog>
  );
};

export default FloorPlanEditor;
