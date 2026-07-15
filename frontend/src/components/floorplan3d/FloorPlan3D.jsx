import React, { useMemo, useRef, Suspense } from 'react';
import { Canvas, useFrame } from '@react-three/fiber';
import { OrbitControls, Text, Environment, Grid } from '@react-three/drei';
import { Box as MuiBox, Typography, CircularProgress } from '@mui/material';
import * as THREE from 'three';
import { CANVAS_W, CANVAS_H } from '../floorplan/FloorPlanCanvas';

// ─── Scale: convert canvas pixels → 3D world units ───────────────────────────
// Canvas is 800×700 px. We map it to a 16×14 world-unit floor.
const SCALE_X = 16 / CANVAS_W;   // px → world X
const SCALE_Z = 14 / CANVAS_H;   // px → world Z (depth)
const WALL_H  = 1.8;             // wall height in world units (~9 ft)
const WALL_T  = 0.08;            // wall thickness

// Convert a hex color string to a THREE.Color-compatible value
const hexToThree = (hex) => {
  try { return new THREE.Color(hex || '#E3F2FD'); }
  catch { return new THREE.Color('#E3F2FD'); }
};

// ─── Single room mesh ─────────────────────────────────────────────────────────
const RoomMesh = ({ room }) => {
  // Convert canvas coords to 3D world coords
  // Canvas origin is top-left; Three.js origin is center.
  // We center the whole floor plan at world origin.
  const wx = (room.x + room.width  / 2) * SCALE_X - 8;   // center X
  const wz = (room.y + room.height / 2) * SCALE_Z - 7;   // center Z
  const ww = room.width  * SCALE_X;
  const wd = room.height * SCALE_Z;

  const floorColor = hexToThree(room.color);
  const wallColor  = new THREE.Color('#CFD8DC');
  const isCorridor = room.name === 'Corridor';
  const isOutdoor  = ['Garden', 'Parking'].includes(room.name);

  // Floor slab
  const floorY = 0.01; // slightly above ground to avoid z-fighting

  return (
    <group position={[wx, 0, wz]}>
      {/* Floor slab */}
      <mesh position={[0, floorY, 0]} receiveShadow>
        <boxGeometry args={[ww, 0.04, wd]} />
        <meshStandardMaterial
          color={floorColor}
          roughness={0.8}
          metalness={0.05}
          transparent={isOutdoor}
          opacity={isOutdoor ? 0.5 : 1}
        />
      </mesh>

      {/* Walls — only for enclosed rooms */}
      {!isCorridor && !isOutdoor && (
        <>
          {/* North wall */}
          <mesh position={[0, WALL_H / 2, -wd / 2 + WALL_T / 2]} castShadow receiveShadow>
            <boxGeometry args={[ww, WALL_H, WALL_T]} />
            <meshStandardMaterial color={wallColor} roughness={0.9} />
          </mesh>
          {/* South wall */}
          <mesh position={[0, WALL_H / 2, wd / 2 - WALL_T / 2]} castShadow receiveShadow>
            <boxGeometry args={[ww, WALL_H, WALL_T]} />
            <meshStandardMaterial color={wallColor} roughness={0.9} />
          </mesh>
          {/* West wall */}
          <mesh position={[-ww / 2 + WALL_T / 2, WALL_H / 2, 0]} castShadow receiveShadow>
            <boxGeometry args={[WALL_T, WALL_H, wd]} />
            <meshStandardMaterial color={wallColor} roughness={0.9} />
          </mesh>
          {/* East wall */}
          <mesh position={[ww / 2 - WALL_T / 2, WALL_H / 2, 0]} castShadow receiveShadow>
            <boxGeometry args={[WALL_T, WALL_H, wd]} />
            <meshStandardMaterial color={wallColor} roughness={0.9} />
          </mesh>
        </>
      )}

      {/* Door opening — cut into south wall as a darker rect */}
      {(room.doors || 0) > 0 && !isCorridor && !isOutdoor && (
        <mesh position={[-ww * 0.15, WALL_H * 0.3, wd / 2 - WALL_T / 2]} castShadow>
          <boxGeometry args={[0.35, WALL_H * 0.6, WALL_T + 0.01]} />
          <meshStandardMaterial color="#5D4037" roughness={0.7} />
        </mesh>
      )}

      {/* Window openings — blue tinted panels on north wall */}
      {(room.windows || 0) > 0 && !isCorridor && !isOutdoor &&
        Array.from({ length: Math.min(room.windows, 3) }).map((_, wi) => {
          const positions = [-0.3, 0, 0.3];
          const wx3 = ww * (positions[wi] || 0);
          return (
            <mesh key={wi} position={[wx3, WALL_H * 0.55, -wd / 2 + WALL_T / 2]}>
              <boxGeometry args={[0.4, 0.35, WALL_T + 0.01]} />
              <meshStandardMaterial
                color="#90CAF9" transparent opacity={0.6}
                roughness={0.1} metalness={0.3}
              />
            </mesh>
          );
        })
      }

      {/* Room label floating above floor */}
      <Text
        position={[0, isCorridor ? 0.15 : 0.12, 0]}
        rotation={[-Math.PI / 2, 0, 0]}
        fontSize={Math.min(ww, wd) * 0.18}
        color="#263238"
        anchorX="center"
        anchorY="middle"
        maxWidth={ww * 0.9}
      >
        {room.name}
      </Text>
      <Text
        position={[0, isCorridor ? 0.12 : 0.09, 0]}
        rotation={[-Math.PI / 2, 0, 0]}
        fontSize={Math.min(ww, wd) * 0.12}
        color="#546E7A"
        anchorX="center"
        anchorY="middle"
      >
        {room.area} sqft
      </Text>
    </group>
  );
};

// ─── Ground plane ─────────────────────────────────────────────────────────────
const Ground = () => (
  <mesh rotation={[-Math.PI / 2, 0, 0]} position={[0, -0.01, 0]} receiveShadow>
    <planeGeometry args={[30, 26]} />
    <meshStandardMaterial color="#E8EAF6" roughness={1} />
  </mesh>
);

// ─── Plot boundary outline ────────────────────────────────────────────────────
const PlotBoundary = () => {
  const points = useMemo(() => {
    const hw = 8, hd = 7;
    return [
      new THREE.Vector3(-hw, 0.02, -hd),
      new THREE.Vector3( hw, 0.02, -hd),
      new THREE.Vector3( hw, 0.02,  hd),
      new THREE.Vector3(-hw, 0.02,  hd),
      new THREE.Vector3(-hw, 0.02, -hd),
    ];
  }, []);

  const geometry = useMemo(() => {
    const geo = new THREE.BufferGeometry().setFromPoints(points);
    return geo;
  }, [points]);

  return (
    <line geometry={geometry}>
      <lineBasicMaterial color="#90A4AE" linewidth={2} />
    </line>
  );
};

// ─── Slow auto-rotate camera helper ──────────────────────────────────────────
const AutoRotate = ({ enabled }) => {
  const ref = useRef();
  useFrame((state) => {
    if (!enabled) return;
    state.camera.position.x = Math.sin(state.clock.elapsedTime * 0.15) * 18;
    state.camera.position.z = Math.cos(state.clock.elapsedTime * 0.15) * 18;
    state.camera.lookAt(0, 0, 0);
  });
  return null;
};

// ─── Main FloorPlan3D component ───────────────────────────────────────────────
const FloorPlan3D = ({
  rooms = [],
  width = 800,
  height = 600,
  autoRotate = false,
}) => {
  if (!rooms || rooms.length === 0) {
    return (
      <MuiBox sx={{
        width, height, display: 'flex', alignItems: 'center',
        justifyContent: 'center', bgcolor: '#f5f5f5', borderRadius: 2
      }}>
        <Typography color="text.secondary">No floor plan data for 3D view</Typography>
      </MuiBox>
    );
  }

  return (
    <MuiBox sx={{ width, height, borderRadius: 2, overflow: 'hidden',
                  border: '2px solid #90A4AE', bgcolor: '#E8EAF6' }}>
      <Suspense fallback={
        <MuiBox sx={{ width, height, display: 'flex', alignItems: 'center',
                      justifyContent: 'center' }}>
          <CircularProgress size={32} />
        </MuiBox>
      }>
        <Canvas
          shadows
          camera={{ position: [0, 14, 14], fov: 50, near: 0.1, far: 200 }}
          style={{ width: '100%', height: '100%' }}
        >
          {/* Lighting */}
          <ambientLight intensity={0.6} />
          <directionalLight
            position={[10, 20, 10]} intensity={1.2}
            castShadow
            shadow-mapSize-width={2048}
            shadow-mapSize-height={2048}
          />
          <pointLight position={[-8, 8, -8]} intensity={0.4} />

          {/* Environment */}
          <Environment preset="city" />

          {/* Scene */}
          <Ground />
          <PlotBoundary />

          {/* Grid helper */}
          <Grid
            args={[16, 14]}
            cellSize={1}
            cellThickness={0.3}
            cellColor="#B0BEC5"
            sectionSize={4}
            sectionThickness={0.8}
            sectionColor="#90A4AE"
            fadeDistance={40}
            position={[0, 0.001, 0]}
          />

          {/* Rooms */}
          {rooms.map((room, i) => (
            <RoomMesh key={`room3d-${i}`} room={room} />
          ))}

          {/* Camera controls */}
          {autoRotate
            ? <AutoRotate enabled={true} />
            : <OrbitControls
                enablePan={true}
                enableZoom={true}
                enableRotate={true}
                minDistance={4}
                maxDistance={40}
                maxPolarAngle={Math.PI / 2.1}
                target={[0, 0, 0]}
              />
          }
        </Canvas>
      </Suspense>
    </MuiBox>
  );
};

export default FloorPlan3D;
