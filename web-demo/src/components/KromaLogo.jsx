import React from 'react';

export function KromaLogo({ size = 38 }) {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 256 256"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      style={{ flexShrink: 0 }}
    >
      <defs>
        <linearGradient id="kromaBg" x1="0" y1="0" x2="256" y2="256" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#141826" />
          <stop offset="100%" stopColor="#090A0F" />
        </linearGradient>
        <linearGradient id="kromaRim" x1="0" y1="0" x2="256" y2="256" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#FFFFFF" stopOpacity="0.45" />
          <stop offset="50%" stopColor="#282E42" stopOpacity="0.6" />
          <stop offset="100%" stopColor="#38BDF8" stopOpacity="0.55" />
        </linearGradient>
      </defs>
      <rect x="8" y="8" width="240" height="240" rx="62" fill="url(#kromaBg)" stroke="url(#kromaRim)" strokeWidth="5" />
      <path d="M68 12V244M128 12V244M188 12V244M12 68H244M12 128H244M12 188H244" stroke="#1E2436" strokeWidth="1.5" strokeOpacity="0.55" />
      <rect x="48" y="48" width="54" height="160" rx="18" fill="#F4F5F8" />
      <circle cx="75" cy="76" r="9" fill="#090A0F" />
      <path d="M148 48H190C199.941 48 208 56.0589 208 66V92C208 99.8 202.9 106.7 195.4 108.9L129.4 126C121.6 128 114 122.1 114 114V88C114 83.4 115.8 79 119 75.7L148 48Z" fill="#D4FF33" />
      <path d="M129.4 134L195.4 151.1C202.9 153.3 208 160.2 208 168V190C208 199.941 199.941 208 190 208H148L119 180.3C115.8 177 114 172.6 114 168V146C114 137.9 121.6 132 129.4 134Z" fill="#FF5A36" />
      <circle cx="118" cy="130" r="7" fill="#38BDF8" />
    </svg>
  );
}
