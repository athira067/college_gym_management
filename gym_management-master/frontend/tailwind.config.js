/** @type {import('tailwindcss').Config} */
module.exports = {
  content: [
    "./projects/shell/src/**/*.{html,ts}",
    "./projects/trainer-portal/src/**/*.{html,ts}"
  ],
  theme: {
    extend: {
      colors: {
        gymDark: {
          bg: '#080a10',        // Deepest dark background
          card: '#111520',      // Card/Panel background
          sidebar: '#090b11',   // Sidebar background
          border: '#1a202c',     // Border colors for grid/divs
          input: '#151926',      // Form input background
          textMuted: '#8b949e',  // Muted text color
        },
        gymAccent: {
          green: '#b5f63d',      // Signature neon green
          greenHover: '#a3db30', // Hover state for neon green button
          greenMuted: '#2d3725', // Dark green for badges/backgrounds
          blue: '#58a6ff',       // Metric blue/pill blue
          red: '#ff7b72',        // Metric red/pill red
        }
      },
      fontFamily: {
        sans: ['Outfit', 'Inter', 'sans-serif'],
      }
    },
  },
  plugins: [],
}
