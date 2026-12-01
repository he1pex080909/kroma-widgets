import React from 'react';
import { ARTWORKS, FONTS } from '../data/presets';

const GLYPHS_5X7 = {
  '0': ['01110', '10001', '10011', '10101', '11001', '10001', '01110'],
  '1': ['00100', '01100', '00100', '00100', '00100', '00100', '01110'],
  '2': ['01110', '10001', '00001', '00110', '01000', '10000', '11111'],
  '3': ['11110', '00001', '00001', '01110', '00001', '00001', '11110'],
  '4': ['00010', '00110', '01010', '10010', '11111', '00010', '00010'],
  '5': ['11111', '10000', '11110', '00001', '00001', '10001', '01110'],
  '6': ['01110', '10000', '11110', '10001', '10001', '10001', '01110'],
  '7': ['11111', '00001', '00010', '00100', '01000', '01000', '01000'],
  '8': ['01110', '10001', '10001', '01110', '10001', '10001', '01110'],
  '9': ['01110', '10001', '10001', '01111', '00001', '00001', '01110'],
  ':': ['000', '010', '010', '000', '010', '010', '000'],
};

function hexToRgba(hex, alpha = 1) {
  const clean = (hex || '#12141C').replace('#', '');
  const full = clean.length === 3
    ? clean.split('').map((c) => c + c).join('')
    : clean.padEnd(6, '0').slice(0, 6);
  const r = parseInt(full.slice(0, 2), 16) || 0;
  const g = parseInt(full.slice(2, 4), 16) || 0;
  const b = parseInt(full.slice(4, 6), 16) || 0;
  return `rgba(${r}, ${g}, ${b}, ${alpha})`;
}

function getPatternOverlay(patternId, accent) {
  switch (patternId) {
    case 'dot_matrix':
      return {
        backgroundImage: 'radial-gradient(rgba(255,255,255,0.16) 1.2px, transparent 1.2px)',
        backgroundSize: '11px 11px',
      };
    case 'carbon_weave':
      return {
        backgroundImage: 'repeating-linear-gradient(135deg, rgba(255,255,255,0.06) 0px, rgba(255,255,255,0.06) 1px, transparent 1px, transparent 10px)',
      };
    case 'topo_lines':
      return {
        backgroundImage: `repeating-radial-gradient(circle at 85% 15%, ${hexToRgba(accent, 0.14)} 0px, ${hexToRgba(accent, 0.14)} 1px, transparent 1px, transparent 18px)`,
      };
    case 'aurora_glow':
      return {
        backgroundImage: `radial-gradient(circle at 82% 20%, ${hexToRgba(accent, 0.34)}, transparent 60%)`,
      };
    case 'cyber_circuit':
      return {
        backgroundImage: `linear-gradient(90deg, ${hexToRgba(accent, 0.11)} 1px, transparent 1px), linear-gradient(180deg, ${hexToRgba(accent, 0.11)} 1px, transparent 1px)`,
        backgroundSize: '36px 36px',
      };
    default:
      return {
        backgroundImage: 'linear-gradient(rgba(255,255,255,0.06) 1px, transparent 1px), linear-gradient(90deg, rgba(255,255,255,0.06) 1px, transparent 1px)',
        backgroundSize: '24px 24px',
      };
  }
}

function getArtworkBg(cfg) {
  if (cfg.photoDataUrl) {
    return {
      backgroundImage: `url(${cfg.photoDataUrl})`,
      backgroundSize: 'cover',
      backgroundPosition: 'center',
    };
  }
  const found = ARTWORKS.find((a) => a.id === cfg.photoArtworkId) || ARTWORKS[0];
  return { backgroundImage: found.gradient };
}

function SideDecorGraphic({ cfg, mirror = false }) {
  if (cfg.stickerDataUrl) {
    return (
      <img
        src={cfg.stickerDataUrl}
        alt=""
        style={{
          maxWidth: '96%',
          maxHeight: '100%',
          objectFit: 'contain',
          filter: 'drop-shadow(0 6px 12px rgba(0,0,0,0.32))',
        }}
      />
    );
  }

  const decor = cfg.sideDecorId || 'none';
  if (decor === 'none') return null;

  if (decor === 'holiday_buddy') {
    return (
      <svg
        viewBox="0 0 120 120"
        style={{
          height: '102%',
          width: 'auto',
          maxWidth: '100%',
          transform: mirror ? 'scaleX(-1)' : 'none',
          filter: 'drop-shadow(0 6px 10px rgba(0,0,0,0.28))',
        }}
      >
        <defs>
          <linearGradient id="buddyBody" x1="0" y1="0" x2="1" y2="0">
            <stop offset="0%" stopColor="#FEF08A" />
            <stop offset="55%" stopColor="#EAB308" />
            <stop offset="100%" stopColor="#CA8A04" />
          </linearGradient>
          <clipPath id="capsuleClip">
            <rect x="28" y="34" width="46" height="78" rx="23" />
          </clipPath>
        </defs>
        {/* Candy cane */}
        <path
          d="M 88 112 L 88 30 A 13 13 0 0 1 114 30 L 114 40"
          fill="none"
          stroke="#F8FAFC"
          strokeWidth="9"
          strokeLinecap="round"
        />
        <path
          d="M 88 112 L 88 30 A 13 13 0 0 1 114 30 L 114 40"
          fill="none"
          stroke="#DC2626"
          strokeWidth="9"
          strokeDasharray="9 9"
        />
        {/* Ribbon bow on candy cane */}
        <circle cx="88" cy="64" r="5" fill="#16A34A" />
        <path d="M 80 60 L 88 64 L 80 69 Z M 96 60 L 88 64 L 96 69 Z" fill="#DC2626" />

        {/* Capsule Character Body */}
        <g clipPath="url(#capsuleClip)">
          <rect x="28" y="34" width="46" height="78" rx="23" fill="url(#buddyBody)" />
          {/* Denim overalls */}
          <rect x="26" y="79" width="50" height="36" fill="#1D4ED8" />
          <rect x="36" y="71" width="30" height="14" rx="3" fill="#1E40AF" />
          {/* Goggle strap */}
          <rect x="26" y="53" width="50" height="7" fill="#1E293B" />
        </g>

        {/* Arms */}
        <path d="M 29 76 Q 19 84 27 92" fill="none" stroke="#EAB308" strokeWidth="6" strokeLinecap="round" />
        <path d="M 73 74 Q 84 72 88 68" fill="none" stroke="#EAB308" strokeWidth="6" strokeLinecap="round" />
        <circle cx="88" cy="68" r="4.5" fill="#1E293B" />

        {/* Silver Cyclops Goggle */}
        <circle cx="51" cy="56" r="14.5" fill="#CBD5E1" stroke="#64748B" strokeWidth="2" />
        <circle cx="51" cy="56" r="11" fill="#FFFFFF" />
        <circle cx="51" cy="56" r="5.5" fill="#78350F" />
        <circle cx="51" cy="56" r="2.8" fill="#090A0F" />
        <circle cx="49" cy="54" r="1.5" fill="#FFFFFF" />

        {/* Cheerful Grin */}
        <path d="M 42 73 Q 51 80 60 73" fill="#FFFFFF" stroke="#422006" strokeWidth="2" strokeLinecap="round" />

        {/* Cozy Santa Hat */}
        <path d="M 25 42 Q 48 6 12 64 L 30 46 Z" fill="#DC2626" />
        <path d="M 24 41 Q 51 8 76 41 Z" fill="#DC2626" />
        <rect x="22" y="35" width="56" height="11" rx="5.5" fill="#FFFFFF" />
        <circle cx="12" cy="64" r="6.5" fill="#FFFFFF" />
      </svg>
    );
  }

  if (decor === 'winter_crystal') {
    return (
      <svg viewBox="0 0 100 100" style={{ width: '76%', height: '76%' }}>
        <defs>
          <radialGradient id="crysGrad" cx="35%" cy="30%" r="70%">
            <stop offset="0%" stopColor="rgba(255,255,255,0.92)" />
            <stop offset="100%" stopColor={hexToRgba(cfg.accentColorHex, 0.24)} />
          </radialGradient>
        </defs>
        <circle cx="50" cy="50" r="32" fill="url(#crysGrad)" stroke="rgba(255,255,255,0.65)" strokeWidth="1.5" />
        <ellipse cx="50" cy="50" rx="44" ry="13" fill="none" stroke={hexToRgba(cfg.accentColorHex, 0.7)} strokeWidth="1.8" transform="rotate(-16 50 50)" />
      </svg>
    );
  }

  if (decor === 'neon_prism') {
    return (
      <svg viewBox="0 0 100 100" style={{ width: '74%', height: '74%' }}>
        {[34, 24, 14].map((r, idx) => (
          <rect
            key={r}
            x={50 - r}
            y={50 - r}
            width={r * 2}
            height={r * 2}
            rx={r * 0.38}
            fill="none"
            stroke={hexToRgba(cfg.accentColorHex, 0.78 - idx * 0.22)}
            strokeWidth="2.2"
            transform={`rotate(${idx * 12} 50 50)`}
          />
        ))}
      </svg>
    );
  }

  return (
    <svg viewBox="0 0 100 100" style={{ width: '78%', height: '78%' }}>
      <circle cx="58" cy="40" r="26" fill="rgba(255,255,255,0.36)" />
      <circle cx="36" cy="64" r="18" fill="rgba(255,255,255,0.24)" />
    </svg>
  );
}

function ArcGauge({ pct, size = 62, stroke = 6, accent, track = 'rgba(255,255,255,0.16)', children }) {
  const r = (size - stroke) / 2;
  const c = 2 * Math.PI * r;
  const arcLen = c * 0.75;
  const dash = arcLen * Math.max(0.04, Math.min(1, pct / 100));
  return (
    <div style={{ position: 'relative', width: size, height: size, display: 'grid', placeItems: 'center', flexShrink: 0 }}>
      <svg width={size} height={size} style={{ transform: 'rotate(135deg)' }}>
        <circle
          cx={size / 2}
          cy={size / 2}
          r={r}
          fill="none"
          stroke={track}
          strokeWidth={stroke}
          strokeDasharray={`${arcLen} ${c}`}
          strokeLinecap="round"
        />
        <circle
          cx={size / 2}
          cy={size / 2}
          r={r}
          fill="none"
          stroke={accent}
          strokeWidth={stroke}
          strokeDasharray={`${dash} ${c}`}
          strokeLinecap="round"
        />
      </svg>
      <div style={{ position: 'absolute', inset: 0, display: 'grid', placeItems: 'center' }}>{children}</div>
    </div>
  );
}

export function WidgetRenderer({ config, now, telemetry, compact = false, onToggleChecklistItem }) {
  const cfg = config;
  const fontObj = FONTS.find((f) => f.id === cfg.fontFamily) || FONTS[0];
  const scale = (cfg.fontScale || 1) * (compact ? 0.84 : 1);
  const pad = Math.round((cfg.size === 'PILL' ? 11 : 15) * (cfg.paddingScale || 1) * (compact ? 0.85 : 1));
  const radius = Math.round(cfg.cornerRadiusDp * (compact ? 0.82 : 1));

  const hours24 = now.getHours();
  const hours = cfg.use24Hour ? hours24 : ((hours24 + 11) % 12) + 1;
  const hh = String(hours).padStart(2, '0');
  const mm = String(now.getMinutes()).padStart(2, '0');
  const ss = String(now.getSeconds()).padStart(2, '0');
  const timeMain = cfg.showSeconds ? `${hh}:${mm}:${ss}` : `${hh}:${mm}`;

  const weekdayLong = now.toLocaleDateString('ru-RU', { weekday: 'long' });
  const weekdayShort = now.toLocaleDateString('ru-RU', { weekday: 'short' }).replace('.', '');
  const fullDateRu = now.toLocaleDateString('ru-RU', { day: 'numeric', month: 'long', year: 'numeric' });
  const shortDateRu = now.toLocaleDateString('ru-RU', { day: 'numeric', month: 'short' }).replace('.', '');

  const applyCase = (s) => (cfg.isUppercase ? String(s).toUpperCase() : String(s));
  const alignMap = { LEFT: 'flex-start', CENTER: 'center', RIGHT: 'flex-end' };
  const textAlignCss = cfg.textAlign.toLowerCase();

  // Compute background surface style
  let surfaceStyle = {};
  if (cfg.bgMode === 'SOLID') {
    surfaceStyle = { backgroundColor: hexToRgba(cfg.bgColorHex, cfg.bgOpacity) };
  } else if (cfg.bgMode === 'GRADIENT') {
    surfaceStyle = {
      backgroundImage: `linear-gradient(${cfg.gradientAngle}deg, ${hexToRgba(cfg.bgColorHex, cfg.bgOpacity)}, ${hexToRgba(cfg.bgColor2Hex, cfg.bgOpacity)})`,
    };
  } else if (cfg.bgMode === 'LIQUID_GLASS') {
    const a = Math.min(0.92, Math.max(0.24, cfg.bgOpacity));
    surfaceStyle = {
      backgroundImage: `radial-gradient(circle at 84% 16%, ${hexToRgba(cfg.accentColorHex, 0.22)}, transparent 58%), linear-gradient(180deg, rgba(255,255,255,0.14) 0%, rgba(255,255,255,0) 44%), linear-gradient(${cfg.gradientAngle}deg, ${hexToRgba(cfg.bgColorHex, a)}, ${hexToRgba(cfg.bgColor2Hex, a * 0.82)})`,
      backdropFilter: 'blur(18px) saturate(150%)',
      WebkitBackdropFilter: 'blur(18px) saturate(150%)',
    };
  } else if (cfg.bgMode === 'PATTERN') {
    surfaceStyle = {
      backgroundColor: hexToRgba(cfg.bgColorHex, cfg.bgOpacity),
      ...getPatternOverlay(cfg.patternId, cfg.accentColorHex),
    };
  } else if (cfg.bgMode === 'PHOTO') {
    surfaceStyle = getArtworkBg(cfg);
  }

  // Border / Card frame style
  const borderCss = cfg.cardStyle === 'ORIGIN_SPECULAR'
    ? 'none'
    : cfg.borderWidthDp > 0.05
      ? `${cfg.borderWidthDp}px solid ${cfg.cardStyle === 'NEON_GLOW' ? cfg.accentColorHex : cfg.borderColorHex}`
      : 'none';

  const boxShadowCss = cfg.cardStyle === 'NEON_GLOW'
    ? `0 0 22px ${hexToRgba(cfg.accentColorHex, 0.34)}, inset 0 0 12px ${hexToRgba(cfg.accentColorHex, 0.14)}`
    : cfg.cardStyle === 'ORIGIN_SPECULAR'
      ? '0 10px 26px rgba(0,0,0,0.34), inset 0 1px 0 rgba(255,255,255,0.22)'
      : '0 8px 20px rgba(0,0,0,0.28)';

  const aspectMap = {
    PILL: '2.18 / 1',
    SMALL: '1 / 1',
    MEDIUM: '2.12 / 1',
    LARGE: '1 / 1',
  };

  const renderInner = () => {
    const styleKey = cfg.size === 'PILL' && !['atomic_capsule', 'origin_liquid_clock', 'analog_swiss', 'stacked_duo_clock'].includes(cfg.templateStyle)
      ? 'atomic_capsule'
      : cfg.templateStyle;

    switch (styleKey) {
      case 'stacked_duo_clock': {
        const layout = cfg.clockLayout || 'STACKED_LEFT';
        const italicCss = cfg.clockItalic !== false ? 'italic' : 'normal';
        const minOpacity = cfg.duoMinuteOpacity ?? 0.48;
        const minBaseHex = (cfg.accentColorHex || '').toLowerCase() === (cfg.textColorHex || '').toLowerCase()
          ? cfg.textColorHex
          : cfg.accentColorHex;
        const minColor = hexToRgba(minBaseHex, minOpacity);
        const isWide = cfg.size === 'MEDIUM' || cfg.size === 'PILL';

        const baseNumSize = cfg.size === 'PILL'
          ? 38
          : cfg.size === 'SMALL'
            ? 56
            : cfg.size === 'LARGE'
              ? 88
              : 76;

        const duoNumberBlock = (fontPx, alignItems = 'center') => (
          <div
            style={{
              display: 'flex',
              flexDirection: 'column',
              alignItems,
              justifyContent: 'center',
              lineHeight: 0.76,
              fontStyle: italicCss,
              fontWeight: 900,
              letterSpacing: -3,
              position: 'relative',
              filter: 'drop-shadow(0 4px 10px rgba(0,0,0,0.22))',
            }}
          >
            <span
              style={{
                fontSize: fontPx * scale,
                color: cfg.textColorHex,
                position: 'relative',
                zIndex: 2,
                transform: cfg.clockItalic !== false ? 'skewX(-6deg) translateX(3px)' : 'none',
              }}
            >
              {hh}
            </span>
            <span
              style={{
                fontSize: fontPx * scale,
                color: minColor,
                position: 'relative',
                zIndex: 1,
                marginTop: -fontPx * scale * 0.09,
                transform: cfg.clockItalic !== false ? 'skewX(-6deg) translateX(-3px)' : 'none',
              }}
            >
              {mm}
            </span>
          </div>
        );

        if (layout === 'STACKED_LEFT' || layout === 'STACKED_RIGHT') {
          const onLeft = layout === 'STACKED_LEFT';
          return (
            <div
              style={{
                display: 'flex',
                flexDirection: onLeft ? 'row' : 'row-reverse',
                alignItems: 'center',
                justifyContent: 'space-between',
                width: '100%',
                height: '100%',
                position: 'relative',
                padding: isWide ? '0 6px' : 0,
              }}
            >
              <div
                style={{
                  width: isWide ? '48%' : '62%',
                  height: '100%',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: onLeft ? 'flex-start' : 'flex-end',
                  paddingLeft: onLeft && isWide ? 8 : 0,
                  paddingRight: !onLeft && isWide ? 8 : 0,
                }}
              >
                {duoNumberBlock(baseNumSize)}
              </div>
              <div
                style={{
                  width: isWide ? '52%' : '38%',
                  height: '112%',
                  marginBottom: -pad * 1.2,
                  display: 'flex',
                  alignItems: 'flex-end',
                  justifyContent: 'center',
                  pointerEvents: 'none',
                }}
              >
                <SideDecorGraphic cfg={cfg} mirror={!onLeft} />
              </div>
              {cfg.showDate && (
                <span
                  style={{
                    position: 'absolute',
                    top: 0,
                    [onLeft ? 'right' : 'left']: 2,
                    fontSize: 10 * scale,
                    fontWeight: 700,
                    fontStyle: italicCss,
                    color: cfg.subtextColorHex,
                  }}
                >
                  {`${weekdayShort} ${shortDateRu}`.toLowerCase()}
                </span>
              )}
            </div>
          );
        }

        if (layout === 'STACKED_CENTER') {
          return (
            <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', height: '100%', position: 'relative' }}>
              {duoNumberBlock(baseNumSize * (cfg.showDate ? 0.9 : 1))}
              {cfg.showDate && (
                <div style={{ fontSize: 9.5 * scale, fontWeight: 800, color: cfg.subtextColorHex, marginTop: 6, letterSpacing: 0.6 }}>
                  {`${weekdayShort} · ${shortDateRu}`.toUpperCase()}
                </div>
              )}
            </div>
          );
        }

        if (layout === 'CORNER_SPLIT') {
          const reverse = cfg.textAlign === 'RIGHT';
          const cornerFont = baseNumSize * 0.92;
          return (
            <div style={{ position: 'relative', width: '100%', height: '100%' }}>
              <span
                style={{
                  position: 'absolute',
                  top: -2,
                  [reverse ? 'right' : 'left']: 4,
                  fontSize: cornerFont * scale,
                  fontWeight: 900,
                  fontStyle: italicCss,
                  lineHeight: 0.86,
                  letterSpacing: -2,
                  color: cfg.textColorHex,
                  zIndex: 2,
                }}
              >
                {hh}
              </span>
              <span
                style={{
                  position: 'absolute',
                  bottom: -2,
                  [reverse ? 'left' : 'right']: 4,
                  fontSize: cornerFont * scale,
                  fontWeight: 900,
                  fontStyle: italicCss,
                  lineHeight: 0.86,
                  letterSpacing: -2,
                  color: minColor,
                  zIndex: 1,
                }}
              >
                {mm}
              </span>
              {cfg.showDate && (
                <span
                  style={{
                    position: 'absolute',
                    bottom: 2,
                    [reverse ? 'right' : 'left']: 4,
                    fontSize: 10 * scale,
                    fontWeight: 700,
                    fontStyle: italicCss,
                    color: cfg.subtextColorHex,
                  }}
                >
                  {`${weekdayShort} ${now.getDate()} · ${telemetry.batteryPct}%`}
                </span>
              )}
            </div>
          );
        }

        // TOP_INLINE or BOTTOM_INLINE
        const atTop = layout === 'TOP_INLINE';
        const inlineFont = baseNumSize * 0.88;
        return (
          <div
            style={{
              display: 'flex',
              flexDirection: atTop ? 'column' : 'column-reverse',
              justifyContent: 'space-between',
              alignItems: alignMap[cfg.textAlign],
              width: '100%',
              height: '100%',
              position: 'relative',
            }}
          >
            <div
              style={{
                display: 'inline-flex',
                alignItems: 'baseline',
                fontStyle: italicCss,
                fontWeight: 900,
                lineHeight: 0.86,
                letterSpacing: -2,
                zIndex: 2,
              }}
            >
              <span style={{ fontSize: inlineFont * scale, color: cfg.textColorHex, position: 'relative', zIndex: 2 }}>
                {hh}
              </span>
              <span style={{ fontSize: inlineFont * scale, color: minColor, marginLeft: -inlineFont * scale * 0.08, position: 'relative', zIndex: 1 }}>
                {mm}
              </span>
            </div>
            {cfg.showDate && (
              <div style={{ fontSize: 10 * scale, fontWeight: 800, color: cfg.subtextColorHex, letterSpacing: 0.5, zIndex: 2 }}>
                {`${weekdayLong}, ${shortDateRu}`.toUpperCase()}
              </div>
            )}
            <div
              style={{
                position: 'absolute',
                right: 0,
                [atTop ? 'bottom' : 'top']: -pad * 0.6,
                height: '78%',
                width: '40%',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                pointerEvents: 'none',
                opacity: 0.92,
              }}
            >
              <SideDecorGraphic cfg={cfg} />
            </div>
          </div>
        );
      }

      case 'frosted_ring_status': {
        return (
          <div style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between', alignItems: 'flex-start', height: '100%' }}>
            <ArcGauge
              pct={telemetry.batteryPct}
              size={compact ? 44 : 54}
              stroke={compact ? 6.5 : 8}
              accent={cfg.accentColorHex}
              track="rgba(255,255,255,0.22)"
            />
            <div>
              <div
                style={{
                  fontFamily: "'Georgia', 'Times New Roman', serif",
                  fontStyle: 'italic',
                  fontSize: 13.5 * scale,
                  color: cfg.subtextColorHex,
                  lineHeight: 1.05,
                  marginBottom: 1,
                }}
              >
                {`${weekdayShort} ${String(now.getDate()).padStart(2, '0')}`.toLowerCase()}
              </div>
              <div style={{ fontSize: 28 * scale, fontWeight: 900, color: cfg.textColorHex, lineHeight: 1, letterSpacing: -0.6 }}>
                {telemetry.batteryPct}%
              </div>
            </div>
          </div>
        );
      }

      case 'origin_liquid_clock': {
        const fontSize = cfg.size === 'SMALL' ? 34 : cfg.size === 'LARGE' ? 54 : cfg.size === 'PILL' ? 26 : 46;
        return (
          <div style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between', height: '100%', alignItems: alignMap[cfg.textAlign] }}>
            <div style={{ display: 'inline-flex', alignItems: 'center', gap: 6, background: 'rgba(8,10,16,0.52)', padding: '3px 10px', borderRadius: 999, border: '1px solid rgba(255,255,255,0.12)' }}>
              <span style={{ width: 7, height: 7, borderRadius: '50%', background: cfg.accentColorHex }} />
              <span style={{ fontSize: 10 * scale, fontWeight: 800, letterSpacing: 0.6, color: cfg.textColorHex }}>
                ORIGIN 7 · {telemetry.batteryPct}%
              </span>
            </div>
            <div
              style={{
                fontSize: fontSize * scale,
                fontWeight: 900,
                lineHeight: 1,
                letterSpacing: -1.2,
                background: `linear-gradient(180deg, #FFFFFF 15%, ${hexToRgba(cfg.textColorHex, 0.72)} 100%)`,
                WebkitBackgroundClip: 'text',
                WebkitTextFillColor: 'transparent',
              }}
            >
              {timeMain}
            </div>
            {cfg.showDate && cfg.size !== 'PILL' && (
              <div style={{ fontSize: 10.5 * scale, fontWeight: 700, color: cfg.subtextColorHex, letterSpacing: 0.7 }}>
                { `${weekdayLong} · ${shortDateRu}`.toUpperCase() }
              </div>
            )}
          </div>
        );
      }

      case 'atomic_capsule': {
        return (
          <div style={{ display: 'flex', alignItems: 'center', gap: 12, height: '100%' }}>
            <ArcGauge pct={telemetry.batteryPct} size={compact ? 42 : 52} stroke={5} accent={cfg.accentColorHex}>
              <span style={{ fontSize: 10.5 * scale, fontWeight: 800, color: cfg.textColorHex }}>{telemetry.batteryPct}</span>
            </ArcGauge>
            <div style={{ display: 'flex', flexDirection: 'column', justifyContent: 'center', minWidth: 0 }}>
              <div style={{ fontSize: 22 * scale, fontWeight: 900, lineHeight: 1.05, color: cfg.textColorHex }}>
                {hh}:{mm}
              </div>
              <div style={{ fontSize: 9.5 * scale, fontWeight: 800, color: cfg.accentColorHex, letterSpacing: 0.5, whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>
                {`${weekdayShort}, ${shortDateRu}`.toUpperCase()}
              </div>
            </div>
          </div>
        );
      }

      case 'origin_vibe_badge': {
        const words = (cfg.quoteText || 'FLOW STATE').toUpperCase().split(' ').slice(0, 2);
        return (
          <div style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between', height: '100%' }}>
            <div>
              <span
                style={{
                  display: 'inline-block',
                  transform: 'rotate(-4deg)',
                  background: cfg.accentColorHex,
                  color: '#090A0F',
                  padding: '3px 10px',
                  borderRadius: 999,
                  fontSize: 9.5 * scale,
                  fontWeight: 900,
                  letterSpacing: 0.7,
                }}
              >
                {(cfg.quoteAuthor || 'ORIGIN 7').toUpperCase()}
              </span>
            </div>
            <div>
              {words.map((w, idx) => (
                <div key={idx} style={{ fontSize: 21 * scale, fontWeight: 900, lineHeight: 1.02, letterSpacing: -0.5, color: cfg.textColorHex }}>
                  {w}
                </div>
              ))}
            </div>
            <div style={{ textAlign: 'right', fontSize: 10.5 * scale, fontWeight: 800, color: cfg.accentColorHex }}>
              {hh}:{mm}
            </div>
          </div>
        );
      }

      case 'flip_retro': {
        const cards = cfg.showSeconds && cfg.size !== 'SMALL'
          ? [{ lbl: 'HR', v: hh }, { lbl: 'MIN', v: mm }, { lbl: 'SEC', v: ss, accent: true }]
          : [{ lbl: 'HR', v: hh }, { lbl: 'MIN', v: mm }];
        return (
          <div style={{ display: 'flex', alignItems: 'center', gap: 8, height: '100%' }}>
            {cards.map((c) => (
              <div
                key={c.lbl}
                style={{
                  flex: 1,
                  height: '86%',
                  background: 'rgba(20, 23, 34, 0.86)',
                  border: '1px solid rgba(255,255,255,0.12)',
                  borderRadius: 12,
                  position: 'relative',
                  display: 'grid',
                  placeItems: 'center',
                  overflow: 'hidden',
                }}
              >
                <span style={{ position: 'absolute', top: 5, left: 7, fontSize: 8.5 * scale, fontFamily: 'monospace', fontWeight: 800, color: cfg.accentColorHex }}>
                  {c.lbl}
                </span>
                <span style={{ fontSize: (cards.length === 3 ? 30 : 38) * scale, fontWeight: 900, color: c.accent ? cfg.accentColorHex : cfg.textColorHex }}>
                  {c.v}
                </span>
                <div style={{ position: 'absolute', left: 0, right: 0, top: '50%', height: 2, background: 'rgba(6,7,11,0.88)' }} />
              </div>
            ))}
          </div>
        );
      }

      case 'analog_swiss': {
        const secDeg = now.getSeconds() * 6;
        const minDeg = now.getMinutes() * 6 + now.getSeconds() * 0.1;
        const hrDeg = (now.getHours() % 12) * 30 + now.getMinutes() * 0.5;
        const dialSize = cfg.size === 'MEDIUM' ? (compact ? 96 : 112) : '88%';
        return (
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: cfg.size === 'MEDIUM' ? 'flex-start' : 'center', gap: 14, height: '100%' }}>
            <svg viewBox="0 0 100 100" style={{ width: dialSize, height: dialSize, maxHeight: '100%', flexShrink: 0 }}>
              <circle cx="50" cy="50" r="46" fill="none" stroke="rgba(255,255,255,0.16)" strokeWidth="1.5" />
              {Array.from({ length: 12 }).map((_, i) => {
                const a = ((i * 30 - 90) * Math.PI) / 180;
                return (
                  <line
                    key={i}
                    x1={50 + Math.cos(a) * 38}
                    y1={50 + Math.sin(a) * 38}
                    x2={50 + Math.cos(a) * 44}
                    y2={50 + Math.sin(a) * 44}
                    stroke={i === 0 ? cfg.accentColorHex : cfg.textColorHex}
                    strokeWidth={i % 3 === 0 ? 2.2 : 1.3}
                    strokeLinecap="round"
                  />
                );
              })}
              <line x1="50" y1="50" x2={50 + Math.cos(((hrDeg - 90) * Math.PI) / 180) * 24} y2={50 + Math.sin(((hrDeg - 90) * Math.PI) / 180) * 24} stroke={cfg.textColorHex} strokeWidth="3.6" strokeLinecap="round" />
              <line x1="50" y1="50" x2={50 + Math.cos(((minDeg - 90) * Math.PI) / 180) * 34} y2={50 + Math.sin(((minDeg - 90) * Math.PI) / 180) * 34} stroke={cfg.textColorHex} strokeWidth="2.4" strokeLinecap="round" />
              <line x1="50" y1="50" x2={50 + Math.cos(((secDeg - 90) * Math.PI) / 180) * 38} y2={50 + Math.sin(((secDeg - 90) * Math.PI) / 180) * 38} stroke={cfg.accentColorHex} strokeWidth="1.4" strokeLinecap="round" />
              <circle cx="50" cy="50" r="3.2" fill={cfg.accentColorHex} />
            </svg>
            {cfg.size === 'MEDIUM' && (
              <div>
                <div style={{ fontSize: 22 * scale, fontWeight: 900, color: cfg.textColorHex }}>{hh}:{mm}</div>
                <div style={{ fontSize: 10.5 * scale, color: cfg.subtextColorHex, fontWeight: 700 }}>{`${weekdayShort}, ${shortDateRu}`.toUpperCase()}</div>
              </div>
            )}
          </div>
        );
      }

      case 'dot_matrix': {
        const chars = `${hh}:${mm}`.split('');
        const activeDots = Math.max(1, Math.round((now.getSeconds() / 60) * 14));
        return (
          <div style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between', height: '100%' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
              <span className="pulse-dot" style={{ width: 7, height: 7, borderRadius: '50%', background: cfg.accentColorHex }} />
              <span style={{ fontSize: 9.5 * scale, fontFamily: 'monospace', fontWeight: 800, color: cfg.subtextColorHex }}>
                ORIGIN.DOT // LIVE
              </span>
            </div>
            <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: compact ? 4 : 6 }}>
              {chars.map((ch, idx) => {
                const grid = GLYPHS_5X7[ch] || GLYPHS_5X7['0'];
                const cols = grid[0].length;
                const dotSize = cfg.size === 'SMALL' ? 3.2 : compact ? 4.2 : 5.4;
                return (
                  <div key={idx} style={{ display: 'grid', gridTemplateColumns: `repeat(${cols}, ${dotSize}px)`, gap: 1.8 }}>
                    {grid.flatMap((row, r) =>
                      row.split('').map((bit, c) => (
                        <span
                          key={`${r}-${c}`}
                          style={{
                            width: dotSize,
                            height: dotSize,
                            borderRadius: '50%',
                            background: bit === '1'
                              ? (ch === ':' ? cfg.accentColorHex : cfg.textColorHex)
                              : 'rgba(255,255,255,0.08)',
                          }}
                        />
                      ))
                    )}
                  </div>
                );
              })}
            </div>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              {Array.from({ length: 14 }).map((_, i) => (
                <span
                  key={i}
                  style={{
                    width: 4.5,
                    height: 4.5,
                    borderRadius: '50%',
                    background: i < activeDots ? cfg.accentColorHex : 'rgba(255,255,255,0.15)',
                  }}
                />
              ))}
            </div>
          </div>
        );
      }

      case 'xpanel_command': {
        if (cfg.size === 'SMALL') {
          return (
            <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'space-between', height: '100%' }}>
              <ArcGauge pct={telemetry.batteryPct} size={compact ? 68 : 82} stroke={7} accent={cfg.accentColorHex}>
                <span style={{ fontSize: 16 * scale, fontWeight: 900, color: cfg.textColorHex }}>{telemetry.batteryPct}%</span>
              </ArcGauge>
              <div style={{ fontSize: 9.5 * scale, fontWeight: 800, color: cfg.subtextColorHex }}>
                {telemetry.isCharging ? '⚡ ЗАРЯДКА' : 'БАТАРЕЯ'} · {telemetry.tempC}°C
              </div>
            </div>
          );
        }
        return (
          <div style={{ display: 'grid', gridTemplateColumns: '0.88fr 1.12fr', gap: 8, height: '100%' }}>
            <div style={{ background: 'rgba(255,255,255,0.05)', borderRadius: 12, padding: 8, display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'space-between' }}>
              <ArcGauge pct={telemetry.batteryPct} size={compact ? 52 : 62} stroke={5.5} accent={cfg.accentColorHex}>
                <span style={{ fontSize: 11.5 * scale, fontWeight: 900, color: cfg.textColorHex }}>{telemetry.batteryPct}%</span>
              </ArcGauge>
              <div style={{ textAlign: 'center' }}>
                <div style={{ fontSize: 16 * scale, fontWeight: 900, color: cfg.textColorHex, lineHeight: 1.05 }}>{hh}:{mm}</div>
                <div style={{ fontSize: 8 * scale, color: cfg.subtextColorHex, fontWeight: 700 }}>
                  {cfg.showDeviceInfo ? telemetry.deviceName : 'ORIGIN X-PANEL'}
                </div>
              </div>
            </div>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
              <div style={{ flex: 1, background: 'rgba(255,255,255,0.05)', borderRadius: 12, padding: '7px 10px', display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 9.5 * scale, fontWeight: 800 }}>
                  <span style={{ color: cfg.subtextColorHex }}>RAM ПАМЯТЬ</span>
                  <span style={{ color: cfg.textColorHex }}>{telemetry.ramUsed} / 16 ГБ</span>
                </div>
                <div style={{ height: 5.5, background: 'rgba(255,255,255,0.14)', borderRadius: 99 }}>
                  <div style={{ width: `${(telemetry.ramUsed / 16) * 100}%`, height: '100%', background: cfg.accentColorHex, borderRadius: 99 }} />
                </div>
              </div>
              <div style={{ flex: 1, background: 'rgba(255,255,255,0.05)', borderRadius: 12, padding: '7px 10px', display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 9.5 * scale, fontWeight: 800 }}>
                  <span style={{ color: cfg.subtextColorHex }}>ХРАНИЛИЩЕ</span>
                  <span style={{ color: cfg.textColorHex }}>{telemetry.storageUsed}/256 ГБ</span>
                </div>
                <div style={{ height: 5.5, background: 'rgba(255,255,255,0.14)', borderRadius: 99 }}>
                  <div style={{ width: `${(telemetry.storageUsed / 256) * 100}%`, height: '100%', background: cfg.accentColorHex, borderRadius: 99 }} />
                </div>
              </div>
            </div>
          </div>
        );
      }

      case 'battery_radial': {
        return (
          <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'space-between', height: '100%' }}>
            <ArcGauge pct={telemetry.batteryPct} size={compact ? 72 : 88} stroke={7.5} accent={cfg.accentColorHex}>
              <span style={{ fontSize: 18 * scale, fontWeight: 900, color: cfg.textColorHex }}>{telemetry.batteryPct}%</span>
            </ArcGauge>
            <div style={{ fontSize: 9.5 * scale, fontWeight: 800, color: cfg.subtextColorHex }}>
              {telemetry.isCharging ? '⚡ БЫСТРАЯ ЗАРЯДКА' : 'БАТАРЕЯ'} · {telemetry.tempC}°C
            </div>
          </div>
        );
      }

      case 'calendar_month': {
        const year = now.getFullYear();
        const month = now.getMonth();
        const daysInMonth = new Date(year, month + 1, 0).getDate();
        const firstDayRaw = new Date(year, month, 1).getDay();
        const offset = cfg.mondayFirst ? (firstDayRaw + 6) % 7 : firstDayRaw;
        const headers = cfg.mondayFirst ? ['ПН', 'ВТ', 'СР', 'ЧТ', 'ПТ', 'СБ', 'ВС'] : ['ВС', 'ПН', 'ВТ', 'СР', 'ЧТ', 'ПТ', 'СБ'];
        const cells = [...Array(offset).fill(null), ...Array.from({ length: daysInMonth }, (_, i) => i + 1)];
        const monthLabel = now.toLocaleDateString('ru-RU', { month: 'long', year: 'numeric' }).toUpperCase();

        return (
          <div style={{ display: 'flex', flexDirection: 'column', height: '100%', justifyContent: 'space-between' }}>
            <div style={{ fontSize: 11.5 * scale, fontWeight: 900, color: cfg.accentColorHex, letterSpacing: 0.6 }}>
              {monthLabel}
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(7, 1fr)', textAlign: 'center', rowGap: 2 }}>
              {headers.map((h) => (
                <div key={h} style={{ fontSize: 8.5 * scale, fontWeight: 800, color: cfg.subtextColorHex }}>{h}</div>
              ))}
              {cells.map((d, idx) => {
                const isToday = d === now.getDate();
                return (
                  <div
                    key={idx}
                    style={{
                      fontSize: 9.5 * scale,
                      fontWeight: isToday ? 900 : 600,
                      color: isToday ? '#090A0F' : cfg.textColorHex,
                      background: isToday ? cfg.accentColorHex : 'transparent',
                      borderRadius: '50%',
                      width: 19,
                      height: 19,
                      margin: '0 auto',
                      display: 'grid',
                      placeItems: 'center',
                    }}
                  >
                    {d || ''}
                  </div>
                );
              })}
            </div>
          </div>
        );
      }

      case 'calendar_card': {
        const strip = [-2, -1, 0, 1, 2, 3].map((delta) => {
          const dt = new Date(now);
          dt.setDate(now.getDate() + delta);
          return {
            day: dt.getDate(),
            wk: dt.toLocaleDateString('ru-RU', { weekday: 'short' }).slice(0, 2).toUpperCase(),
            active: delta === 0,
          };
        });
        return (
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', height: '100%', gap: 10 }}>
            <div style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between', height: '100%' }}>
              <span style={{ fontSize: 10 * scale, fontWeight: 800, color: cfg.accentColorHex }}>{weekdayLong.toUpperCase()}</span>
              <span style={{ fontSize: 40 * scale, fontWeight: 900, lineHeight: 0.95, color: cfg.textColorHex }}>{now.getDate()}</span>
              <span style={{ fontSize: 10.5 * scale, color: cfg.subtextColorHex, fontWeight: 600 }}>
                {applyCase(now.toLocaleDateString('ru-RU', { month: 'long', year: 'numeric' }))}
              </span>
            </div>
            {cfg.size !== 'SMALL' && (
              <div style={{ display: 'flex', gap: 4, flex: 1, justifyContent: 'flex-end' }}>
                {strip.map((s, i) => (
                  <div
                    key={i}
                    style={{
                      padding: '6px 5px',
                      borderRadius: 10,
                      background: s.active ? cfg.accentColorHex : 'rgba(255,255,255,0.04)',
                      color: s.active ? '#090A0F' : cfg.textColorHex,
                      textAlign: 'center',
                      minWidth: 26,
                    }}
                  >
                    <div style={{ fontSize: 8 * scale, fontWeight: 800, opacity: s.active ? 0.9 : 0.6 }}>{s.wk}</div>
                    <div style={{ fontSize: 11 * scale, fontWeight: 900, marginTop: 3 }}>{s.day}</div>
                  </div>
                ))}
              </div>
            )}
          </div>
        );
      }

      case 'weather_forecast':
      case 'weather_minimal': {
        const tempVal = cfg.useCelsius ? cfg.weatherTempC : Math.round((cfg.weatherTempC * 9) / 5 + 32);
        const unitSym = cfg.useCelsius ? '°C' : '°F';
        const tempStr = `${tempVal > 0 ? `+${tempVal}` : tempVal}${unitSym}`;
        const condNames = { SUNNY: 'Ясно ☀', PARTLY_CLOUDY: 'Облачно ⛅', SNOW: 'Снегопад ❄', RAIN: 'Дождь 🌧', STORM: 'Гроза ⚡' };
        return (
          <div style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between', height: '100%' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <span style={{ fontSize: 10.5 * scale, fontWeight: 800, color: cfg.accentColorHex }}>{cfg.weatherCity.toUpperCase()}</span>
              <span style={{ fontSize: 11 * scale, fontWeight: 700, color: cfg.subtextColorHex }}>{hh}:{mm}</span>
            </div>
            <div style={{ display: 'flex', alignItems: 'baseline', justifyContent: 'space-between' }}>
              <span style={{ fontSize: 34 * scale, fontWeight: 900, color: cfg.textColorHex, lineHeight: 1 }}>{tempStr}</span>
              {cfg.size !== 'SMALL' && (
                <div style={{ display: 'flex', gap: 10 }}>
                  {[1, 2, 3].map((step) => {
                    const hr = String((now.getHours() + step * 3) % 24).padStart(2, '0');
                    const dT = tempVal + (step === 2 ? 1 : -1);
                    return (
                      <div key={step} style={{ textAlign: 'center' }}>
                        <div style={{ fontSize: 8.5 * scale, color: cfg.subtextColorHex }}>{hr}:00</div>
                        <div style={{ fontSize: 10.5 * scale, fontWeight: 800, color: cfg.textColorHex }}>{dT > 0 ? `+${dT}` : dT}°</div>
                      </div>
                    );
                  })}
                </div>
              )}
            </div>
            <div style={{ fontSize: 10.5 * scale, fontWeight: 700, color: cfg.subtextColorHex }}>
              {condNames[cfg.weatherCondition] || 'Облачно'}
            </div>
          </div>
        );
      }

      case 'photo_polaroid': {
        return (
          <div style={{ display: 'flex', flexDirection: 'column', height: '100%', gap: 7 }}>
            <div
              style={{
                flex: 1,
                borderRadius: 10,
                position: 'relative',
                overflow: 'hidden',
                ...getArtworkBg(cfg),
              }}
            >
              {cfg.showDateStamp && (
                <span
                  style={{
                    position: 'absolute',
                    right: 7,
                    bottom: 5,
                    fontFamily: 'monospace',
                    fontSize: 9 * scale,
                    fontWeight: 800,
                    color: '#FF8A3D',
                    textShadow: '0 1px 4px rgba(0,0,0,0.9)',
                  }}
                >
                  &apos;{String(now.getFullYear()).slice(-2)} {String(now.getMonth() + 1).padStart(2, '0')} {String(now.getDate()).padStart(2, '0')}
                </span>
              )}
            </div>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '0 2px' }}>
              <span style={{ fontSize: 10.5 * scale, fontWeight: 800, color: cfg.textColorHex, whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>
                {applyCase(cfg.photoCaption || 'KROMA POLAROID')}
              </span>
              <span style={{ width: 7, height: 7, borderRadius: '50%', background: cfg.accentColorHex, flexShrink: 0 }} />
            </div>
          </div>
        );
      }

      case 'photo_frame': {
        return (
          <div style={{ display: 'flex', flexDirection: 'column', justifyContent: 'flex-end', height: '100%' }}>
            <div
              style={{
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center',
                background: 'rgba(8, 10, 16, 0.72)',
                backdropFilter: 'blur(10px)',
                padding: '5px 11px',
                borderRadius: 999,
                border: '1px solid rgba(255,255,255,0.14)',
              }}
            >
              <span style={{ fontSize: 10 * scale, fontWeight: 800, color: '#FFFFFF' }}>{cfg.photoCaption || 'ORIGIN FRAME'}</span>
              <span style={{ fontSize: 10 * scale, fontWeight: 800, color: cfg.accentColorHex }}>{hh}:{mm}</span>
            </div>
          </div>
        );
      }

      case 'countdown_event': {
        const target = new Date(cfg.eventDateIso || '2027-01-01');
        const diffMs = target.getTime() - now.getTime();
        const rawDays = Math.ceil(diffMs / (1000 * 60 * 60 * 24));
        const days = cfg.countUpMode ? Math.abs(rawDays) : Math.max(0, rawDays);
        const pct = Math.max(12, Math.min(100, Math.round((1 - Math.min(365, days) / 365) * 100)));

        return (
          <div style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between', height: '100%' }}>
            <div>
              <div style={{ fontSize: 9 * scale, fontWeight: 800, color: cfg.accentColorHex, letterSpacing: 0.6 }}>
                {cfg.countUpMode ? 'ДНЕЙ ПРОШЛО' : 'ОСТАЛОСЬ ДНЕЙ'}
              </div>
              <div style={{ fontSize: 13 * scale, fontWeight: 800, color: cfg.textColorHex, marginTop: 2 }}>
                {applyCase(cfg.eventTitle || 'Событие')}
              </div>
            </div>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'baseline' }}>
              <span style={{ fontSize: 34 * scale, fontWeight: 900, lineHeight: 1, color: cfg.textColorHex }}>{days}</span>
              <span style={{ fontSize: 10 * scale, color: cfg.subtextColorHex }}>{cfg.eventDateIso}</span>
            </div>
            <div style={{ height: 5, background: 'rgba(255,255,255,0.14)', borderRadius: 99 }}>
              <div style={{ width: `${pct}%`, height: '100%', background: cfg.accentColorHex, borderRadius: 99 }} />
            </div>
          </div>
        );
      }

      case 'quote_editorial': {
        return (
          <div style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between', height: '100%' }}>
            <div style={{ fontSize: 26 * scale, lineHeight: 0.7, fontWeight: 900, color: cfg.accentColorHex }}>“</div>
            <div style={{ fontSize: 12 * scale, lineHeight: 1.32, color: cfg.textColorHex, display: '-webkit-box', WebkitLineClamp: 3, WebkitBoxOrient: 'vertical', overflow: 'hidden' }}>
              {applyCase(cfg.quoteText)}
            </div>
            <div style={{ fontSize: 9.5 * scale, fontWeight: 800, color: cfg.subtextColorHex, letterSpacing: 0.5 }}>
              — {(cfg.quoteAuthor || 'KROMA').toUpperCase()}
            </div>
          </div>
        );
      }

      case 'notes_checklist': {
        const list = cfg.checklistItems || [];
        const doneCount = list.filter((i) => i.done).length;
        return (
          <div style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between', height: '100%', gap: 6 }}>
            <div style={{ fontSize: 10.5 * scale, fontWeight: 900, color: cfg.accentColorHex, letterSpacing: 0.5 }}>
              ЗАДАЧИ BENTO · {doneCount}/{list.length}
            </div>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 5, flex: 1, justifyContent: 'center' }}>
              {list.slice(0, cfg.size === 'LARGE' ? 4 : 3).map((item, idx) => (
                <div
                  key={idx}
                  onClick={(e) => {
                    if (onToggleChecklistItem) {
                      e.stopPropagation();
                      onToggleChecklistItem(idx);
                    }
                  }}
                  style={{ display: 'flex', alignItems: 'center', gap: 7, cursor: onToggleChecklistItem ? 'pointer' : 'default' }}
                >
                  <span
                    style={{
                      width: 14,
                      height: 14,
                      borderRadius: 4,
                      background: item.done ? cfg.accentColorHex : 'transparent',
                      border: item.done ? 'none' : `1.5px solid ${cfg.subtextColorHex}`,
                      display: 'grid',
                      placeItems: 'center',
                      color: '#090A0F',
                      fontSize: 10,
                      fontWeight: 900,
                      flexShrink: 0,
                    }}
                  >
                    {item.done ? '✓' : ''}
                  </span>
                  <span
                    style={{
                      fontSize: 11 * scale,
                      color: item.done ? cfg.subtextColorHex : cfg.textColorHex,
                      textDecoration: item.done ? 'line-through' : 'none',
                      whiteSpace: 'nowrap',
                      overflow: 'hidden',
                      textOverflow: 'ellipsis',
                    }}
                  >
                    {item.text}
                  </span>
                </div>
              ))}
            </div>
          </div>
        );
      }

      default: {
        // Digital Bento Clock
        const bigFont = cfg.size === 'SMALL' ? 32 : cfg.size === 'LARGE' ? 50 : 42;
        const dayPct = Math.max(8, Math.round(((now.getHours() * 60 + now.getMinutes()) / 1440) * 100));
        return (
          <div style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between', height: '100%', alignItems: alignMap[cfg.textAlign], textAlign: textAlignCss }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', width: '100%', alignItems: 'center' }}>
              <span
                style={{
                  background: hexToRgba(cfg.accentColorHex, 0.16),
                  color: cfg.accentColorHex,
                  padding: '2px 9px',
                  borderRadius: 999,
                  fontSize: 9.5 * scale,
                  fontWeight: 800,
                }}
              >
                {weekdayLong.toUpperCase()}
              </span>
              {cfg.size !== 'SMALL' && (
                <span style={{ fontSize: 10 * scale, color: cfg.subtextColorHex, fontWeight: 700 }}>
                  ⚡ {telemetry.batteryPct}%
                </span>
              )}
            </div>

            <div style={{ fontSize: bigFont * scale, fontWeight: 900, lineHeight: 1, color: cfg.textColorHex, letterSpacing: -1 }}>
              {timeMain}
            </div>

            <div style={{ width: '100%' }}>
              {cfg.showDate && (
                <div style={{ fontSize: 10.5 * scale, color: cfg.subtextColorHex, marginBottom: 5 }}>
                  {applyCase(fullDateRu)}
                </div>
              )}
              <div style={{ height: 3, background: 'rgba(255,255,255,0.12)', borderRadius: 99 }}>
                <div style={{ width: `${dayPct}%`, height: '100%', background: cfg.accentColorHex, borderRadius: 99 }} />
              </div>
            </div>
          </div>
        );
      }
    }
  };

  return (
    <div
      className={cfg.cardStyle === 'ORIGIN_SPECULAR' ? 'origin-specular-rim' : ''}
      style={{
        width: '100%',
        aspectRatio: aspectMap[cfg.size] || '2.12 / 1',
        borderRadius: radius,
        border: borderCss,
        boxShadow: boxShadowCss,
        fontFamily: fontObj.css,
        fontWeight: cfg.isBold ? 700 : 400,
        textShadow: cfg.textShadow ? '0 2px 8px rgba(0,0,0,0.7)' : 'none',
        position: 'relative',
        overflow: 'hidden',
        userSelect: 'none',
        ...surfaceStyle,
      }}
    >
      {cfg.bgMode === 'PHOTO' && cfg.bgDimming > 0.01 && (
        <div style={{ position: 'absolute', inset: 0, background: `rgba(0,0,0,${cfg.bgDimming})`, pointerEvents: 'none' }} />
      )}
      {cfg.cardStyle === 'INNER_FRAME' && (
        <div
          style={{
            position: 'absolute',
            inset: 5,
            borderRadius: Math.max(4, radius - 5),
            border: `1px solid ${hexToRgba(cfg.accentColorHex, 0.36)}`,
            pointerEvents: 'none',
          }}
        />
      )}
      <div style={{ position: 'relative', zIndex: 1, width: '100%', height: '100%', padding: pad }}>
        {renderInner()}
      </div>
    </div>
  );
}
