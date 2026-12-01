import React, { useState } from 'react';
import {
  ARTWORKS,
  BG_MODES,
  CARD_STYLES,
  CLOCK_LAYOUTS,
  COLOR_SWATCHES,
  FONTS,
  PALETTES,
  PATTERNS,
  SIDE_DECORS,
  WIDGET_SIZES,
} from '../data/presets';

const TEMPLATE_STYLES = [
  { id: 'pure_backdrop', title: 'Чистый Фон (без текста)' },
  { id: 'stacked_duo_clock', title: 'Дуотон Часы (2 яруса)' },
  { id: 'clock_word_ru', title: 'Словесные Часы' },
  { id: 'clock_orbital_rings', title: 'Орбитальные Кольца' },
  { id: 'frosted_ring_status', title: 'Кольцо Стекло + Дата' },
  { id: 'origin_liquid_clock', title: 'Origin Liquid Часы' },
  { id: 'origin_music_vinyl', title: 'Origin Винил Плеер' },
  { id: 'origin_zen_sphere', title: 'Origin Сфера Фокус' },
  { id: 'atomic_capsule', title: 'Atomic Капсула' },
  { id: 'origin_vibe_badge', title: 'Origin Стикер' },
  { id: 'digital_bento', title: 'Bento Цифровые' },
  { id: 'flip_retro', title: 'Flip Механика' },
  { id: 'analog_swiss', title: 'Аналоговые' },
  { id: 'dot_matrix', title: 'Dot-Matrix' },
  { id: 'xpanel_command', title: 'X-Panel Центр' },
  { id: 'xpanel_equalizer', title: 'X-Panel LED Спектр' },
  { id: 'battery_ecosystem', title: 'Экосистема 4 Заряда' },
  { id: 'battery_radial', title: 'Заряд Кольцо' },
  { id: 'calendar_month', title: 'Календарь Месяц' },
  { id: 'calendar_card', title: 'Дата + Неделя' },
  { id: 'calendar_agenda', title: 'Расписание Таймлайн' },
  { id: 'calendar_year_dots', title: 'Матрица 365 Точек' },
  { id: 'weather_forecast', title: 'Метео Прогноз' },
  { id: 'weather_sun_arc', title: 'Солнечная Дуга' },
  { id: 'weather_duo_giant', title: 'Погода Дуотон' },
  { id: 'photo_polaroid', title: 'Polaroid Рамка' },
  { id: 'photo_film_strip', title: 'Киноплёнка 35mm' },
  { id: 'photo_vinyl_sleeve', title: 'Винил Обложка' },
  { id: 'photo_frame', title: 'Арт-Рамка' },
  { id: 'countdown_event', title: 'Обратный Отсчёт' },
  { id: 'countdown_ring', title: 'Кольцо Отсчёта' },
  { id: 'countdown_board', title: 'Табло Дни:Часы:Мин' },
  { id: 'quote_editorial', title: 'Цитата' },
  { id: 'quote_terminal', title: 'Окно Terminal' },
  { id: 'quote_habit_week', title: 'Трекер Привычек' },
  { id: 'notes_checklist', title: 'Чек-лист' },
];

function PillBtn({ active, onClick, children, accent = '#D4FF33' }) {
  return (
    <button
      type="button"
      onClick={onClick}
      style={{
        background: active ? accent : '#131722',
        color: active ? '#08090C' : '#F4F5F8',
        border: `1px solid ${active ? accent : '#262C3F'}`,
        borderRadius: 11,
        padding: '6px 11px',
        fontSize: 11.5,
        fontWeight: active ? 800 : 600,
        cursor: 'pointer',
        whiteSpace: 'nowrap',
        transition: 'all 0.15s ease',
      }}
    >
      {children}
    </button>
  );
}

function SwatchBar({ value, onChange }) {
  return (
    <div style={{ display: 'flex', alignItems: 'center', gap: 7, flexWrap: 'wrap' }}>
      {COLOR_SWATCHES.map((hex) => {
        const active = (value || '').toLowerCase() === hex.toLowerCase();
        return (
          <button
            key={hex}
            type="button"
            onClick={() => onChange(hex)}
            title={hex}
            style={{
              width: 26,
              height: 26,
              borderRadius: '50%',
              background: hex,
              border: active ? '2.5px solid #D4FF33' : '1px solid rgba(255,255,255,0.22)',
              cursor: 'pointer',
              transform: active ? 'scale(1.12)' : 'scale(1)',
              padding: 0,
            }}
          />
        );
      })}
      <label
        title="Свой HEX цвет"
        style={{
          display: 'inline-flex',
          alignItems: 'center',
          gap: 5,
          background: '#151925',
          border: '1px solid #2A3147',
          borderRadius: 999,
          padding: '3px 9px',
          fontSize: 10.5,
          cursor: 'pointer',
          color: '#CBD5E1',
        }}
      >
        <input
          type="color"
          value={value || '#D4FF33'}
          onChange={(e) => onChange(e.target.value)}
          style={{ width: 16, height: 16, border: 'none', background: 'transparent', padding: 0, cursor: 'pointer' }}
        />
        HEX
      </label>
    </div>
  );
}

export function WidgetCustomizerPanel({
  config,
  onChange,
  onSaveToLibrary,
  onPinToOriginHome,
}) {
  const [tab, setTab] = useState(0);
  const [newTask, setNewTask] = useState('');

  const update = (patch) => onChange({ ...config, ...patch });

  const handleFileUpload = (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      if (typeof reader.result === 'string') {
        update({ bgMode: 'PHOTO', photoDataUrl: reader.result });
      }
    };
    reader.readAsDataURL(file);
  };

  const handleStickerUpload = (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      if (typeof reader.result === 'string') {
        update({ templateStyle: 'stacked_duo_clock', stickerDataUrl: reader.result });
      }
    };
    reader.readAsDataURL(file);
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
      {/* Size selector */}
      <div>
        <div style={{ fontSize: 10.5, fontWeight: 800, color: '#8A90A2', letterSpacing: 0.6, marginBottom: 6 }}>
          ФОРМАТ СЕТКИ (KLOTSKI / ORIGIN OS 7)
        </div>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: 6 }}>
          {WIDGET_SIZES.map((sz) => {
            const active = config.size === sz.id;
            return (
              <button
                key={sz.id}
                type="button"
                onClick={() => update({ size: sz.id })}
                style={{
                  background: active ? '#D4FF33' : '#121520',
                  color: active ? '#08090C' : '#F4F5F8',
                  border: `1px solid ${active ? '#D4FF33' : '#262C3F'}`,
                  borderRadius: 11,
                  padding: '7px 4px',
                  fontSize: 11,
                  fontWeight: 800,
                  cursor: 'pointer',
                }}
              >
                {sz.grid} {sz.id === 'PILL' ? 'Pill' : ''}
              </button>
            );
          })}
        </div>
      </div>

      {/* 4 Customizer Tabs */}
      <div
        style={{
          display: 'grid',
          gridTemplateColumns: 'repeat(4, 1fr)',
          gap: 4,
          background: '#0D1018',
          padding: 4,
          borderRadius: 13,
          border: '1px solid #222738',
        }}
      >
        {['Фон', 'Шрифт/Цвет', 'Рамка·OS7', 'Данные'].map((label, idx) => {
          const active = tab === idx;
          return (
            <button
              key={label}
              type="button"
              onClick={() => setTab(idx)}
              style={{
                background: active ? '#191F2E' : 'transparent',
                color: active ? '#D4FF33' : '#8A90A2',
                border: 'none',
                borderRadius: 9,
                padding: '7px 4px',
                fontSize: 11,
                fontWeight: active ? 800 : 600,
                cursor: 'pointer',
              }}
            >
              {label}
            </button>
          );
        })}
      </div>

      {/* Tab Body */}
      <div style={{ display: 'flex', flexDirection: 'column', gap: 13 }}>
        {tab === 0 && (
          <>
            <div
              style={{
                background: 'rgba(56,189,248,0.10)',
                border: '1px solid rgba(56,189,248,0.42)',
                borderRadius: 13,
                padding: 10,
                display: 'flex',
                flexDirection: 'column',
                gap: 8,
              }}
            >
              <Label>🖼 СВОЙ ФОН В ЭТО ОФОРМЛЕНИЕ (ДЛЯ ЛЮБОГО ВИДЖЕТА)</Label>
              <div style={{ display: 'flex', gap: 6 }}>
                <label
                  style={{
                    flex: 1,
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    gap: 8,
                    background: '#38BDF8',
                    color: '#07090E',
                    padding: '9px 12px',
                    borderRadius: 11,
                    fontWeight: 800,
                    fontSize: 12,
                    cursor: 'pointer',
                  }}
                >
                  <span>📷 {config.photoDataUrl ? 'Заменить свой фон' : 'Вставить свой фон (Фото / Обои)'}</span>
                  <input type="file" accept="image/*" onChange={handleFileUpload} style={{ display: 'none' }} />
                </label>
                {config.photoDataUrl && (
                  <PillBtn active={false} onClick={() => update({ photoDataUrl: '', bgMode: 'LIQUID_GLASS' })}>
                    Убрать
                  </PillBtn>
                )}
              </div>
              {(config.photoDataUrl || config.bgMode === 'PHOTO') && (
                <>
                  <Label>ЗАТЕМНЕНИЕ ФОНА ПОД ТЕКСТОМ: {Math.round(config.bgDimming * 100)}%</Label>
                  <input
                    type="range"
                    min="0"
                    max="0.75"
                    step="0.02"
                    value={config.bgDimming}
                    onChange={(e) => update({ bgDimming: parseFloat(e.target.value) })}
                  />
                </>
              )}
            </div>

            <div>
              <Label>РЕЖИМ ПОВЕРХНОСТИ (ВКЛЮЧАЯ LIQUID GLASS ПОВЕРХ СВОЕГО ФОНА)</Label>
              <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                {BG_MODES.map((m) => (
                  <PillBtn
                    key={m.id}
                    active={config.bgMode === m.id}
                    accent={m.id === 'LIQUID_GLASS' ? '#38BDF8' : '#D4FF33'}
                    onClick={() => update({ bgMode: m.id })}
                  >
                    {m.title}
                  </PillBtn>
                ))}
              </div>
            </div>

            <div>
              <Label>ВСТРОЕННЫЕ АРТ-ФОНЫ</Label>
              <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                {ARTWORKS.map((art) => (
                  <PillBtn
                    key={art.id}
                    active={!config.photoDataUrl && config.bgMode === 'PHOTO' && config.photoArtworkId === art.id}
                    onClick={() => update({ bgMode: 'PHOTO', photoDataUrl: '', photoArtworkId: art.id })}
                  >
                    {art.title}
                  </PillBtn>
                ))}
              </div>
            </div>

            {config.bgMode === 'PATTERN' && (
              <div>
                <Label>BENTO ТЕКСТУРА</Label>
                <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                  {PATTERNS.map((p) => (
                    <PillBtn key={p.id} active={config.patternId === p.id} onClick={() => update({ patternId: p.id })}>
                      {p.title}
                    </PillBtn>
                  ))}
                </div>
              </div>
            )}

            <div>
              <Label>ОСНОВНОЙ ЦВЕТ ФОНА</Label>
              <SwatchBar value={config.bgColorHex} onChange={(hex) => update({ bgColorHex: hex })} />
            </div>

            {(config.bgMode === 'GRADIENT' || config.bgMode === 'LIQUID_GLASS') && (
              <>
                <div>
                  <Label>ВТОРОЙ ЦВЕТ ГРАДИЕНТА / СВЕТА</Label>
                  <SwatchBar value={config.bgColor2Hex} onChange={(hex) => update({ bgColor2Hex: hex })} />
                </div>
                <div>
                  <Label>УГОЛ ГРАДИЕНТА: {config.gradientAngle}°</Label>
                  <input
                    type="range"
                    min="0"
                    max="360"
                    step="15"
                    value={config.gradientAngle}
                    onChange={(e) => update({ gradientAngle: parseInt(e.target.value, 10) })}
                  />
                </div>
              </>
            )}

            <div>
              <Label>НЕПРОЗРАЧНОСТЬ ПОВЕРХНОСТИ: {Math.round(config.bgOpacity * 100)}%</Label>
              <input
                type="range"
                min="0.2"
                max="1"
                step="0.02"
                value={config.bgOpacity}
                onChange={(e) => update({ bgOpacity: parseFloat(e.target.value) })}
              />
            </div>
          </>
        )}

        {tab === 1 && (
          <>
            {(config.category === 'CLOCK' || config.category === 'ORIGIN' || config.templateStyle === 'stacked_duo_clock') && (
              <div
                style={{
                  background: 'rgba(212,255,51,0.06)',
                  border: '1px solid rgba(212,255,51,0.24)',
                  borderRadius: 13,
                  padding: 10,
                  display: 'flex',
                  flexDirection: 'column',
                  gap: 9,
                }}
              >
                <Label>РАСПОЛОЖЕНИЕ ДВУХЪЯРУСНЫХ ЧАСОВ (6 ВАРИАНТОВ)</Label>
                <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                  {CLOCK_LAYOUTS.map((cl) => (
                    <PillBtn
                      key={cl.id}
                      active={config.templateStyle === 'stacked_duo_clock' && (config.clockLayout || 'STACKED_LEFT') === cl.id}
                      onClick={() => update({ templateStyle: 'stacked_duo_clock', clockLayout: cl.id })}
                    >
                      {cl.title}
                    </PillBtn>
                  ))}
                </div>

                {config.templateStyle === 'stacked_duo_clock' && (
                  <>
                    <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                      <PillBtn
                        active={config.clockItalic !== false}
                        onClick={() => update({ clockItalic: !(config.clockItalic !== false) })}
                      >
                        Курсивный наклон
                      </PillBtn>
                      <PillBtn active={config.showDate} onClick={() => update({ showDate: !config.showDate })}>
                        Дата на часах
                      </PillBtn>
                    </div>

                    <div>
                      <Label>ПРОЗРАЧНОСТЬ МИНУТ (ДУОТОН): {Math.round((config.duoMinuteOpacity ?? 0.48) * 100)}%</Label>
                      <input
                        type="range"
                        min="0.25"
                        max="1"
                        step="0.03"
                        value={config.duoMinuteOpacity ?? 0.48}
                        onChange={(e) => update({ duoMinuteOpacity: parseFloat(e.target.value) })}
                      />
                    </div>

                    <div>
                      <Label>ПЕРСОНАЖ / ДЕКОР В СВОБОДНОЙ ЗОНЕ</Label>
                      <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap', marginBottom: 7 }}>
                        {SIDE_DECORS.map((sd) => (
                          <PillBtn
                            key={sd.id}
                            active={!config.stickerDataUrl && (config.sideDecorId || 'none') === sd.id}
                            onClick={() => update({ stickerDataUrl: '', sideDecorId: sd.id })}
                          >
                            {sd.title}
                          </PillBtn>
                        ))}
                      </div>
                      <div style={{ display: 'flex', gap: 6 }}>
                        <label
                          style={{
                            flex: 1,
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            background: '#38BDF8',
                            color: '#07090E',
                            padding: '7px 10px',
                            borderRadius: 10,
                            fontWeight: 800,
                            fontSize: 11.5,
                            cursor: 'pointer',
                          }}
                        >
                          <span>🖼 Загрузить PNG / Стикер сбоку</span>
                          <input type="file" accept="image/*" onChange={handleStickerUpload} style={{ display: 'none' }} />
                        </label>
                        {config.stickerDataUrl && (
                          <PillBtn active={false} onClick={() => update({ stickerDataUrl: '' })}>
                            Сброс
                          </PillBtn>
                        )}
                      </div>
                    </div>
                  </>
                )}
              </div>
            )}

            <div>
              <Label>ГОТОВЫЕ ЦВЕТОВЫЕ ПАЛИТРЫ</Label>
              <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                {PALETTES.map((pal) => (
                  <PillBtn
                    key={pal.name}
                    active={config.accentColorHex.toLowerCase() === pal.accent.toLowerCase() && config.bgColorHex.toLowerCase() === pal.bg1.toLowerCase()}
                    onClick={() =>
                      update({
                        bgColorHex: pal.bg1,
                        bgColor2Hex: pal.bg2,
                        textColorHex: pal.text,
                        subtextColorHex: pal.sub,
                        accentColorHex: pal.accent,
                        borderColorHex: pal.border,
                      })
                    }
                  >
                    {pal.name}
                  </PillBtn>
                ))}
              </div>
            </div>

            <div>
              <Label>ШРИФТ ТИПОГРАФИКИ</Label>
              <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                {FONTS.map((f) => (
                  <PillBtn key={f.id} active={config.fontFamily === f.id} onClick={() => update({ fontFamily: f.id })}>
                    {f.title}
                  </PillBtn>
                ))}
              </div>
            </div>

            <div>
              <Label>МАСШТАБ ТЕКСТА: {config.fontScale.toFixed(2)}x</Label>
              <input
                type="range"
                min="0.75"
                max="1.30"
                step="0.03"
                value={config.fontScale}
                onChange={(e) => update({ fontScale: parseFloat(e.target.value) })}
              />
            </div>

            <div>
              <Label>НАЧЕРТАНИЕ И ВЫРАВНИВАНИЕ</Label>
              <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                <PillBtn active={config.textAlign === 'LEFT'} onClick={() => update({ textAlign: 'LEFT' })}>Слева</PillBtn>
                <PillBtn active={config.textAlign === 'CENTER'} onClick={() => update({ textAlign: 'CENTER' })}>По центру</PillBtn>
                <PillBtn active={config.textAlign === 'RIGHT'} onClick={() => update({ textAlign: 'RIGHT' })}>Справа</PillBtn>
                <PillBtn active={config.isBold} onClick={() => update({ isBold: !config.isBold })}>Жирный</PillBtn>
                <PillBtn active={config.isUppercase} onClick={() => update({ isUppercase: !config.isUppercase })}>CAPS</PillBtn>
                <PillBtn active={config.textShadow} onClick={() => update({ textShadow: !config.textShadow })}>Тень</PillBtn>
              </div>
            </div>

            <div>
              <Label>АКЦЕНТНЫЙ ЦВЕТ (КОЛЬЦА, СТРЕЛКИ, ВЫДЕЛЕНИЕ)</Label>
              <SwatchBar value={config.accentColorHex} onChange={(hex) => update({ accentColorHex: hex })} />
            </div>

            <div>
              <Label>ОСНОВНОЙ ЦВЕТ ТЕКСТА</Label>
              <SwatchBar value={config.textColorHex} onChange={(hex) => update({ textColorHex: hex })} />
            </div>
          </>
        )}

        {tab === 2 && (
          <>
            <button
              type="button"
              onClick={() =>
                update({
                  bgMode: 'LIQUID_GLASS',
                  cardStyle: 'ORIGIN_SPECULAR',
                  cornerRadiusDp: 28,
                  bgOpacity: 0.85,
                })
              }
              style={{
                textAlign: 'left',
                background: 'rgba(56, 189, 248, 0.13)',
                border: '1px solid rgba(56, 189, 248, 0.48)',
                borderRadius: 14,
                padding: '10px 12px',
                cursor: 'pointer',
                color: '#F4F5F8',
              }}
            >
              <div style={{ fontSize: 12, fontWeight: 800, color: '#38BDF8' }}>
                ✦ Применить стандарт OriginOS 7 в 1 клик
              </div>
              <div style={{ fontSize: 11, color: '#94A3B8', marginTop: 3 }}>
                Скругление Atomic Squircle 28dp + Liquid Glass преломление + двойной блик рамки Light &amp; Shadow
              </div>
            </button>

            <div>
              <Label>СТИЛЬ РАМКИ И ГЛУБИНЫ</Label>
              <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                {CARD_STYLES.map((st) => (
                  <PillBtn key={st.id} active={config.cardStyle === st.id} onClick={() => update({ cardStyle: st.id })}>
                    {st.title}
                  </PillBtn>
                ))}
              </div>
            </div>

            <div>
              <Label>РАДИУС СКРУГЛЕНИЯ УГЛОВ: {config.cornerRadiusDp} DP</Label>
              <input
                type="range"
                min="0"
                max="44"
                step="1"
                value={config.cornerRadiusDp}
                onChange={(e) => update({ cornerRadiusDp: parseInt(e.target.value, 10) })}
              />
            </div>

            <div>
              <Label>ТОЛЩИНА ОБВОДКИ: {config.borderWidthDp.toFixed(1)} DP</Label>
              <input
                type="range"
                min="0"
                max="5"
                step="0.5"
                value={config.borderWidthDp}
                onChange={(e) => update({ borderWidthDp: parseFloat(e.target.value) })}
              />
            </div>

            <div>
              <Label>ЦВЕТ РАМКИ</Label>
              <SwatchBar value={config.borderColorHex} onChange={(hex) => update({ borderColorHex: hex })} />
            </div>

            <div>
              <Label>ВНУТРЕННИЙ ОТСТУП: {config.paddingScale.toFixed(2)}x</Label>
              <input
                type="range"
                min="0.7"
                max="1.3"
                step="0.05"
                value={config.paddingScale}
                onChange={(e) => update({ paddingScale: parseFloat(e.target.value) })}
              />
            </div>
          </>
        )}

        {tab === 3 && (
          <>
            <div>
              <Label>ИМЯ ВИДЖЕТА</Label>
              <TextInput value={config.name} onChange={(v) => update({ name: v })} />
            </div>

            <div>
              <Label>ТИП МАКЕТА ВИДЖЕТА</Label>
              <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                {TEMPLATE_STYLES.map((st) => (
                  <PillBtn key={st.id} active={config.templateStyle === st.id} onClick={() => update({ templateStyle: st.id })}>
                    {st.title}
                  </PillBtn>
                ))}
              </div>
            </div>

            {config.templateStyle === 'stacked_duo_clock' && (
              <div>
                <Label>ПОЗИЦИЯ ЧАСОВ ВНУТРИ ВИДЖЕТА</Label>
                <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                  {CLOCK_LAYOUTS.map((cl) => (
                    <PillBtn
                      key={cl.id}
                      active={(config.clockLayout || 'STACKED_LEFT') === cl.id}
                      onClick={() => update({ clockLayout: cl.id })}
                    >
                      {cl.title}
                    </PillBtn>
                  ))}
                </div>
              </div>
            )}

            <div>
              <Label>ПАРАМЕТРЫ ВРЕМЕНИ И ДАТЫ</Label>
              <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                <PillBtn active={config.use24Hour} onClick={() => update({ use24Hour: !config.use24Hour })}>Формат 24ч</PillBtn>
                <PillBtn active={config.showSeconds} onClick={() => update({ showSeconds: !config.showSeconds })}>Секунды</PillBtn>
                <PillBtn active={config.showDate} onClick={() => update({ showDate: !config.showDate })}>Показ даты</PillBtn>
                <PillBtn active={config.mondayFirst} onClick={() => update({ mondayFirst: !config.mondayFirst })}>Неделя с ПН</PillBtn>
              </div>
            </div>

            {config.templateStyle.startsWith('weather') && (
              <>
                <div>
                  <Label>ГОРОД И ПОГОДНЫЕ УСЛОВИЯ</Label>
                  <TextInput value={config.weatherCity} onChange={(v) => update({ weatherCity: v })} placeholder="Город" />
                </div>
                <div>
                  <Label>ТЕМПЕРАТУРА: {config.weatherTempC}°C</Label>
                  <input
                    type="range"
                    min="-40"
                    max="42"
                    value={config.weatherTempC}
                    onChange={(e) => update({ weatherTempC: parseInt(e.target.value, 10) })}
                  />
                </div>
                <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                  {[
                    ['SUNNY', 'Ясно'],
                    ['PARTLY_CLOUDY', 'Облачно'],
                    ['SNOW', 'Снег'],
                    ['RAIN', 'Дождь'],
                    ['STORM', 'Гроза'],
                  ].map(([id, lbl]) => (
                    <PillBtn key={id} active={config.weatherCondition === id} onClick={() => update({ weatherCondition: id })}>
                      {lbl}
                    </PillBtn>
                  ))}
                  <PillBtn active={!config.useCelsius} onClick={() => update({ useCelsius: !config.useCelsius })}>
                    {config.useCelsius ? '°C → °F' : '°F → °C'}
                  </PillBtn>
                </div>
              </>
            )}

            {config.templateStyle.startsWith('countdown') && (
              <>
                <div>
                  <Label>СОБЫТИЕ И ДАТА</Label>
                  <TextInput value={config.eventTitle} onChange={(v) => update({ eventTitle: v })} placeholder="Название события" />
                </div>
                <div>
                  <input
                    type="date"
                    value={config.eventDateIso}
                    onChange={(e) => update({ eventDateIso: e.target.value })}
                    style={{
                      width: '100%',
                      background: '#121520',
                      border: '1px solid #282F45',
                      borderRadius: 10,
                      color: '#F4F5F8',
                      padding: '8px 10px',
                      fontSize: 12,
                    }}
                  />
                </div>
                <PillBtn active={config.countUpMode} onClick={() => update({ countUpMode: !config.countUpMode })}>
                  {config.countUpMode ? 'Режим: Счётчик дней после' : 'Режим: Обратный отсчёт до'}
                </PillBtn>
              </>
            )}

            {config.templateStyle.startsWith('photo') && (
              <>
                <div>
                  <Label>ПОДПИСЬ POLAROID / РАМКИ</Label>
                  <TextInput value={config.photoCaption} onChange={(v) => update({ photoCaption: v })} />
                </div>
                <PillBtn active={config.showDateStamp} onClick={() => update({ showDateStamp: !config.showDateStamp })}>
                  Штамп даты плёнки
                </PillBtn>
              </>
            )}

            {(config.templateStyle.startsWith('quote') ||
              config.templateStyle === 'origin_vibe_badge' ||
              config.templateStyle === 'origin_music_vinyl' ||
              config.templateStyle === 'origin_zen_sphere') && (
              <>
                <div>
                  <Label>ТЕКСТ ЦИТАТЫ / СТИКЕРА</Label>
                  <TextInput value={config.quoteText} onChange={(v) => update({ quoteText: v })} />
                </div>
                <div>
                  <Label>АВТОР / ТЕГ</Label>
                  <TextInput value={config.quoteAuthor} onChange={(v) => update({ quoteAuthor: v })} />
                </div>
              </>
            )}

            {config.templateStyle === 'notes_checklist' && (
              <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
                <Label>ЗАДАЧИ ЧЕК-ЛИСТА</Label>
                {(config.checklistItems || []).map((it, idx) => (
                  <div key={idx} style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
                    <input
                      type="checkbox"
                      checked={it.done}
                      onChange={() => {
                        const next = config.checklistItems.map((x, i) => (i === idx ? { ...x, done: !x.done } : x));
                        update({ checklistItems: next });
                      }}
                    />
                    <span style={{ flex: 1, fontSize: 12, color: it.done ? '#8A90A2' : '#F4F5F8' }}>{it.text}</span>
                    <button
                      type="button"
                      onClick={() => update({ checklistItems: config.checklistItems.filter((_, i) => i !== idx) })}
                      style={{ background: 'transparent', border: 'none', color: '#FF5A36', cursor: 'pointer', fontSize: 12 }}
                    >
                      ✕
                    </button>
                  </div>
                ))}
                <div style={{ display: 'flex', gap: 6 }}>
                  <TextInput value={newTask} onChange={setNewTask} placeholder="Новая задача..." />
                  <PillBtn
                    active
                    onClick={() => {
                      if (!newTask.trim()) return;
                      update({ checklistItems: [...(config.checklistItems || []), { done: false, text: newTask.trim() }] });
                      setNewTask('');
                    }}
                  >
                    +
                  </PillBtn>
                </div>
              </div>
            )}
          </>
        )}
      </div>

      {/* Save / Pin Actions */}
      <div style={{ display: 'flex', gap: 8, marginTop: 4 }}>
        <button
          type="button"
          onClick={onSaveToLibrary}
          style={{
            flex: 1,
            background: '#171C29',
            color: '#F4F5F8',
            border: '1px solid #2B3248',
            borderRadius: 12,
            padding: '10px 12px',
            fontWeight: 700,
            fontSize: 12,
            cursor: 'pointer',
          }}
        >
          Сохранить в «Мои»
        </button>
        <button
          type="button"
          onClick={onPinToOriginHome}
          style={{
            flex: 1.35,
            background: '#D4FF33',
            color: '#08090C',
            border: 'none',
            borderRadius: 12,
            padding: '10px 12px',
            fontWeight: 900,
            fontSize: 12,
            cursor: 'pointer',
            boxShadow: '0 6px 18px rgba(212,255,51,0.22)',
          }}
        >
          На экран OriginOS 7 →
        </button>
      </div>
    </div>
  );
}

function Label({ children }) {
  return (
    <div style={{ fontSize: 10, fontWeight: 800, color: '#8A90A2', letterSpacing: 0.6, marginBottom: 6 }}>
      {children}
    </div>
  );
}

function TextInput({ value, onChange, placeholder }) {
  return (
    <input
      type="text"
      value={value || ''}
      placeholder={placeholder}
      onChange={(e) => onChange(e.target.value)}
      style={{
        width: '100%',
        background: '#121520',
        border: '1px solid #282F45',
        borderRadius: 10,
        color: '#F4F5F8',
        padding: '8px 10px',
        fontSize: 12,
        outline: 'none',
      }}
    />
  );
}
