/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        // Soft sage, mist blue & muted lavender pastel light theme
        canvas: '#EAF0ED',
        canvasAlt: '#E7EEF3',
        surface: '#F3F6F3',
        surfaceAlt: '#E8F0ED',
        subtle: '#E2EBE8',
        borderSoft: '#D8E2DC',
        ink: {
          DEFAULT: '#293B3A',
          secondary: '#4B5F5C',
          muted: '#62736F',
          faint: '#869793',
        },
        accent: {
          DEFAULT: '#568579',
          light: '#6F9C91',
          hover: '#477066',
          soft: '#DFECE8',
          border: '#BDD3CC',
        },
        mist: {
          DEFAULT: '#6D82A4',
          light: '#8799B8',
          soft: '#E3EAF2',
          border: '#C6D3E2',
        },
        lavender: {
          DEFAULT: '#8478A3',
          light: '#A49ABD',
          hover: '#726691',
          soft: '#ECE8F3',
          border: '#D5CCE6',
        },
        success: {
          DEFAULT: '#568A6C',
          light: '#79A58B',
          soft: '#E0EFE6',
          border: '#BDD8C8',
        },
        warning: {
          DEFAULT: '#A67A3C',
          light: '#D5AD72',
          soft: '#F4ECDE',
          border: '#E4D0AE',
        },
        danger: {
          DEFAULT: '#A85F5F',
          light: '#C98282',
          soft: '#F3E4E4',
          border: '#E0C2C2',
        },
      },
      boxShadow: {
        card: '0 2px 6px rgba(41, 59, 58, 0.05), 0 1px 2px rgba(41, 59, 58, 0.04)',
        cardHover: '0 8px 20px rgba(41, 59, 58, 0.09)',
      },
    },
  },
  plugins: [],
};
