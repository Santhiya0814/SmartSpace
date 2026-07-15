import React, { useState, useCallback, lazy, Suspense } from 'react';
import {
  Box, Button, ButtonGroup, Tooltip, Typography, CircularProgress
} from '@mui/material';
import ViewInArIcon    from '@mui/icons-material/ViewInAr';
import MapIcon         from '@mui/icons-material/Map';
import EditIcon        from '@mui/icons-material/Edit';
import FloorPlanCanvas from '../floorplan/FloorPlanCanvas';
import FloorPlanEditor from '../floorplan/FloorPlanEditor';

// Lazy-load FloorPlan3D so a Three.js import error never kills the whole viewer
const FloorPlan3D = lazy(() => import('../floorplan3d/FloorPlan3D'));

/**
 * FloorPlanViewer
 *
 * Unified viewer that keeps 2D and 3D in sync via a shared `rooms` state.
 * Modes:
 *   'view2d'  — read-only React Konva canvas
 *   'edit2d'  — interactive FloorPlanEditor
 *   'view3d'  — Three.js 3D view
 *
 * Any edit made in edit2d mode is immediately reflected in view3d because
 * FloorPlanEditor calls `onRoomsChange` on every commit, which updates the
 * shared rooms state here.
 */
const FloorPlanViewer = ({
  initialRooms      = [],
  savedDesignId,
  recommendationId,
  requirement,
  vastuScore        = 0,
  ventilationScore  = 0,
  spaceUtilization  = 0,
  facingDirection   = 'NORTH',
  defaultMode       = 'view2d',   // 'view2d' | 'edit2d' | 'view3d'
  canvasWidth       = 800,
  canvasHeight      = 600,
}) => {
  const [mode,  setMode]  = useState(defaultMode);
  // Shared room state — editor writes here, 3D reads from here
  const [rooms, setRooms] = useState(initialRooms);

  // Called by FloorPlanEditor on every commit so 3D stays in sync
  const handleRoomsChange = useCallback((updated) => {
    setRooms(updated);
  }, []);

  return (
    <Box>
      {/* ── Mode switcher ── */}
      <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mb: 1.5 }}>
        <ButtonGroup size="small" variant="outlined">
          <Tooltip title="2D View (read-only)">
            <Button
              onClick={() => setMode('view2d')}
              variant={mode === 'view2d' ? 'contained' : 'outlined'}
              startIcon={<MapIcon />}
            >
              2D View
            </Button>
          </Tooltip>
          <Tooltip title="2D Editor (interactive)">
            <Button
              onClick={() => setMode('edit2d')}
              variant={mode === 'edit2d' ? 'contained' : 'outlined'}
              startIcon={<EditIcon />}
            >
              Edit
            </Button>
          </Tooltip>
          <Tooltip title="3D View (Three.js)">
            <Button
              onClick={() => setMode('view3d')}
              variant={mode === 'view3d' ? 'contained' : 'outlined'}
              startIcon={<ViewInArIcon />}
            >
              3D View
            </Button>
          </Tooltip>
        </ButtonGroup>

        {mode === 'view3d' && (
          <Typography variant="caption" color="text.secondary">
            Drag to orbit · Scroll to zoom · Right-drag to pan
          </Typography>
        )}
        {mode === 'edit2d' && (
          <Typography variant="caption" color="text.secondary">
            Edits are reflected in 3D view instantly
          </Typography>
        )}
      </Box>

      {/* ── View panels ── */}
      {mode === 'view2d' && (
        <Box sx={{ overflowX: 'auto' }}>
          <FloorPlanCanvas
            rooms={rooms}
            width={canvasWidth}
            height={canvasHeight}
            facingDirection={facingDirection}
          />
        </Box>
      )}

      {mode === 'edit2d' && (
        <Box sx={{ overflowX: 'auto' }}>
          <FloorPlanEditor
            initialRooms={rooms}
            savedDesignId={savedDesignId}
            recommendationId={recommendationId}
            requirement={requirement}
            vastuScore={vastuScore}
            ventilationScore={ventilationScore}
            spaceUtilization={spaceUtilization}
            facingDirection={facingDirection}
            onRoomsChange={handleRoomsChange}
          />
        </Box>
      )}

      {mode === 'view3d' && (
        <Suspense fallback={
          <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: 300 }}>
            <CircularProgress size={32} />
          </Box>
        }>
          <FloorPlan3D
            rooms={rooms}
            width={canvasWidth}
            height={canvasHeight}
          />
        </Suspense>
      )}
    </Box>
  );
};

export default FloorPlanViewer;
