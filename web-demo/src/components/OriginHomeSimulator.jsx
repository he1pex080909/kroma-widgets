import React, { useState } from 'react';
import { ARTWORKS } from '../data/presets';
import { KromaLogo } from './KromaLogo';
import { WidgetRenderer } from './WidgetRenderer';

const NEXT_SIZE = {
  PILL: 'SMALL',
  SMALL: 'MEDIUM',
  MEDIUM: 'LARGE',
  LARGE: 'PILL',
};

export function OriginHomeSimulator({
  wallpaperId,
  pinnedWidgets,
  now,
  telemetry,
  onOpenKromaApp,
  onSelectWidgetToEdit,
  onCycleWidgetSize,
  onRemovePinnedWidget,
  onToggleChecklist,
}) {
  const [islandExpanded, setIslandExpanded] = useState(false);
  const [editGridMode, setEditGridMode] = useState(false);

  const wp = ARTWORKS.find((a) => a.id === wallpaperId) || ARTWORKS[0];
  const hh = String(now.getHours()).padStart(2, '0');
  const mm = String(now.getMinutes()).padStart(2, '0');

  return (
    <div
      style={{
        width: '100%',
        height: '100%',
        backgroundImage: wp.gradient,
        display: 'flex',
        flexDirection: 'column',
        justifyContent: 'space-between',
        padding: '10px 14px 14px',
        position: 'relative',
        overflow: 'hidden',
      }}
    >
      {/* Top Status Bar + OriginOS 7 Super Island */}
      <div>
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', fontSize: 11, fontWeight: 700, padding: '2px 4px 8px' }}>
          <span>{hh}:{mm}</span>

          {/* Origin Super Island Capsule */}
          <button
            type="button"
            onClick={() => setIslandExpanded(!islandExpanded)}
            style={{
              background: 'rgba(6, 7, 11, 0.88)',
              border: '1px solid rgba(255,255,255,0.16)',
              borderRadius: 999,
              padding: islandExpanded ? '7px 14px' : '4px 12px',
              color: '#F4F5F8',
              display: 'flex',
              alignItems: 'center',
              gap: 8,
              cursor: 'pointer',
              transition: 'all 0.22s ease',
              boxShadow: '0 6px 16px rgba(0,0,0,0.45)',
            }}
          >
            <span className="pulse-dot" style={{ width: 7, height: 7, borderRadius: '50%', background: '#D4FF33' }} />
            <span style={{ fontSize: 10, fontWeight: 800, letterSpacing: 0.4 }}>
              {islandExpanded ? `Origin Island · Kroma Sync · ${telemetry.batteryPct}%` : 'Origin 7'}
            </span>
          </button>

          <span style={{ fontSize: 10.5 }}>5G · {telemetry.batteryPct}%</span>
        </div>

        {/* Klotski Grid Mode Bar */}
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 8 }}>
          <span style={{ fontSize: 10, fontWeight: 800, color: 'rgba(255,255,255,0.72)', letterSpacing: 0.5 }}>
            РАБОЧИЙ СТОЛ ORIGIN OS 7
          </span>
          <button
            type="button"
            onClick={() => setEditGridMode(!editGridMode)}
            style={{
              background: editGridMode ? '#D4FF33' : 'rgba(10,12,18,0.55)',
              color: editGridMode ? '#090A0F' : '#E2E8F0',
              border: '1px solid rgba(255,255,255,0.18)',
              borderRadius: 999,
              padding: '3px 10px',
              fontSize: 10,
              fontWeight: 800,
              cursor: 'pointer',
              backdropFilter: 'blur(10px)',
            }}
          >
            {editGridMode ? 'Готово (Сетка Klotski)' : 'Изм. сетку Klotski'}
          </button>
        </div>
      </div>

      {/* Scrollable OriginOS 7 Klotski 4-column Widget Grid */}
      <div
        style={{
          flex: 1,
          overflowY: 'auto',
          display: 'grid',
          gridTemplateColumns: 'repeat(4, 1fr)',
          gridAutoRows: 'min-content',
          gap: 10,
          alignContent: 'start',
          paddingBottom: 10,
        }}
      >
        {pinnedWidgets.map((w) => {
          const colSpan = w.size === 'PILL' || w.size === 'SMALL' ? 'span 2' : 'span 4';
          return (
            <div
              key={w.instanceId}
              onClick={() => onSelectWidgetToEdit(w)}
              title="Нажмите для кастомизации виджета в Kroma"
              style={{
                gridColumn: colSpan,
                position: 'relative',
                cursor: 'pointer',
                transition: 'transform 0.16s ease',
              }}
            >
              <WidgetRenderer
                config={w}
                now={now}
                telemetry={telemetry}
                compact
                onToggleChecklistItem={(itemIdx) => onToggleChecklist(w.instanceId, itemIdx)}
              />

              {editGridMode && (
                <div
                  onClick={(e) => e.stopPropagation()}
                  style={{
                    position: 'absolute',
                    top: 6,
                    right: 6,
                    display: 'flex',
                    gap: 4,
                    zIndex: 5,
                  }}
                >
                  <button
                    type="button"
                    onClick={() => onCycleWidgetSize(w.instanceId, NEXT_SIZE[w.size] || 'MEDIUM')}
                    title="Изменить размер Klotski (2×1 → 2×2 → 4×2 → 4×4)"
                    style={{
                      background: 'rgba(9,10,15,0.88)',
                      color: '#D4FF33',
                      border: '1px solid rgba(212,255,51,0.5)',
                      borderRadius: 8,
                      padding: '3px 7px',
                      fontSize: 9.5,
                      fontWeight: 800,
                      cursor: 'pointer',
                    }}
                  >
                    ⤢ {w.size === 'PILL' ? '2×1' : w.size === 'SMALL' ? '2×2' : w.size === 'MEDIUM' ? '4×2' : '4×4'}
                  </button>
                  <button
                    type="button"
                    onClick={() => onRemovePinnedWidget(w.instanceId)}
                    title="Убрать с экрана"
                    style={{
                      background: 'rgba(239,68,68,0.9)',
                      color: '#fff',
                      border: 'none',
                      borderRadius: 8,
                      padding: '3px 6px',
                      fontSize: 9.5,
                      fontWeight: 900,
                      cursor: 'pointer',
                    }}
                  >
                    ✕
                  </button>
                </div>
              )}
            </div>
          );
        })}

        {/* Add Widget Shortcut Tile on Launcher */}
        <button
          type="button"
          onClick={onOpenKromaApp}
          style={{
            gridColumn: 'span 2',
            minHeight: 72,
            borderRadius: 22,
            background: 'rgba(14, 18, 28, 0.52)',
            border: '1px dashed rgba(255,255,255,0.28)',
            backdropFilter: 'blur(12px)',
            color: '#E2E8F0',
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            justifyContent: 'center',
            gap: 3,
            cursor: 'pointer',
            fontSize: 11,
            fontWeight: 700,
          }}
        >
          <span style={{ fontSize: 18, color: '#D4FF33', lineHeight: 1 }}>＋</span>
          <span>Добавить Kroma</span>
        </button>
      </div>

      {/* OriginOS 7 Liquid Glass Bottom Dock */}
      <div
        className="origin-specular-rim"
        style={{
          background: 'rgba(15, 19, 30, 0.58)',
          backdropFilter: 'blur(20px) saturate(160%)',
          WebkitBackdropFilter: 'blur(20px) saturate(160%)',
          borderRadius: 26,
          padding: '9px 14px',
          display: 'flex',
          justifyContent: 'space-around',
          alignItems: 'center',
        }}
      >
        <button
          type="button"
          onClick={onOpenKromaApp}
          title="Открыть приложение Kroma"
          style={{
            background: 'transparent',
            border: 'none',
            padding: 0,
            cursor: 'pointer',
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            gap: 2,
          }}
        >
          <KromaLogo size={40} />
          <span style={{ fontSize: 9, color: '#D4FF33', fontWeight: 800 }}>Kroma</span>
        </button>

        {[
          { label: 'Телефон', bg: 'linear-gradient(135deg,#10B981,#047857)', sym: '✆' },
          { label: 'Браузер', bg: 'linear-gradient(135deg,#38BDF8,#2563EB)', sym: '◎' },
          { label: 'iManager', bg: 'linear-gradient(135deg,#6366F1,#4338CA)', sym: '⚡' },
          { label: 'Камера', bg: 'linear-gradient(135deg,#27272A,#09090B)', sym: '◉' },
        ].map((ic) => (
          <div key={ic.label} style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 2 }}>
            <div
              style={{
                width: 40,
                height: 40,
                borderRadius: 13,
                background: ic.bg,
                display: 'grid',
                placeItems: 'center',
                fontSize: 17,
                color: '#fff',
                border: '1px solid rgba(255,255,255,0.18)',
              }}
            >
              {ic.sym}
            </div>
            <span style={{ fontSize: 9, color: 'rgba(255,255,255,0.78)' }}>{ic.label}</span>
          </div>
        ))}
      </div>
    </div>
  );
}
