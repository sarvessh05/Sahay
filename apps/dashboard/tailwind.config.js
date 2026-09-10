/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        // Emerald Zenith & Sahay Tactical Theme Palette
        brand: {
          50: '#ecfdf5',
          100: '#d1fae5',
          500: '#10b981', // Signal Emerald
          600: '#059669',
          900: '#064e3b',
        },
        dark: {
          950: '#070a0f', // Deepest background
          900: '#0d1117', // Main background
          850: '#131924', // Panel background
          800: '#161b22', // Card background
          700: '#21262d', // Border / Divider
          600: '#30363d', // Input background
        },
        priority: {
          p0: '#ef4444', // Red Critical
          p1: '#f59e0b', // Amber High
          p2: '#eab308', // Yellow Medium
          p3: '#3b82f6', // Blue Low
        },
        status: {
          gateway: '#06b6d4', // Cyan
          responder: '#6366f1', // Indigo
          hazard: '#f97316', // Orange
        }
      },
      fontFamily: {
        mono: ['JetBrains Mono', 'ui-monospace', 'SFMono-Regular', 'Menlo', 'Monaco', 'Consolas', 'monospace'],
        sans: ['Inter', 'system-ui', 'sans-serif'],
      },
      animation: {
        'pulse-fast': 'pulse 1s cubic-bezier(0.4, 0, 0.6, 1) infinite',
        'radar-ping': 'radarPing 2.5s cubic-bezier(0, 0, 0.2, 1) infinite',
      },
      keyframes: {
        radarPing: {
          '0%': { transform: 'scale(0.8)', opacity: '0.8' },
          '80%, 100%': { transform: 'scale(2.4)', opacity: '0' },
        },
      },
    },
  },
  plugins: [],
}
