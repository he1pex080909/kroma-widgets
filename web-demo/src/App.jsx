/*
 * KROMA Widgets Studio (Android & OriginOS 7)
 * Code Digital Signature: created by he1pex
 * X.509 Certificate DN: CN=by he1pex, OU=he1pex Studio, O=created by he1pex, L=Studio, ST=OriginOS, C=RU
 * SHA-256: 4D:3F:A9:68:02:90:C1:FB:D3:DC:D1:F1:69:E6:F2:EA:54:04:E3:B9:8A:12:06:56:0B:37:34:01:0A:34:5D:63
 */
import React, { useEffect, useMemo, useState } from 'react';

export const __APP_DIGITAL_SIGNATURE__ = Object.freeze({
  createdBy: 'by he1pex',
  subjectDn: 'CN=by he1pex, OU=he1pex Studio, O=created by he1pex, L=Studio, ST=OriginOS, C=RU',
  sha256: '4D:3F:A9:68:02:90:C1:FB:D3:DC:D1:F1:69:E6:F2:EA:54:04:E3:B9:8A:12:06:56:0B:37:34:01:0A:34:5D:63',
});
import { ARTWORKS, CATEGORIES, DEFAULT_APP_ICONS, TEMPLATES, THEME_PACKS } from './data/presets';
import { KromaLogo } from './components/KromaLogo';
import { WidgetRenderer } from './components/WidgetRenderer';
import { WidgetCustomizerPanel } from './components/WidgetCustomizerPanel';
import { OriginHomeSimulator } from './components/OriginHomeSimulator';
import { IconTintStudio } from './components/IconTintStudio';

export default function App() {
  const [now, setNow] = useState(() => new Date());
  useEffect(() => {
    const t = setInterval(() => setNow(new Date()), 1000);
    return () => clearInterval(t);
  }, []);

  // Phone mode: 'APP' (inside Kroma Android App) or 'HOME' (OriginOS 7 Launcher Simulator)
  const [phoneMode, setPhoneMode] = useState('APP');
  // Inside Kroma App navigation: 'EXPLORE' | 'THEMES' | 'MY' | 'ORIGIN' | 'EDITOR'
  const [appTab, setAppTab] = useState('EXPLORE');
  const [selectedCategory, setSelectedCategory] = useState('ALL');

  const byPresetId = (id) => TEMPLATES.find((t) => t.id === id) || TEMPLATES[0];

  // Active widget currently being customized
  const [activeWidget, setActiveWidget] = useState(() => ({ ...byPresetId('preset_clock_stacked_left') }));

  // User's saved custom library
  const [savedWidgets, setSavedWidgets] = useState(() => [
    { ...byPresetId('preset_clock_stacked_left'), id: 'saved_duo_left', name: 'Дуотон Часы · Слева' },
    { ...byPresetId('preset_clock_stacked_right'), id: 'saved_duo_right', name: 'Дуотон Часы · Справа' },
    { ...byPresetId('preset_frosted_ring_date'), id: 'saved_frost_ring', name: 'Кольцо Стекло + Дата' },
    { ...byPresetId('preset_origin_liquid_clock'), id: 'saved_origin_1', name: 'Мои Origin Liquid Часы' },
    { ...byPresetId('preset_xpanel_command'), id: 'saved_xpanel_1', name: 'Мой X-Panel Bento' },
  ]);

  // OriginOS 7 Home Screen Simulator state + Custom Wallpaper for ANY Theme / Setup
  const [homeWallpaperId, setHomeWallpaperId] = useState('matte_graphite');
  const [customWallpaperUrl, setCustomWallpaperUrl] = useState('');
  const [injectBgIntoTheme, setInjectBgIntoTheme] = useState(true);
  const [studioRightMode, setStudioRightMode] = useState('WIDGET'); // 'WIDGET' | 'ICONS'

  // App Icon Packs & Recolor Studio state
  const [iconConfig, setIconConfig] = useState(() => ({
    icons: DEFAULT_APP_ICONS.map((ic) => ({ ...ic })),
    selectedId: DEFAULT_APP_ICONS[0].id,
    activePackId: 'lawnicons_mono',
    uniformMode: true,
    globalMode: 'TINTED',
    globalHue: 220,
    globalSat: 0.04,
    globalVal: 0.96,
    shapeId: 'ORIGIN_OS7',
    dotIndicator: false,
    hideLabels: false,
  }));

  const [pinnedWidgets, setPinnedWidgets] = useState(() => [
    { ...byPresetId('preset_clock_stacked_left'), instanceId: 'pin_1' },
    { ...byPresetId('preset_backdrop_2x2'), instanceId: 'pin_2' },
    { ...byPresetId('preset_mono_xpanel_slate'), instanceId: 'pin_4' },
  ]);

  // Simulated real-time Android / OriginOS 7 device telemetry
  const [telemetry, setTelemetry] = useState({
    batteryPct: 88,
    isCharging: true,
    tempC: 29.4,
    ramUsed: 7.4,
    storageUsed: 112,
    deviceName: 'vivo X300 Pro · OS7',
  });

  const [toastMsg, setToastMsg] = useState('');
  const notify = (msg) => {
    setToastMsg(msg);
    setTimeout(() => setToastMsg(''), 2800);
  };

  const filteredTemplates = useMemo(() => {
    if (selectedCategory === 'ALL') return TEMPLATES;
    return TEMPLATES.filter((t) => t.category === selectedCategory);
  }, [selectedCategory]);

  const handleOpenInEditor = (widget) => {
    setActiveWidget({ ...widget });
    setPhoneMode('APP');
    setAppTab('EDITOR');
  };

  const handleSaveToLibrary = () => {
    const customId = activeWidget.id.startsWith('preset_')
      ? `custom_${Date.now().toString(36)}`
      : activeWidget.id;
    const nextItem = { ...activeWidget, id: customId };
    setActiveWidget(nextItem);

    setSavedWidgets((prev) => {
      const idx = prev.findIndex((x) => x.id === customId);
      if (idx >= 0) {
        const copy = [...prev];
        copy[idx] = nextItem;
        return copy;
      }
      return [nextItem, ...prev];
    });

    // Sync if pinned on home screen
    setPinnedWidgets((prev) =>
      prev.map((p) => (p.instanceId === activeWidget.instanceId || p.id === customId ? { ...nextItem, instanceId: p.instanceId } : p))
    );
    notify('✓ Сохранено в библиотеку «Мои виджеты»');
  };

  const handlePinToOriginHome = () => {
    const customId = activeWidget.id.startsWith('preset_')
      ? `custom_${Date.now().toString(36)}`
      : activeWidget.id;
    const saved = { ...activeWidget, id: customId };
    setSavedWidgets((prev) => (prev.some((x) => x.id === customId) ? prev.map((x) => (x.id === customId ? saved : x)) : [saved, ...prev]));

    if (activeWidget.instanceId) {
      setPinnedWidgets((prev) =>
        prev.map((p) => (p.instanceId === activeWidget.instanceId ? { ...saved, instanceId: p.instanceId } : p))
      );
    } else {
      setPinnedWidgets((prev) => [{ ...saved, instanceId: `pin_${Date.now()}` }, ...prev]);
    }
    setPhoneMode('HOME');
    notify('✦ Виджет закреплён на рабочем столе OriginOS 7');
  };

  const handleWallpaperUpload = (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      if (typeof reader.result === 'string') {
        setCustomWallpaperUrl(reader.result);
        notify('🖼 Свой фон применён к оформлению и экрану!');
      }
    };
    reader.readAsDataURL(file);
  };

  const handleApplyThemePack = (pack) => {
    if (!customWallpaperUrl) {
      setHomeWallpaperId(pack.wallpaperId);
    }
    const packWidgets = pack.widgetIds
      .map((id, i) => {
        const base = TEMPLATES.find((t) => t.id === id);
        if (!base) return null;
        const withBg = customWallpaperUrl && injectBgIntoTheme
          ? { ...base, bgMode: 'PHOTO', photoDataUrl: customWallpaperUrl, bgDimming: 0.22 }
          : { ...base };
        return { ...withBg, instanceId: `theme_${pack.id}_${i}` };
      })
      .filter(Boolean);
    setPinnedWidgets(packWidgets);
    setPhoneMode('HOME');
    notify(`✦ Сетап «${pack.title}» установлен на экран OriginOS 7!`);
  };

  const currentWallpaperObj = ARTWORKS.find((a) => a.id === homeWallpaperId) || ARTWORKS[0];
  const activeBackdropStyle = customWallpaperUrl
    ? {
        backgroundImage: `linear-gradient(rgba(0,0,0,0.18), rgba(0,0,0,0.24)), url(${customWallpaperUrl})`,
        backgroundSize: 'cover',
        backgroundPosition: 'center',
      }
    : { backgroundImage: currentWallpaperObj.gradient };

  return (
    <div style={{ minHeight: '100vh', background: 'var(--bg-void)', display: 'flex', flexDirection: 'column' }}>
      {/* Top Studio Header */}
      <header
        style={{
          borderBottom: '1px solid var(--border-bento)',
          background: 'rgba(10, 12, 18, 0.88)',
          backdropFilter: 'blur(14px)',
          padding: '12px 22px',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          flexWrap: 'wrap',
          gap: 12,
          position: 'sticky',
          top: 0,
          zIndex: 30,
        }}
      >
        <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
          <KromaLogo size={40} />
          <div>
            <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
              <span style={{ fontSize: 18, fontWeight: 900, letterSpacing: 1.5 }}>KROMA</span>
              <span
                style={{
                  background: 'rgba(56,189,248,0.16)',
                  border: '1px solid rgba(56,189,248,0.45)',
                  color: '#38BDF8',
                  fontSize: 10,
                  fontWeight: 800,
                  padding: '2px 8px',
                  borderRadius: 6,
                }}
              >
                ORIGIN OS 7 EDITION
              </span>
              <span
                style={{
                  background: 'rgba(212,255,51,0.14)',
                  color: '#D4FF33',
                  fontSize: 10,
                  fontWeight: 800,
                  padding: '2px 8px',
                  borderRadius: 6,
                }}
              >
                DARK BENTO
              </span>
            </div>
            <div style={{ fontSize: 11.5, color: 'var(--text-muted)' }}>
              Полный конструктор виджетов в духе Color Widgets · Нативный Kotlin APK + Интерактивный симулятор
            </div>
          </div>
        </div>

        {/* Mode Switcher */}
        <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
          <div style={{ display: 'flex', background: '#11141F', padding: 4, borderRadius: 13, border: '1px solid #252B3F' }}>
            <button
              type="button"
              onClick={() => setPhoneMode('APP')}
              style={{
                background: phoneMode === 'APP' ? '#D4FF33' : 'transparent',
                color: phoneMode === 'APP' ? '#08090C' : '#94A3B8',
                border: 'none',
                borderRadius: 9,
                padding: '7px 14px',
                fontSize: 12,
                fontWeight: 800,
                cursor: 'pointer',
              }}
            >
              📱 Приложение Kroma
            </button>
            <button
              type="button"
              onClick={() => setPhoneMode('HOME')}
              style={{
                background: phoneMode === 'HOME' ? '#38BDF8' : 'transparent',
                color: phoneMode === 'HOME' ? '#08090C' : '#94A3B8',
                border: 'none',
                borderRadius: 9,
                padding: '7px 14px',
                fontSize: 12,
                fontWeight: 800,
                cursor: 'pointer',
              }}
            >
              ✦ Экран OriginOS 7 ({pinnedWidgets.length})
            </button>
          </div>
        </div>
      </header>

      {/* Toast Notification */}
      {toastMsg && (
        <div
          style={{
            position: 'fixed',
            bottom: 22,
            left: '50%',
            transform: 'translateX(-50%)',
            background: '#D4FF33',
            color: '#090A0F',
            padding: '10px 18px',
            borderRadius: 999,
            fontWeight: 900,
            fontSize: 12.5,
            zIndex: 100,
            boxShadow: '0 10px 30px rgba(0,0,0,0.55)',
          }}
        >
          {toastMsg}
        </div>
      )}

      {/* Main Responsive Two-Column Studio */}
      <main
        style={{
          maxWidth: 1340,
          width: '100%',
          margin: '0 auto',
          padding: '22px 18px 40px',
          display: 'grid',
          gridTemplateColumns: 'repeat(auto-fit, minmax(360px, 1fr))',
          gap: 26,
          alignItems: 'start',
        }}
      >
        {/* LEFT COLUMN: Interactive vivo / iQOO OriginOS 7 Smartphone */}
        <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 12 }}>
          <div
            style={{
              width: 388,
              maxWidth: '100%',
              height: 708,
              background: '#08090D',
              borderRadius: 48,
              padding: 11,
              border: '2px solid #2A3045',
              boxShadow: '0 28px 70px rgba(0,0,0,0.72), inset 0 0 0 1px rgba(255,255,255,0.08)',
              display: 'flex',
              flexDirection: 'column',
              position: 'relative',
            }}
          >
            {/* Inner AMOLED Screen */}
            <div
              style={{
                flex: 1,
                borderRadius: 38,
                overflow: 'hidden',
                background: '#08090C',
                display: 'flex',
                flexDirection: 'column',
                position: 'relative',
              }}
            >
              {phoneMode === 'HOME' ? (
                <OriginHomeSimulator
                  wallpaperId={homeWallpaperId}
                  customWallpaperUrl={customWallpaperUrl}
                  onUploadWallpaper={handleWallpaperUpload}
                  pinnedWidgets={pinnedWidgets}
                  iconConfig={iconConfig}
                  now={now}
                  telemetry={telemetry}
                  onOpenKromaApp={() => {
                    setPhoneMode('APP');
                    setAppTab('EXPLORE');
                  }}
                  onOpenIconsTab={() => {
                    setPhoneMode('APP');
                    setAppTab('ICONS');
                    setStudioRightMode('ICONS');
                  }}
                  onSelectWidgetToEdit={(w) => {
                    setActiveWidget({ ...w });
                    setStudioRightMode('WIDGET');
                    notify(`Выбран «${w.name}» — настройте справа или в приложении`);
                  }}
                  onCycleWidgetSize={(instanceId, nextSize) => {
                    setPinnedWidgets((prev) =>
                      prev.map((p) => (p.instanceId === instanceId ? { ...p, size: nextSize } : p))
                    );
                  }}
                  onRemovePinnedWidget={(instanceId) => {
                    setPinnedWidgets((prev) => prev.filter((p) => p.instanceId !== instanceId));
                  }}
                  onToggleChecklist={(instanceId, itemIdx) => {
                    setPinnedWidgets((prev) =>
                      prev.map((p) => {
                        if (p.instanceId !== instanceId) return p;
                        const nextList = (p.checklistItems || []).map((it, i) => (i === itemIdx ? { ...it, done: !it.done } : it));
                        return { ...p, checklistItems: nextList };
                      })
                    );
                  }}
                />
              ) : (
                /* INSIDE KROMA ANDROID APP */
                <div style={{ display: 'flex', flexDirection: 'column', height: '100%' }}>
                  {/* Phone Status Bar */}
                  <div style={{ display: 'flex', justifyContent: 'space-between', padding: '8px 18px 4px', fontSize: 11, color: '#94A3B8', fontWeight: 700 }}>
                    <span>{String(now.getHours()).padStart(2, '0')}:{String(now.getMinutes()).padStart(2, '0')}</span>
                    <span style={{ color: '#38BDF8', fontSize: 10 }}>OriginOS 7 · 120Hz</span>
                    <span>⚡ {telemetry.batteryPct}%</span>
                  </div>

                  {/* App Header */}
                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', padding: '8px 16px 10px' }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                      <KromaLogo size={32} />
                      <div>
                        <div style={{ fontSize: 15, fontWeight: 900, letterSpacing: 1.2 }}>KROMA</div>
                        <div style={{ fontSize: 9.5, color: '#8A90A2', fontWeight: 700 }}>
                          {appTab === 'EXPLORE' && 'КАТАЛОГ ШАБЛОНОВ'}
                          {appTab === 'THEMES' && 'ОФОРМЛЕНИЯ + СВОЙ ФОН'}
                          {appTab === 'ICONS' && 'ПАКИ И ПЕРЕКРАС ИКОНОК'}
                          {appTab === 'MY' && `МОИ ВИДЖЕТЫ (${savedWidgets.length})`}
                          {appTab === 'ORIGIN' && 'ЦЕНТР ORIGIN OS 7'}
                          {appTab === 'EDITOR' && 'РЕДАКТОР ВИДЖЕТА'}
                        </div>
                      </div>
                    </div>
                    {appTab === 'EDITOR' ? (
                      <button
                        type="button"
                        onClick={() => setAppTab('EXPLORE')}
                        style={{ background: '#171C29', color: '#CBD5E1', border: '1px solid #2A3147', borderRadius: 9, padding: '5px 10px', fontSize: 11, fontWeight: 700, cursor: 'pointer' }}
                      >
                        ← Каталог
                      </button>
                    ) : (
                      <button
                        type="button"
                        onClick={() => setPhoneMode('HOME')}
                        style={{ background: 'rgba(56,189,248,0.14)', color: '#38BDF8', border: '1px solid rgba(56,189,248,0.4)', borderRadius: 9, padding: '5px 9px', fontSize: 10.5, fontWeight: 800, cursor: 'pointer' }}
                      >
                        Экран OS7 ↗
                      </button>
                    )}
                  </div>

                  {/* Scrollable Phone Content */}
                  <div style={{ flex: 1, overflowY: 'auto', padding: '4px 14px 14px' }}>
                    {appTab === 'EXPLORE' && (
                      <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                        {/* Category Chips */}
                        <div style={{ display: 'flex', gap: 6, overflowX: 'auto', paddingBottom: 4 }}>
                          {CATEGORIES.map((cat) => {
                            const sel = selectedCategory === cat.id;
                            const isOrig = cat.id === 'ORIGIN';
                            return (
                              <button
                                key={cat.id}
                                type="button"
                                onClick={() => setSelectedCategory(cat.id)}
                                style={{
                                  background: sel ? (isOrig ? '#38BDF8' : '#D4FF33') : '#121520',
                                  color: sel ? '#090A0F' : '#F4F5F8',
                                  border: `1px solid ${sel ? 'transparent' : isOrig ? 'rgba(56,189,248,0.45)' : '#24293B'}`,
                                  borderRadius: 11,
                                  padding: '6px 11px',
                                  fontSize: 11,
                                  fontWeight: 800,
                                  whiteSpace: 'nowrap',
                                  cursor: 'pointer',
                                }}
                              >
                                {cat.title}
                              </button>
                            );
                          })}
                        </div>

                        {/* Template Cards */}
                        {filteredTemplates.map((tpl) => {
                          const isCurrent = activeWidget.id === tpl.id;
                          return (
                            <div
                              key={tpl.id}
                              onClick={() => handleOpenInEditor(tpl)}
                              style={{
                                background: '#10131C',
                                border: `1px solid ${isCurrent ? '#D4FF33' : '#23283A'}`,
                                borderRadius: 20,
                                padding: 12,
                                cursor: 'pointer',
                                display: 'flex',
                                flexDirection: 'column',
                                gap: 10,
                              }}
                            >
                              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                                <div>
                                  <div style={{ fontSize: 13, fontWeight: 800 }}>{tpl.name}</div>
                                  <div style={{ fontSize: 10, color: '#8A90A2' }}>
                                    Сетка {tpl.size === 'PILL' ? '2×1 Atomic' : tpl.size === 'SMALL' ? '2×2' : tpl.size === 'MEDIUM' ? '4×2' : '4×4'} · {tpl.bgMode}
                                  </div>
                                </div>
                                <span style={{ background: 'rgba(212,255,51,0.14)', color: '#D4FF33', padding: '4px 9px', borderRadius: 8, fontSize: 10.5, fontWeight: 800 }}>
                                  Настроить →
                                </span>
                              </div>
                              <div style={{ ...activeBackdropStyle, padding: 12, borderRadius: 16 }}>
                                <div style={{ maxWidth: tpl.size === 'SMALL' || tpl.size === 'PILL' ? 185 : '100%', margin: '0 auto' }}>
                                  <WidgetRenderer config={tpl} now={now} telemetry={telemetry} compact />
                                </div>
                              </div>
                            </div>
                          );
                        })}
                      </div>
                    )}

                    {appTab === 'THEMES' && (
                      <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                        {/* Universal Custom Background Uploader for ANY Theme / Setup */}
                        <div
                          style={{
                            background: 'rgba(56,189,248,0.10)',
                            border: '1px solid rgba(56,189,248,0.45)',
                            borderRadius: 18,
                            padding: 12,
                            display: 'flex',
                            flexDirection: 'column',
                            gap: 8,
                          }}
                        >
                          <div style={{ fontSize: 12.5, fontWeight: 900, color: '#38BDF8' }}>
                            🖼 Свой фон в любое оформление
                          </div>
                          <div style={{ fontSize: 10.5, color: '#94A3B8', lineHeight: 1.4 }}>
                            Вставьте любую картинку или обои — она применится к рабочему столу и (по желанию) внутрь всех виджетов выбранного набора.
                          </div>
                          <div style={{ display: 'flex', gap: 6 }}>
                            <label
                              style={{
                                flex: 1,
                                background: '#38BDF8',
                                color: '#08090C',
                                borderRadius: 10,
                                padding: '8px 10px',
                                fontSize: 11,
                                fontWeight: 900,
                                textAlign: 'center',
                                cursor: 'pointer',
                              }}
                            >
                              {customWallpaperUrl ? 'Заменить свой фон' : 'Выбрать свой фон'}
                              <input type="file" accept="image/*" onChange={handleWallpaperUpload} style={{ display: 'none' }} />
                            </label>
                            {customWallpaperUrl && (
                              <button
                                type="button"
                                onClick={() => setCustomWallpaperUrl('')}
                                style={{ background: '#171C29', color: '#F4F5F8', border: '1px solid #2A3147', borderRadius: 10, padding: '8px 10px', fontSize: 11, fontWeight: 700, cursor: 'pointer' }}
                              >
                                Сброс
                              </button>
                            )}
                          </div>
                          <label style={{ display: 'flex', alignItems: 'center', gap: 7, fontSize: 10.5, color: '#E2E8F0', cursor: 'pointer' }}>
                            <input
                              type="checkbox"
                              checked={injectBgIntoTheme}
                              onChange={(e) => setInjectBgIntoTheme(e.target.checked)}
                            />
                            Вставлять свой фон и внутрь виджетов темы
                          </label>
                        </div>

                        {THEME_PACKS.map((pack) => {
                          const wp = ARTWORKS.find((a) => a.id === pack.wallpaperId) || ARTWORKS[0];
                          const basePreview = TEMPLATES.find((t) => t.id === pack.widgetIds[0]) || TEMPLATES[0];
                          const previewWidget = customWallpaperUrl && injectBgIntoTheme
                            ? { ...basePreview, bgMode: 'PHOTO', photoDataUrl: customWallpaperUrl, bgDimming: 0.22 }
                            : basePreview;
                          const cardBgStyle = customWallpaperUrl
                            ? activeBackdropStyle
                            : { backgroundImage: wp.gradient };
                          return (
                            <div
                              key={pack.id}
                              style={{
                                background: '#10131C',
                                border: `1px solid ${pack.accent}55`,
                                borderRadius: 20,
                                padding: 13,
                                display: 'flex',
                                flexDirection: 'column',
                                gap: 10,
                              }}
                            >
                              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: 8 }}>
                                <div>
                                  <div style={{ fontSize: 14.5, fontWeight: 900 }}>{pack.title}</div>
                                  <div style={{ fontSize: 11, color: '#8A90A2', marginTop: 2 }}>{pack.subtitle}</div>
                                </div>
                                <span style={{ background: `${pack.accent}24`, color: pack.accent, fontSize: 9.5, fontWeight: 800, padding: '3px 7px', borderRadius: 6, whiteSpace: 'nowrap' }}>
                                  {pack.tag}
                                </span>
                              </div>

                              <div style={{ ...cardBgStyle, padding: 12, borderRadius: 15 }}>
                                <WidgetRenderer config={previewWidget} now={now} telemetry={telemetry} compact />
                              </div>

                              <button
                                type="button"
                                onClick={() => handleApplyThemePack(pack)}
                                style={{
                                  background: pack.accent,
                                  color: '#08090C',
                                  border: 'none',
                                  borderRadius: 11,
                                  padding: '9px 12px',
                                  fontWeight: 900,
                                  fontSize: 11.5,
                                  cursor: 'pointer',
                                }}
                              >
                                Применить обои + {pack.widgetIds.length} виджета на OriginOS 7
                              </button>
                            </div>
                          );
                        })}
                      </div>
                    )}

                    {appTab === 'ICONS' && (
                      <IconTintStudio
                        iconConfig={iconConfig}
                        onChangeIconConfig={setIconConfig}
                        wallpaperStyle={activeBackdropStyle}
                        onUploadWallpaper={handleWallpaperUpload}
                        onPinIconsToHome={() => {
                          setPhoneMode('HOME');
                          notify('✦ Перекрашенные иконки обновлены на экране OriginOS 7!');
                        }}
                      />
                    )}

                    {appTab === 'MY' && (
                      <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                        {savedWidgets.map((item) => (
                          <div
                            key={item.id}
                            style={{
                              background: '#10131C',
                              border: '1px solid #23283A',
                              borderRadius: 20,
                              padding: 12,
                              display: 'flex',
                              flexDirection: 'column',
                              gap: 10,
                            }}
                          >
                            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                              <span style={{ fontSize: 13, fontWeight: 800 }}>{item.name}</span>
                              <button
                                type="button"
                                onClick={() => setSavedWidgets((prev) => prev.filter((x) => x.id !== item.id))}
                                style={{ background: 'transparent', border: 'none', color: '#FF5A36', fontSize: 11, fontWeight: 700, cursor: 'pointer' }}
                              >
                                Удалить
                              </button>
                            </div>
                            <div onClick={() => handleOpenInEditor(item)} style={{ backgroundImage: currentWallpaperObj.gradient, padding: 12, borderRadius: 15, cursor: 'pointer' }}>
                              <WidgetRenderer config={item} now={now} telemetry={telemetry} compact />
                            </div>
                            <div style={{ display: 'flex', gap: 8 }}>
                              <button
                                type="button"
                                onClick={() => handleOpenInEditor(item)}
                                style={{ flex: 1, background: '#171C29', color: '#F4F5F8', border: '1px solid #2A3147', borderRadius: 10, padding: '7px', fontSize: 11, fontWeight: 700, cursor: 'pointer' }}
                              >
                                Редактировать
                              </button>
                              <button
                                type="button"
                                onClick={() => {
                                  setPinnedWidgets((prev) => [{ ...item, instanceId: `pin_${Date.now()}` }, ...prev]);
                                  setPhoneMode('HOME');
                                  notify('✦ Добавлено на рабочий стол OriginOS 7');
                                }}
                                style={{ flex: 1, background: '#D4FF33', color: '#090A0F', border: 'none', borderRadius: 10, padding: '7px', fontSize: 11, fontWeight: 900, cursor: 'pointer' }}
                              >
                                На экран OS7
                              </button>
                            </div>
                          </div>
                        ))}
                      </div>
                    )}

                    {appTab === 'ORIGIN' && (
                      <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                        <div style={{ background: '#10131C', border: '1px solid rgba(56,189,248,0.45)', borderRadius: 18, padding: 14 }}>
                          <div style={{ fontSize: 11, fontWeight: 900, color: '#38BDF8', letterSpacing: 0.6 }}>
                            VIVO / IQOO · ORIGIN OS 7 ENGINE
                          </div>
                          <div style={{ fontSize: 13.5, fontWeight: 800, marginTop: 4 }}>{telemetry.deviceName}</div>
                          <div style={{ fontSize: 11.5, color: '#94A3B8', marginTop: 6, lineHeight: 1.45 }}>
                            • Сетка Klotski 0dp без двойных рамок<br />
                            • Поддержка Atomic Капсул 2×1 и скругления 28dp<br />
                            • Liquid Glass (Light &amp; Shadow) блики<br />
                            • Защита от выгрузки vivo iManager
                          </div>
                        </div>

                        <div style={{ background: '#10131C', border: '1px solid #23283A', borderRadius: 18, padding: 14, display: 'flex', flexDirection: 'column', gap: 10 }}>
                          <div style={{ fontSize: 11, fontWeight: 800, color: '#D4FF33' }}>
                            СИМУЛЯТОР ДАТЧИКОВ УСТРОЙСТВА (ЖИВОЙ ТЕСТ X-PANEL)
                          </div>
                          <div>
                            <div style={{ fontSize: 11, color: '#94A3B8', marginBottom: 4 }}>Заряд батареи: {telemetry.batteryPct}%</div>
                            <input
                              type="range"
                              min="5"
                              max="100"
                              value={telemetry.batteryPct}
                              onChange={(e) => setTelemetry({ ...telemetry, batteryPct: parseInt(e.target.value, 10) })}
                            />
                          </div>
                          <div>
                            <div style={{ fontSize: 11, color: '#94A3B8', marginBottom: 4 }}>Занято RAM: {telemetry.ramUsed.toFixed(1)} / 16 ГБ</div>
                            <input
                              type="range"
                              min="2"
                              max="15.5"
                              step="0.5"
                              value={telemetry.ramUsed}
                              onChange={(e) => setTelemetry({ ...telemetry, ramUsed: parseFloat(e.target.value) })}
                            />
                          </div>
                        </div>
                      </div>
                    )}

                    {appTab === 'EDITOR' && (
                      <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                        <div style={{ backgroundImage: currentWallpaperObj.gradient, padding: 14, borderRadius: 18 }}>
                          <div style={{ maxWidth: activeWidget.size === 'SMALL' || activeWidget.size === 'PILL' ? 190 : '100%', margin: '0 auto' }}>
                            <WidgetRenderer config={activeWidget} now={now} telemetry={telemetry} compact />
                          </div>
                        </div>
                        <WidgetCustomizerPanel
                          config={activeWidget}
                          onChange={setActiveWidget}
                          onSaveToLibrary={handleSaveToLibrary}
                          onPinToOriginHome={handlePinToOriginHome}
                        />
                      </div>
                    )}
                  </div>

                  {/* Bottom Bento Navigation Bar (5 Tabs including Icons Studio) */}
                  <div style={{ padding: '8px 10px 10px', background: '#0A0C12', borderTop: '1px solid #1C2030' }}>
                    <div style={{ display: 'grid', gridTemplateColumns: 'repeat(5, 1fr)', gap: 3, background: '#121520', padding: 4, borderRadius: 16 }}>
                      {[
                        ['EXPLORE', '◈ Виджет'],
                        ['THEMES', '✦ Темы'],
                        ['ICONS', '◉ Иконки'],
                        ['MY', '▣ Мои'],
                        ['ORIGIN', '⚡ OS 7'],
                      ].map(([id, label]) => {
                        const active = appTab === id || (id === 'EXPLORE' && appTab === 'EDITOR');
                        return (
                          <button
                            key={id}
                            type="button"
                            onClick={() => {
                              setAppTab(id);
                              if (id === 'ICONS') setStudioRightMode('ICONS');
                              else if (id === 'EXPLORE') setStudioRightMode('WIDGET');
                            }}
                            style={{
                              background: active ? '#D4FF33' : 'transparent',
                              color: active ? '#090A0F' : '#8A90A2',
                              border: 'none',
                              borderRadius: 12,
                              padding: '8px 2px',
                              fontSize: 9.8,
                              fontWeight: active ? 900 : 700,
                              cursor: 'pointer',
                              whiteSpace: 'nowrap',
                            }}
                          >
                            {label}
                          </button>
                        );
                      })}
                    </div>
                  </div>
                </div>
              )}
            </div>
          </div>
        </div>

        {/* RIGHT COLUMN: Full Studio Inspector & Live High-Res Preview + Native APK Info */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: 18 }}>
          {/* High-Res Live Stage (Widgets OR Icon Packs & Recolor Studio) */}
          <div
            style={{
              background: 'var(--bg-bento)',
              border: '1px solid var(--border-bento)',
              borderRadius: 26,
              padding: 20,
              display: 'flex',
              flexDirection: 'column',
              gap: 16,
            }}
          >
            {/* Right Studio Mode Switch: Widgets vs App Icons */}
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 10 }}>
              <div style={{ display: 'flex', background: '#0F121B', padding: 4, borderRadius: 12, border: '1px solid #242A3E', gap: 4 }}>
                <button
                  type="button"
                  onClick={() => setStudioRightMode('WIDGET')}
                  style={{
                    background: studioRightMode === 'WIDGET' ? '#D4FF33' : 'transparent',
                    color: studioRightMode === 'WIDGET' ? '#090A0F' : '#94A3B8',
                    border: 'none',
                    borderRadius: 9,
                    padding: '6px 12px',
                    fontSize: 11.5,
                    fontWeight: 900,
                    cursor: 'pointer',
                  }}
                >
                  ◈ Конструктор Виджетов
                </button>
                <button
                  type="button"
                  onClick={() => setStudioRightMode('ICONS')}
                  style={{
                    background: studioRightMode === 'ICONS' ? '#38BDF8' : 'transparent',
                    color: studioRightMode === 'ICONS' ? '#090A0F' : '#94A3B8',
                    border: 'none',
                    borderRadius: 9,
                    padding: '6px 12px',
                    fontSize: 11.5,
                    fontWeight: 900,
                    cursor: 'pointer',
                  }}
                >
                  ◉ Паки и Перекрас Иконок
                </button>
              </div>

              <div style={{ display: 'flex', gap: 6, alignItems: 'center' }}>
                <span style={{ fontSize: 11, color: '#8A90A2' }}>Фон:</span>
                {ARTWORKS.slice(0, 4).map((a) => (
                  <button
                    key={a.id}
                    type="button"
                    onClick={() => {
                      setCustomWallpaperUrl('');
                      setHomeWallpaperId(a.id);
                    }}
                    title={a.title}
                    style={{
                      width: 22,
                      height: 22,
                      borderRadius: '50%',
                      backgroundImage: a.gradient,
                      border: !customWallpaperUrl && homeWallpaperId === a.id ? '2px solid #D4FF33' : '1px solid rgba(255,255,255,0.25)',
                      cursor: 'pointer',
                    }}
                  />
                ))}
                <label
                  title="Загрузить свой фон обоев"
                  style={{
                    background: customWallpaperUrl ? '#38BDF8' : '#161B28',
                    color: customWallpaperUrl ? '#08090C' : '#38BDF8',
                    border: '1px solid rgba(56,189,248,0.45)',
                    borderRadius: 999,
                    padding: '3px 9px',
                    fontSize: 10.5,
                    fontWeight: 800,
                    cursor: 'pointer',
                  }}
                >
                  🖼 Свой фон
                  <input type="file" accept="image/*" onChange={handleWallpaperUpload} style={{ display: 'none' }} />
                </label>
              </div>
            </div>

            {studioRightMode === 'ICONS' ? (
              <IconTintStudio
                iconConfig={iconConfig}
                onChangeIconConfig={setIconConfig}
                wallpaperStyle={activeBackdropStyle}
                onUploadWallpaper={handleWallpaperUpload}
                onPinIconsToHome={() => {
                  setPhoneMode('HOME');
                  notify('✦ Перекрашенные иконки применены на экран OriginOS 7!');
                }}
              />
            ) : (
              <>
                <div>
                  <div style={{ fontSize: 11, fontWeight: 800, color: '#38BDF8', letterSpacing: 0.7 }}>
                    ЖИВОЕ ПРЕВЬЮ ВЫБРАННОГО ВИДЖЕТА (1:1 ANDROID CANVAS)
                  </div>
                  <div style={{ fontSize: 17, fontWeight: 900, marginTop: 2 }}>{activeWidget.name}</div>
                </div>

                <div
                  style={{
                    ...activeBackdropStyle,
                    borderRadius: 22,
                    padding: '26px 22px',
                    border: '1px solid rgba(255,255,255,0.12)',
                    display: 'grid',
                    placeItems: 'center',
                    minHeight: 220,
                  }}
                >
                  <div
                    style={{
                      width: '100%',
                      maxWidth:
                        activeWidget.size === 'PILL'
                          ? 270
                          : activeWidget.size === 'SMALL'
                            ? 220
                            : activeWidget.size === 'MEDIUM'
                              ? 410
                              : 330,
                    }}
                  >
                    <WidgetRenderer
                      config={activeWidget}
                      now={now}
                      telemetry={telemetry}
                      onToggleChecklistItem={(idx) => {
                        const next = (activeWidget.checklistItems || []).map((it, i) => (i === idx ? { ...it, done: !it.done } : it));
                        setActiveWidget({ ...activeWidget, checklistItems: next });
                      }}
                    />
                  </div>
                </div>

                {/* Full Customizer Controls */}
                <WidgetCustomizerPanel
                  config={activeWidget}
                  onChange={setActiveWidget}
                  onSaveToLibrary={handleSaveToLibrary}
                  onPinToOriginHome={handlePinToOriginHome}
                />
              </>
            )}
          </div>

          {/* Native Android APK & OriginOS 7 Architecture Card */}
          <div
            style={{
              background: 'linear-gradient(145deg, #101420 0%, #0C0E16 100%)',
              border: '1px solid #252C42',
              borderRadius: 24,
              padding: 18,
              display: 'flex',
              flexDirection: 'column',
              gap: 10,
            }}
          >
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 8 }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                <span style={{ background: '#D4FF33', color: '#090A0F', fontWeight: 900, fontSize: 10.5, padding: '3px 8px', borderRadius: 6 }}>
                  APK ГОТОВ · 9.8 МБ
                </span>
                <span style={{ fontWeight: 800, fontSize: 13.5 }}>KromaWidgets-OriginOS7-v1.0.apk</span>
              </div>
              <span style={{ fontSize: 11, color: '#38BDF8', fontWeight: 700 }}>
                Kotlin + Jetpack Compose + AppWidgetProvider
              </span>
            </div>
            <div style={{ fontSize: 12, color: '#94A3B8', lineHeight: 1.5 }}>
              Нативный Android-пакет подписан (APK Signature Scheme v2 + v3) и оптимизирован под <strong style={{ color: '#F4F5F8' }}>vivo / iQOO OriginOS 7</strong>:
              4 системных ресивера виджетов (<code style={{ color: '#D4FF33' }}>2×1 Atomic Капсула</code>, <code style={{ color: '#D4FF33' }}>2×2</code>, <code style={{ color: '#D4FF33' }}>4×2</code>, <code style={{ color: '#D4FF33' }}>4×4</code>),
              движок рендеринга <code style={{ color: '#38BDF8' }}>WidgetCanvasRenderer</code> без лимитов шрифтов, быстрые переходы в автозапуск vivo iManager и установка обоев тем в 1 касание.
            </div>
          </div>
        </div>
      </main>
    </div>
  );
}
