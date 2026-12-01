import React from 'react';
import { ICON_MODES, ICON_PACKS, ICON_SHAPES } from '../data/presets';

export function hsvToCss(h, s, v) {
  const hh = ((h % 360) + 360) % 360;
  const ss = Math.max(0, Math.min(1, s));
  const vv = Math.max(0.12, Math.min(1, v));

  const c = vv * ss;
  const x = c * (1 - Math.abs(((hh / 60) % 2) - 1));
  const m = vv - c;
  let r1 = 0;
  let g1 = 0;
  let b1 = 0;
  if (hh < 60) [r1, g1, b1] = [c, x, 0];
  else if (hh < 120) [r1, g1, b1] = [x, c, 0];
  else if (hh < 180) [r1, g1, b1] = [0, c, x];
  else if (hh < 240) [r1, g1, b1] = [0, x, c];
  else if (hh < 300) [r1, g1, b1] = [x, 0, c];
  else [r1, g1, b1] = [c, 0, x];

  const r = Math.round((r1 + m) * 255);
  const g = Math.round((g1 + m) * 255);
  const b = Math.round((b1 + m) * 255);
  return { rgb: `rgb(${r}, ${g}, ${b})`, r, g, b };
}

function AppGlyphSvg({ glyph, color, thinLine = false }) {
  const sw = thinLine ? 1.55 : 2.35;
  const fillMode = thinLine ? 'none' : color;
  const strokeForFill = thinLine ? color : 'none';

  switch (glyph) {
    case 'telegram':
      return (
        <svg viewBox="0 0 24 24" width="54%" height="54%">
          <path
            d="M21.2 4.4L2.9 11.5c-.8.3-.8 1.4.1 1.7l4.6 1.5 1.8 5.3c.3.8 1.3.9 1.8.3l2.6-2.9 4.8 3.5c.7.5 1.7.1 1.9-.8l2.5-14.3c.2-.9-.7-1.7-1.8-1.4z"
            fill={fillMode}
            stroke={strokeForFill}
            strokeWidth={sw}
            strokeLinejoin="round"
          />
        </svg>
      );
    case 'youtube':
      return (
        <svg viewBox="0 0 24 24" width="56%" height="56%">
          <rect x="2.5" y="5.5" width="19" height="13" rx="4.2" fill="none" stroke={color} strokeWidth={sw} />
          <path d="M10 9.2L15.5 12L10 14.8V9.2Z" fill={fillMode} stroke={strokeForFill} strokeWidth={sw} strokeLinejoin="round" />
        </svg>
      );
    case 'tiktok':
      return (
        <svg viewBox="0 0 24 24" width="54%" height="54%">
          <path d="M14 4v10.5a3.5 3.5 0 1 1-3-3.46" fill="none" stroke={color} strokeWidth={sw} strokeLinecap="round" />
          <path d="M14 4c.7 2.4 2.5 4 5 4.2" fill="none" stroke={color} strokeWidth={sw} strokeLinecap="round" />
        </svg>
      );
    case 'vk':
      return (
        <svg viewBox="0 0 24 24" width="54%" height="54%">
          <rect x="3" y="3" width="18" height="18" rx="5.5" fill="none" stroke={color} strokeWidth={sw} />
          <path d="M7.5 9.2L11.6 15.2L16.2 9.2" fill="none" stroke={color} strokeWidth={sw} strokeLinecap="round" strokeLinejoin="round" />
        </svg>
      );
    case 'whatsapp':
      return (
        <svg viewBox="0 0 24 24" width="54%" height="54%">
          <path d="M12 3.5a8.3 8.3 0 0 0-7.2 12.4L3.8 20.2l4.5-1.1A8.3 8.3 0 1 0 12 3.5z" fill="none" stroke={color} strokeWidth={sw} strokeLinejoin="round" />
          <path d="M9.4 9.2c.4 1.9 2 3.5 3.9 3.9" fill="none" stroke={color} strokeWidth={sw} strokeLinecap="round" />
        </svg>
      );
    case 'music':
      return (
        <svg viewBox="0 0 24 24" width="54%" height="54%">
          <path d="M9 17.5V6.5l10-2v11" fill="none" stroke={color} strokeWidth={sw} strokeLinecap="round" strokeLinejoin="round" />
          <circle cx="6.8" cy="17.5" r="2.4" fill={fillMode} stroke={strokeForFill} strokeWidth={sw} />
          <circle cx="16.8" cy="15.5" r="2.4" fill={fillMode} stroke={strokeForFill} strokeWidth={sw} />
        </svg>
      );
    case 'discord':
      return (
        <svg viewBox="0 0 24 24" width="56%" height="56%">
          <rect x="3" y="5.5" width="18" height="13" rx="6" fill="none" stroke={color} strokeWidth={sw} />
          <circle cx="9.2" cy="12" r="1.5" fill={color} />
          <circle cx="14.8" cy="12" r="1.5" fill={color} />
        </svg>
      );
    case 'github':
      return (
        <svg viewBox="0 0 24 24" width="54%" height="54%">
          <circle cx="12" cy="11.5" r="8" fill="none" stroke={color} strokeWidth={sw} />
          <path d="M9.5 19.2v-2.6a2.5 2.5 0 0 1 5 0v2.6" fill="none" stroke={color} strokeWidth={sw} strokeLinecap="round" />
          <circle cx="9.6" cy="10.6" r="1.1" fill={color} />
          <circle cx="14.4" cy="10.6" r="1.1" fill={color} />
        </svg>
      );
    case 'camera':
      return (
        <svg viewBox="0 0 24 24" width="56%" height="56%">
          <rect x="3" y="6.5" width="18" height="12.5" rx="3.2" fill="none" stroke={color} strokeWidth={sw} />
          <circle cx="12" cy="12.8" r="3.4" fill="none" stroke={color} strokeWidth={sw} />
          <circle cx="17.3" cy="9.4" r="1.0" fill={color} />
        </svg>
      );
    case 'gallery':
      return (
        <svg viewBox="0 0 24 24" width="54%" height="54%">
          <rect x="3.2" y="4.5" width="17.6" height="15" rx="3.2" fill="none" stroke={color} strokeWidth={sw} />
          <path d="M5.5 16.8L10.2 11.4L13.6 14.8L16.2 12.2L18.8 16.8" fill="none" stroke={color} strokeWidth={sw} strokeLinecap="round" strokeLinejoin="round" />
          <circle cx="8.5" cy="8.8" r="1.3" fill={color} />
        </svg>
      );
    case 'phone':
      return (
        <svg viewBox="0 0 24 24" width="52%" height="52%">
          <path
            d="M6.6 4.2h2.8l1.3 3.6-1.9 1.6a11.5 11.5 0 0 0 5.8 5.8l1.6-1.9 3.6 1.3v2.8a2 2 0 0 1-2.2 2A15.8 15.8 0 0 1 4.6 6.4a2 2 0 0 1 2-2.2z"
            fill={fillMode}
            stroke={strokeForFill}
            strokeWidth={sw}
            strokeLinejoin="round"
          />
        </svg>
      );
    case 'messages':
      return (
        <svg viewBox="0 0 24 24" width="54%" height="54%">
          <path
            d="M4 6.8C4 5 5.6 3.5 7.6 3.5h8.8C18.4 3.5 20 5 20 6.8v6.4c0 1.8-1.6 3.3-3.6 3.3H9.8L5.4 20v-3.5C4.5 15.9 4 14.7 4 13.2V6.8z"
            fill={fillMode}
            stroke={strokeForFill}
            strokeWidth={sw}
            strokeLinejoin="round"
          />
        </svg>
      );
    case 'browser':
      return (
        <svg viewBox="0 0 24 24" width="56%" height="56%">
          <circle cx="12" cy="12" r="8.5" fill="none" stroke={color} strokeWidth={sw} />
          <polygon points="15.8,8.2 13.3,13.3 8.2,15.8 10.7,10.7" fill={fillMode} stroke={strokeForFill} strokeWidth={sw} strokeLinejoin="round" />
        </svg>
      );
    case 'settings':
      return (
        <svg viewBox="0 0 24 24" width="56%" height="56%">
          <circle cx="12" cy="12" r="3.4" fill="none" stroke={color} strokeWidth={sw} />
          {[0, 45, 90, 135, 180, 225, 270, 315].map((deg) => (
            <line
              key={deg}
              x1="12"
              y1="3.2"
              x2="12"
              y2="6.1"
              stroke={color}
              strokeWidth={sw}
              strokeLinecap="round"
              transform={`rotate(${deg} 12 12)`}
            />
          ))}
        </svg>
      );
    case 'maps':
      return (
        <svg viewBox="0 0 24 24" width="54%" height="54%">
          <path d="M12 20.5s-6-5.4-6-10.2a6 6 0 1 1 12 0c0 4.8-6 10.2-6 10.2z" fill="none" stroke={color} strokeWidth={sw} strokeLinejoin="round" />
          <circle cx="12" cy="10.2" r="2.1" fill={fillMode} stroke={strokeForFill} strokeWidth={sw} />
        </svg>
      );
    default:
      return (
        <svg viewBox="0 0 24 24" width="56%" height="56%">
          <rect x="3" y="6" width="18" height="12" rx="3.2" fill="none" stroke={color} strokeWidth={sw} />
          <line x1="3.4" y1="10.2" x2="20.6" y2="10.2" stroke={color} strokeWidth={sw} />
          <circle cx="16.8" cy="14.2" r="1.4" fill={color} />
        </svg>
      );
  }
}

export function AppIconTile({
  item,
  iconConfig,
  size = 52,
  selected = false,
  onClick,
  hideLabel = false,
}) {
  const { uniformMode, globalMode, globalHue, globalSat, globalVal, shapeId, dotIndicator } = iconConfig;
  const mode = !uniformMode && item.overrideMode ? item.overrideMode : globalMode;
  const hue = !uniformMode && item.overrideHue !== undefined ? item.overrideHue : globalHue;
  const sat = !uniformMode && item.overrideSat !== undefined ? item.overrideSat : globalSat;
  const val = !uniformMode && item.overrideVal !== undefined ? item.overrideVal : globalVal;

  const tint = hsvToCss(hue, sat, val);
  const shapeObj = ICON_SHAPES.find((s) => s.id === shapeId) || ICON_SHAPES[0];
  const radius = shapeObj.radiusPct;
  const isFrameless = Boolean(shapeObj.frameless) && !item.customBgUrl;
  const pastelHex = item.pastelHex || '#94A3B8';

  let tileBg = 'linear-gradient(180deg, #22252D 0%, #101216 100%)';
  let border = `1px solid rgba(${tint.r}, ${tint.g}, ${tint.b}, 0.36)`;
  let glyphColor = tint.rgb;
  let boxShadow = '0 6px 14px rgba(0,0,0,0.34)';

  if (mode === 'TINTED') {
    tileBg = `radial-gradient(circle at 50% 14%, rgba(${tint.r}, ${tint.g}, ${tint.b}, 0.22), transparent 72%), linear-gradient(180deg, #22252D 0%, #101216 100%)`;
    glyphColor = tint.rgb;
  } else if (mode === 'DARK') {
    tileBg = 'linear-gradient(180deg, #1E2129 0%, #0E1015 100%)';
    border = '1px solid rgba(255,255,255,0.14)';
    glyphColor = uniformMode ? item.brandHex : tint.rgb;
  } else if (mode === 'LINE_ART') {
    tileBg = 'linear-gradient(180deg, #16181E 0%, #0A0B0E 100%)';
    border = '1px solid rgba(255,255,255,0.16)';
    glyphColor = tint.rgb;
  } else if (mode === 'PASTEL_MATTE') {
    const pCol = uniformMode ? pastelHex : tint.rgb;
    tileBg = `linear-gradient(145deg, rgba(44,48,58,0.96) 0%, rgba(25,28,35,0.98) 100%)`;
    border = `1px solid ${pCol}66`;
    glyphColor = pCol;
  } else if (mode === 'FROSTED') {
    tileBg = 'linear-gradient(145deg, rgba(255,255,255,0.34) 0%, rgba(210,218,232,0.16) 100%)';
    border = '1px solid rgba(255,255,255,0.52)';
    glyphColor = '#FFFFFF';
  } else if (mode === 'LIGHT') {
    tileBg = 'linear-gradient(180deg, #F5F4F0 0%, #E3E1DA 100%)';
    border = '1px solid rgba(17,18,21,0.14)';
    glyphColor = val < 0.35 ? tint.rgb : '#141519';
  } else if (mode === 'NEON') {
    tileBg = '#090B11';
    border = `1.6px solid ${tint.rgb}`;
    glyphColor = tint.rgb;
    boxShadow = `0 0 14px rgba(${tint.r}, ${tint.g}, ${tint.b}, 0.34)`;
  }

  if (isFrameless) {
    tileBg = 'transparent';
    border = 'none';
    boxShadow = 'none';
  }

  return (
    <div
      onClick={onClick}
      style={{
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        gap: 4,
        cursor: onClick ? 'pointer' : 'default',
        userSelect: 'none',
      }}
    >
      <div
        style={{
          width: size,
          height: size,
          borderRadius: radius,
          background: tileBg,
          border: selected ? '2px solid #D4FF33' : border,
          backdropFilter: mode === 'FROSTED' && !isFrameless ? 'blur(14px) saturate(150%)' : 'none',
          WebkitBackdropFilter: mode === 'FROSTED' && !isFrameless ? 'blur(14px) saturate(150%)' : 'none',
          boxShadow,
          display: 'grid',
          placeItems: 'center',
          position: 'relative',
          overflow: 'hidden',
          transition: 'transform 0.16s ease',
        }}
      >
        {item.customBgUrl && (
          <>
            <img
              src={item.customBgUrl}
              alt=""
              style={{ position: 'absolute', inset: 0, width: '100%', height: '100%', objectFit: 'cover', zIndex: 0 }}
            />
            <div style={{ position: 'absolute', inset: 0, background: 'rgba(8,10,16,0.44)', zIndex: 1 }} />
          </>
        )}
        {dotIndicator && (
          <span
            style={{
              position: 'absolute',
              top: '14%',
              right: '14%',
              width: Math.max(4, size * 0.09),
              height: Math.max(4, size * 0.09),
              borderRadius: '50%',
              background: '#EF4444',
              zIndex: 3,
            }}
          />
        )}
        <div style={{ position: 'relative', zIndex: 2, width: '100%', height: '100%', display: 'grid', placeItems: 'center' }}>
          <AppGlyphSvg glyph={item.glyph} color={glyphColor} thinLine={mode === 'LINE_ART'} />
        </div>
      </div>

      {!hideLabel && (
        <span
          style={{
            fontSize: 9.5,
            fontWeight: 700,
            color: '#F4F5F8',
            maxWidth: size + 14,
            whiteSpace: 'nowrap',
            overflow: 'hidden',
            textOverflow: 'ellipsis',
            textShadow: '0 1px 4px rgba(0,0,0,0.65)',
          }}
        >
          {item.label}
        </span>
      )}
    </div>
  );
}

export function IconTintStudio({
  iconConfig,
  onChangeIconConfig,
  wallpaperStyle,
  onUploadWallpaper,
  onPinIconsToHome,
}) {
  const { icons, selectedId, uniformMode, globalMode, globalHue, globalSat, globalVal, shapeId, hideLabels, activePackId } = iconConfig;
  const selectedIcon = icons.find((ic) => ic.id === selectedId) || icons[0];

  const activeMode = uniformMode ? globalMode : (selectedIcon.overrideMode || globalMode);
  const activeHue = uniformMode ? globalHue : (selectedIcon.overrideHue ?? globalHue);
  const activeSat = uniformMode ? globalSat : (selectedIcon.overrideSat ?? globalSat);
  const activeVal = uniformMode ? globalVal : (selectedIcon.overrideVal ?? globalVal);

  const applyPack = (pack) => {
    onChangeIconConfig({
      ...iconConfig,
      activePackId: pack.id,
      uniformMode: true,
      globalMode: pack.mode,
      shapeId: pack.shapeId,
      globalHue: pack.hue,
      globalSat: pack.sat,
      globalVal: pack.val,
      dotIndicator: Boolean(pack.dotIndicator),
    });
  };

  const patchStyle = (patch) => {
    if (uniformMode) {
      onChangeIconConfig({
        ...iconConfig,
        activePackId: 'custom',
        globalMode: patch.mode ?? globalMode,
        globalHue: patch.hue ?? globalHue,
        globalSat: patch.sat ?? globalSat,
        globalVal: patch.val ?? globalVal,
      });
    } else {
      const nextIcons = icons.map((ic) => {
        if (ic.id !== selectedIcon.id) return ic;
        return {
          ...ic,
          overrideMode: patch.mode ?? ic.overrideMode ?? globalMode,
          overrideHue: patch.hue ?? ic.overrideHue ?? globalHue,
          overrideSat: patch.sat ?? ic.overrideSat ?? globalSat,
          overrideVal: patch.val ?? ic.overrideVal ?? globalVal,
        };
      });
      onChangeIconConfig({ ...iconConfig, activePackId: 'custom', icons: nextIcons });
    }
  };

  const handleIconBgUpload = (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      if (typeof reader.result === 'string') {
        const nextIcons = icons.map((ic) =>
          uniformMode || ic.id === selectedIcon.id ? { ...ic, customBgUrl: reader.result } : ic
        );
        onChangeIconConfig({ ...iconConfig, icons: nextIcons });
      }
    };
    reader.readAsDataURL(file);
  };

  const handleAutoMixStyles = () => {
    const modes = ['TINTED', 'LINE_ART', 'PASTEL_MATTE', 'FROSTED', 'DARK', 'LIGHT'];
    const nextIcons = icons.map((ic, idx) => ({
      ...ic,
      overrideMode: modes[idx % modes.length],
      overrideHue: (idx * 34) % 360,
      overrideSat: idx % 3 === 0 ? 0.05 : 0.45,
      overrideVal: 0.96,
    }));
    onChangeIconConfig({ ...iconConfig, activePackId: 'custom', uniformMode: false, icons: nextIcons });
  };

  const activeColor = hsvToCss(activeHue, activeSat, activeVal);

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
      {/* Ready-made Curated Icon Packs */}
      <div>
        <div style={{ fontSize: 10, fontWeight: 800, color: '#8A90A2', marginBottom: 6, letterSpacing: 0.6 }}>
          📦 ГОТОВЫЕ ПАКИ ИКОНОК (В 1 КАСАНИЕ)
        </div>
        <div
          style={{
            display: 'grid',
            gridTemplateColumns: 'repeat(auto-fill, minmax(145px, 1fr))',
            gap: 7,
          }}
        >
          {ICON_PACKS.map((pack) => {
            const active = activePackId === pack.id;
            return (
              <button
                key={pack.id}
                type="button"
                onClick={() => applyPack(pack)}
                style={{
                  background: active ? 'rgba(212,255,51,0.12)' : '#121622',
                  border: `1px solid ${active ? '#D4FF33' : '#252B3E'}`,
                  borderRadius: 13,
                  padding: '8px 10px',
                  textAlign: 'left',
                  cursor: 'pointer',
                  display: 'flex',
                  flexDirection: 'column',
                  gap: 3,
                }}
              >
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 4 }}>
                  <span style={{ fontSize: 11.5, fontWeight: 900, color: '#F4F5F8' }}>{pack.title}</span>
                  <span
                    style={{
                      fontSize: 8.5,
                      fontWeight: 900,
                      color: active ? '#D4FF33' : '#8A90A2',
                      background: 'rgba(255,255,255,0.06)',
                      padding: '1px 5px',
                      borderRadius: 5,
                    }}
                  >
                    {pack.badge}
                  </span>
                </div>
                <span style={{ fontSize: 9.8, color: '#8A90A2', lineHeight: 1.25 }}>{pack.subtitle}</span>
              </button>
            );
          })}
        </div>
      </div>

      {/* Live Icon Grid Preview */}
      <div
        style={{
          ...wallpaperStyle,
          borderRadius: 22,
          padding: '16px 12px',
          border: '1px solid rgba(255,255,255,0.16)',
          display: 'grid',
          gridTemplateColumns: 'repeat(4, 1fr)',
          gap: 12,
          placeItems: 'center',
        }}
      >
        {icons.slice(0, 12).map((ic) => (
          <AppIconTile
            key={ic.id}
            item={ic}
            iconConfig={iconConfig}
            size={hideLabels ? 54 : 48}
            selected={!uniformMode && ic.id === selectedIcon.id}
            hideLabel={hideLabels}
            onClick={() => onChangeIconConfig({ ...iconConfig, selectedId: ic.id })}
          />
        ))}
      </div>

      {/* Uniform vs Per-Icon Multi-Style Switch */}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 5, background: '#111521', padding: 4, borderRadius: 13 }}>
        {[
          [true, 'Одинаковый стиль (все)'],
          [false, 'Разные стили (по одной)'],
        ].map(([isUni, label]) => {
          const active = uniformMode === isUni;
          return (
            <button
              key={label}
              type="button"
              onClick={() => onChangeIconConfig({ ...iconConfig, uniformMode: isUni })}
              style={{
                background: active ? '#D4FF33' : 'transparent',
                color: active ? '#08090D' : '#94A3B8',
                border: 'none',
                borderRadius: 10,
                padding: '7px 6px',
                fontSize: 10.5,
                fontWeight: 900,
                cursor: 'pointer',
              }}
            >
              {label}
            </button>
          );
        })}
      </div>

      {!uniformMode && (
        <div
          style={{
            background: 'rgba(56,189,248,0.12)',
            border: '1px solid rgba(56,189,248,0.38)',
            borderRadius: 13,
            padding: '8px 11px',
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
            gap: 8,
          }}
        >
          <div>
            <div style={{ fontSize: 11.5, fontWeight: 800, color: '#F8FAFC' }}>
              Выбрана: {selectedIcon.label}
            </div>
            <div style={{ fontSize: 9.5, color: '#94A3B8' }}>
              Нажмите на любую иконку выше для отдельного цвета и стиля
            </div>
          </div>
          <button
            type="button"
            onClick={handleAutoMixStyles}
            style={{
              background: '#38BDF8',
              color: '#08090C',
              border: 'none',
              borderRadius: 9,
              padding: '5px 9px',
              fontSize: 10,
              fontWeight: 900,
              cursor: 'pointer',
              whiteSpace: 'nowrap',
            }}
          >
            🎲 Авто-микс стилей
          </button>
        </div>
      )}

      {/* Visual Modes */}
      <div>
        <div style={{ fontSize: 10, fontWeight: 800, color: '#8A90A2', marginBottom: 5 }}>
          РЕЖИМ ПЕРЕКРАСА И ПОВЕРХНОСТИ
        </div>
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 5 }}>
          {ICON_MODES.map((m) => {
            const active = activeMode === m.id;
            return (
              <button
                key={m.id}
                type="button"
                onClick={() => patchStyle({ mode: m.id })}
                style={{
                  background: active ? '#D4FF33' : '#141824',
                  color: active ? '#08090C' : '#E2E8F0',
                  border: `1px solid ${active ? '#D4FF33' : '#262D42'}`,
                  borderRadius: 9,
                  padding: '5px 9px',
                  fontSize: 10.5,
                  fontWeight: 800,
                  cursor: 'pointer',
                }}
              >
                {m.title}
              </button>
            );
          })}
        </div>
      </div>

      {/* Spectrum Hue & Saturation Sliders */}
      <div
        style={{
          background: '#111521',
          border: '1px solid #22293D',
          borderRadius: 16,
          padding: 12,
          display: 'flex',
          flexDirection: 'column',
          gap: 8,
        }}
      >
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <span style={{ fontSize: 11, fontWeight: 800 }}>Оттенок (Hue): {Math.round(activeHue)}°</span>
          <span
            style={{
              width: 18,
              height: 18,
              borderRadius: '50%',
              background: activeColor.rgb,
              border: '1.5px solid rgba(255,255,255,0.65)',
            }}
          />
        </div>

        <input
          type="range"
          min={0}
          max={360}
          value={activeHue}
          onChange={(e) => patchStyle({ hue: Number(e.target.value) })}
          style={{
            width: '100%',
            accentColor: activeColor.rgb,
            background: 'linear-gradient(90deg, #ff3b30, #ffcc00, #34c759, #32ade6, #5856d6, #ff2d55, #ff3b30)',
            height: 8,
            borderRadius: 99,
          }}
        />

        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
          <div>
            <div style={{ fontSize: 10, color: '#94A3B8', marginBottom: 3 }}>
              Насыщенность (0% = монохром): {Math.round(activeSat * 100)}%
            </div>
            <input
              type="range"
              min={0}
              max={1}
              step={0.02}
              value={activeSat}
              onChange={(e) => patchStyle({ sat: Number(e.target.value) })}
              style={{ width: '100%', accentColor: '#D4FF33' }}
            />
          </div>
          <div>
            <div style={{ fontSize: 10, color: '#94A3B8', marginBottom: 3 }}>
              Яркость: {Math.round(activeVal * 100)}%
            </div>
            <input
              type="range"
              min={0.15}
              max={1}
              step={0.02}
              value={activeVal}
              onChange={(e) => patchStyle({ val: Number(e.target.value) })}
              style={{ width: '100%', accentColor: '#38BDF8' }}
            />
          </div>
        </div>

        {/* Quick Monochrome + Matte Swatches */}
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 5, marginTop: 2 }}>
          {[
            ['Чистый Белый', 0, 0.0, 1.0],
            ['Серебро Моно', 220, 0.05, 0.92],
            ['Графит Моно', 220, 0.06, 0.65],
            ['Тёплый Камень', 35, 0.14, 0.90],
            ['Матовый Шалфей', 145, 0.28, 0.88],
            ['Северный Туман', 210, 0.26, 0.90],
            ['Volt', 74, 0.86, 1.0],
            ['Оранж', 14, 0.84, 1.0],
          ].map(([title, h, s, v]) => (
            <button
              key={title}
              type="button"
              onClick={() => patchStyle({ hue: h, sat: s, val: v })}
              style={{
                background: '#181D2C',
                color: '#E2E8F0',
                border: '1px solid #2A324B',
                borderRadius: 999,
                padding: '3px 8px',
                fontSize: 9.8,
                fontWeight: 700,
                cursor: 'pointer',
              }}
            >
              {title}
            </button>
          ))}
        </div>
      </div>

      {/* Shape + Frameless + Label Toggle */}
      <div>
        <div style={{ fontSize: 10, fontWeight: 800, color: '#8A90A2', marginBottom: 5 }}>
          ФОРМА, БЕЗ ПОДЛОЖКИ И ПОДПИСИ
        </div>
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 5 }}>
          {ICON_SHAPES.map((sh) => (
            <button
              key={sh.id}
              type="button"
              onClick={() => onChangeIconConfig({ ...iconConfig, shapeId: sh.id })}
              style={{
                background: shapeId === sh.id ? '#38BDF8' : '#141824',
                color: shapeId === sh.id ? '#08090C' : '#E2E8F0',
                border: '1px solid #262D42',
                borderRadius: 9,
                padding: '5px 9px',
                fontSize: 10,
                fontWeight: 800,
                cursor: 'pointer',
              }}
            >
              {sh.title}
            </button>
          ))}
          <button
            type="button"
            onClick={() => onChangeIconConfig({ ...iconConfig, hideLabels: !hideLabels })}
            style={{
              background: hideLabels ? '#D4FF33' : '#141824',
              color: hideLabels ? '#08090C' : '#E2E8F0',
              border: '1px solid #262D42',
              borderRadius: 9,
              padding: '5px 9px',
              fontSize: 10,
              fontWeight: 800,
              cursor: 'pointer',
            }}
          >
            {hideLabels ? 'Крупные (без текста)' : 'Подписи: Вкл'}
          </button>
        </div>
      </div>

      {/* Custom Wallpaper + Custom Icon Background Uploads */}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 6 }}>
        <label
          style={{
            background: '#151A28',
            border: '1px solid #2A324A',
            borderRadius: 11,
            padding: '8px 8px',
            fontSize: 10.5,
            fontWeight: 800,
            color: '#E2E8F0',
            textAlign: 'center',
            cursor: 'pointer',
          }}
        >
          🖼 Свой фон экрана
          <input type="file" accept="image/*" onChange={onUploadWallpaper} style={{ display: 'none' }} />
        </label>

        <label
          style={{
            background: 'rgba(56,189,248,0.12)',
            border: '1px solid rgba(56,189,248,0.42)',
            borderRadius: 11,
            padding: '8px 8px',
            fontSize: 10.5,
            fontWeight: 800,
            color: '#38BDF8',
            textAlign: 'center',
            cursor: 'pointer',
          }}
        >
          🎨 Фон внутрь иконок
          <input type="file" accept="image/*" onChange={handleIconBgUpload} style={{ display: 'none' }} />
        </label>
      </div>

      <button
        type="button"
        onClick={onPinIconsToHome}
        style={{
          background: '#D4FF33',
          color: '#090A0E',
          border: 'none',
          borderRadius: 13,
          padding: '10px 14px',
          fontSize: 11.5,
          fontWeight: 900,
          cursor: 'pointer',
        }}
      >
        ✦ Применить пак иконок на экран OriginOS 7
      </button>
    </div>
  );
}
