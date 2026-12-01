import React, { useState } from 'react';
import { ARTWORKS } from '../data/presets';
import { KromaLogo } from './KromaLogo';
import { WidgetRenderer } from './WidgetRenderer';
import { AppIconTile } from './IconTintStudio';

const NEXT_SIZE = {
  PILL: 'SMALL',
  SMALL: 'MEDIUM',
  MEDIUM: 'LARGE',
  LARGE: 'PILL',
};

export function OriginHomeSimulator({
  wallpaperId,
  customWallpaperUrl,
  onUploadWallpaper,
  pinnedWidgets,
  iconConfig,
  now,
  telemetry,
  onOpenKromaApp,
  onOpenIconsTab,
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

  const bgStyle = customWallpaperUrl
    ? {
        backgroundImage: `linear-gradient(rgba(0,0,0,0.16), rgba(0,0,0,0.26)), url(${customWallpaperUrl})`,
        backgroundSize: 'cover',
        backgroundPosition: 'center',
      }
    : { backgroundImage: wp.gradient };

  const gridIcons = (iconConfig?.icons || []).slice(0, 6);
  const dockIcons = (iconConfig?.icons || []).slice(6, 10);

  return (
    <div
      style={{
        width: '100%',
        height: '100%',
        ...bgStyle,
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

        {/* Klotski Grid + Custom Wallpaper Bar */}
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 8, gap: 6 }}>
          <label
            title="Вставить свой фон рабочего стола"
            style={{
              background: 'rgba(10,12,18,0.62)',
              color: '#38BDF8',
              border: '1px solid rgba(56,189,248,0.42)',
              borderRadius: 999,
              padding: '3px 9px',
              fontSize: 9.5,
              fontWeight: 800,
              cursor: 'pointer',
              backdropFilter: 'blur(10px)',
            }}
          >
            🖼 Свой фон
            <input type="file" accept="image/*" onChange={onUploadWallpaper} style={{ display: 'none' }} />
          </label>

          <button
            type="button"
            onClick={() => setEditGridMode(!editGridMode)}
            style={{
              background: editGridMode ? '#D4FF33' : 'rgba(10,12,18,0.55)',
              color: editGridMode ? '#090A0F' : '#E2E8F0',
              border: '1px solid rgba(255,255,255,0.18)',
              borderRadius: 999,
              padding: '3px 10px',
              fontSize: 9.5,
              fontWeight: 800,
              cursor: 'pointer',
              backdropFilter: 'blur(10px)',
            }}
          >
            {editGridMode ? 'Готово (Klotski)' : 'Изм. сетку Klotski'}
          </button>
        </div>
      </div>

      {/* Scrollable OriginOS 7 Klotski 4-column Widget + Tinted App Icons Grid */}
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
        {/* Top Hero Widget */}
        {pinnedWidgets.slice(0, 2).map((w) => {
          const colSpan = w.size === 'PILL' || w.size === 'SMALL' ? 'span 2' : 'span 4';
          return (
            <div
              key={w.instanceId}
              onClick={() => onSelectWidgetToEdit(w)}
              title="Нажмите для кастомизации виджета"
              style={{ gridColumn: colSpan, position: 'relative', cursor: 'pointer' }}
            >
              <WidgetRenderer
                config={w}
                now={now}
                telemetry={telemetry}
                compact
                onToggleChecklistItem={(itemIdx) => onToggleChecklist(w.instanceId, itemIdx)}
              />
              {editGridMode && (
                <div onClick={(e) => e.stopPropagation()} style={{ position: 'absolute', top: 6, right: 6, display: 'flex', gap: 4, zIndex: 5 }}>
                  <button
                    type="button"
                    onClick={() => onCycleWidgetSize(w.instanceId, NEXT_SIZE[w.size] || 'MEDIUM')}
                    style={{ background: 'rgba(9,10,15,0.88)', color: '#D4FF33', border: '1px solid rgba(212,255,51,0.5)', borderRadius: 8, padding: '3px 7px', fontSize: 9.5, fontWeight: 800, cursor: 'pointer' }}
                  >
                    ⤢ {w.size === 'PILL' ? '2×1' : w.size === 'SMALL' ? '2×2' : w.size === 'MEDIUM' ? '4×2' : '4×4'}
                  </button>
                  <button
                    type="button"
                    onClick={() => onRemovePinnedWidget(w.instanceId)}
                    style={{ background: 'rgba(239,68,68,0.9)', color: '#fff', border: 'none', borderRadius: 8, padding: '3px 6px', fontSize: 9.5, fontWeight: 900, cursor: 'pointer' }}
                  >
                    ✕
                  </button>
                </div>
              )}
            </div>
          );
        })}

        {/* Recolored App Icons right next to 2x2 widget (just like Screenshot_20261201_191523!) */}
        {iconConfig && (
          <div
            style={{
              gridColumn: pinnedWidgets[1]?.size === 'SMALL' ? 'span 2' : 'span 4',
              display: 'grid',
              gridTemplateColumns: pinnedWidgets[1]?.size === 'SMALL' ? 'repeat(2, 1fr)' : 'repeat(4, 1fr)',
              gap: 8,
              placeItems: 'center',
              alignContent: 'space-around',
            }}
          >
            {gridIcons.slice(0, pinnedWidgets[1]?.size === 'SMALL' ? 4 : 4).map((ic) => (
              <AppIconTile
                key={ic.id}
                item={ic}
                iconConfig={iconConfig}
                size={iconConfig.hideLabels ? 48 : 42}
                hideLabel={iconConfig.hideLabels}
                onClick={onOpenIconsTab}
              />
            ))}
          </div>
        )}

        {/* Remaining Pinned Widgets */}
        {pinnedWidgets.slice(2).map((w) => {
          const colSpan = w.size === 'PILL' || w.size === 'SMALL' ? 'span 2' : 'span 4';
          return (
            <div
              key={w.instanceId}
              onClick={() => onSelectWidgetToEdit(w)}
              style={{ gridColumn: colSpan, position: 'relative', cursor: 'pointer' }}
            >
              <WidgetRenderer
                config={w}
                now={now}
                telemetry={telemetry}
                compact
                onToggleChecklistItem={(itemIdx) => onToggleChecklist(w.instanceId, itemIdx)}
              />
              {editGridMode && (
                <div onClick={(e) => e.stopPropagation()} style={{ position: 'absolute', top: 6, right: 6, display: 'flex', gap: 4, zIndex: 5 }}>
                  <button
                    type="button"
                    onClick={() => onCycleWidgetSize(w.instanceId, NEXT_SIZE[w.size] || 'MEDIUM')}
                    style={{ background: 'rgba(9,10,15,0.88)', color: '#D4FF33', border: '1px solid rgba(212,255,51,0.5)', borderRadius: 8, padding: '3px 7px', fontSize: 9.5, fontWeight: 800, cursor: 'pointer' }}
                  >
                    ⤢ {w.size === 'PILL' ? '2×1' : w.size === 'SMALL' ? '2×2' : w.size === 'MEDIUM' ? '4×2' : '4×4'}
                  </button>
                  <button
                    type="button"
                    onClick={() => onRemovePinnedWidget(w.instanceId)}
                    style={{ background: 'rgba(239,68,68,0.9)', color: '#fff', border: 'none', borderRadius: 8, padding: '3px 6px', fontSize: 9.5, fontWeight: 900, cursor: 'pointer' }}
                  >
                    ✕
                  </button>
                </div>
              )}
            </div>
          );
        })}

        {/* Add Widget Shortcut Tile */}
        <button
          type="button"
          onClick={onOpenKromaApp}
          style={{
            gridColumn: 'span 2',
            minHeight: 64,
            borderRadius: 22,
            background: 'rgba(14, 18, 28, 0.52)',
            border: '1px dashed rgba(255,255,255,0.28)',
            backdropFilter: 'blur(12px)',
            color: '#E2E8F0',
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            justifyContent: 'center',
            gap: 2,
            cursor: 'pointer',
            fontSize: 10.5,
            fontWeight: 700,
          }}
        >
          <span style={{ fontSize: 16, color: '#D4FF33', lineHeight: 1 }}>＋</span>
          <span>Виджеты / Иконки</span>
        </button>
      </div>

      {/* OriginOS 7 Liquid Glass Bottom Dock (also reflects tinted icons!) */}
      <div
        className="origin-specular-rim"
        style={{
          background: 'rgba(15, 19, 30, 0.52)',
          backdropFilter: 'blur(20px) saturate(160%)',
          WebkitBackdropFilter: 'blur(20px) saturate(160%)',
          borderRadius: 26,
          padding: '8px 12px',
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
          {!iconConfig?.hideLabels && <span style={{ fontSize: 9, color: '#D4FF33', fontWeight: 800 }}>Kroma</span>}
        </button>

        {dockIcons.map((ic) => (
          <AppIconTile
            key={ic.id}
            item={ic}
            iconConfig={iconConfig}
            size={40}
            hideLabel
            onClick={onOpenIconsTab}
          />
        ))}
      </div>
    </div>
  );
}
