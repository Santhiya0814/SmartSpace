import React, { useRef } from 'react';
import { Stage, Layer, Rect, Text, Line, Arc, Group } from 'react-konva';
import { Box, Typography } from '@mui/material';

export const CANVAS_W = 800;
export const CANVAS_H = 700;

// Door arc indicator drawn at the bottom-left corner of each room
const DoorArc = ({ x, y, size = 14 }) => (
  <>
    <Line points={[x, y, x + size, y]} stroke="#546E7A" strokeWidth={1} />
    <Arc
      x={x} y={y}
      innerRadius={0} outerRadius={size}
      angle={90} rotation={0}
      stroke="#546E7A" strokeWidth={1}
      fill="rgba(84,110,122,0.08)"
    />
  </>
);

// Room label: name + area, centered
const RoomLabel = ({ room }) => {
  const midX = room.x + room.width / 2;
  const midY = room.y + room.height / 2;
  const fontSize = room.width < 90 || room.height < 70 ? 9 : 11;
  return (
    <>
      <Text
        x={room.x + 4} y={midY - fontSize - 3}
        width={room.width - 8}
        text={room.name}
        fontSize={fontSize} fontStyle="bold"
        fill="#263238" align="center" wrap="word"
        listening={false}
      />
      <Text
        x={room.x + 4} y={midY + 3}
        width={room.width - 8}
        text={`${room.area} sqft`}
        fontSize={fontSize - 1}
        fill="#546E7A" align="center"
        listening={false}
      />
    </>
  );
};

// Compass rose (top-right corner)
const Compass = ({ x, y, facing }) => {
  const dirs = ['N', 'E', 'S', 'W'];
  const angles = [0, 90, 180, 270];
  const r = 18;
  return (
    <>
      <Text x={x - 6} y={y - 6} text="⊕" fontSize={12} fill="#78909C" listening={false} />
      {dirs.map((d, i) => {
        const rad = (angles[i] - 90) * Math.PI / 180;
        const tx = x + Math.cos(rad) * r;
        const ty = y + Math.sin(rad) * r;
        const isFacing = d === (facing || 'N').charAt(0).toUpperCase();
        return (
          <Text key={d} x={tx - 5} y={ty - 6}
            text={d} fontSize={10}
            fontStyle={isFacing ? 'bold' : 'normal'}
            fill={isFacing ? '#D32F2F' : '#78909C'}
            listening={false}
          />
        );
      })}
    </>
  );
};

const FloorPlanCanvas = ({
  rooms = [],
  width = CANVAS_W,
  height = CANVAS_H,
  stageRef: externalRef,
  facingDirection = 'NORTH'
}) => {
  const internalRef = useRef(null);
  const stageRef = externalRef || internalRef;

  if (!rooms || rooms.length === 0) {
    return (
      <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'center',
                 height: 300, bgcolor: '#f5f5f5', borderRadius: 2 }}>
        <Typography color="text.secondary">No floor plan data available</Typography>
      </Box>
    );
  }

  // Scale factor if canvas is displayed smaller than 800×700
  const scaleX = width  / CANVAS_W;
  const scaleY = height / CANVAS_H;

  return (
    <Box>
      <Box sx={{ border: '2px solid #90A4AE', borderRadius: 2,
                 overflow: 'hidden', display: 'inline-block', bgcolor: '#ECEFF1' }}>
        <Stage width={width} height={height} ref={stageRef} scaleX={scaleX} scaleY={scaleY}>
          <Layer>
            {/* Plot background */}
            <Rect x={0} y={0} width={CANVAS_W} height={CANVAS_H} fill="#F5F5F0" />

            {/* Plot boundary */}
            <Rect x={4} y={4} width={CANVAS_W - 8} height={CANVAS_H - 8}
              fill="transparent" stroke="#B0BEC5" strokeWidth={2} dash={[6, 3]} />

            {/* Rooms */}
            {rooms.map((room, i) => (
              <Group key={i}>
                {/* Room fill */}
                <Rect
                  x={room.x} y={room.y}
                  width={room.width} height={room.height}
                  fill={room.color || '#E3F2FD'}
                  stroke="#455A64"
                  strokeWidth={room.name === 'Corridor' ? 0.5 : 1.5}
                  opacity={room.name === 'Corridor' ? 0.6 : 1}
                />
                {/* Door arc (skip corridor, garden, parking) */}
                {room.doors > 0 &&
                  !['Corridor', 'Garden', 'Parking'].includes(room.name) && (
                  <DoorArc x={room.x + 4} y={room.y + room.height - 4} size={12} />
                )}
                {/* Window indicators: short lines on top wall */}
                {room.windows > 0 &&
                  !['Corridor', 'Parking'].includes(room.name) && (
                  Array.from({ length: Math.min(room.windows, 2) }).map((_, wi) => {
                    const wx = room.x + room.width * (wi === 0 ? 0.3 : 0.65);
                    return (
                      <Line key={wi}
                        points={[wx, room.y, wx + 14, room.y]}
                        stroke="#1565C0" strokeWidth={3}
                      />
                    );
                  })
                )}
                {/* Label */}
                <RoomLabel room={room} />
              </Group>
            ))}

            {/* Compass */}
            <Compass x={CANVAS_W - 30} y={30} facing={facingDirection} />

            {/* Scale bar */}
            <Line points={[16, CANVAS_H - 16, 66, CANVAS_H - 16]}
              stroke="#78909C" strokeWidth={2} />
            <Text x={16} y={CANVAS_H - 30} text="~10 ft" fontSize={9} fill="#78909C" />
          </Layer>
        </Stage>
      </Box>

      {/* Legend */}
      <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 1, mt: 1 }}>
        {rooms.map((room, i) => (
          <Box key={i} sx={{ display: 'flex', alignItems: 'center', gap: 0.5 }}>
            <Box sx={{ width: 12, height: 12, bgcolor: room.color,
                       border: '1px solid #546E7A', borderRadius: 0.5 }} />
            <Typography variant="caption" color="text.secondary">{room.name}</Typography>
          </Box>
        ))}
      </Box>
    </Box>
  );
};

export default FloorPlanCanvas;
