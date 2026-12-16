/** @type {import('tailwindcss').Config} */
module.exports = {
  content: [
    "./projects/shell/src/**/*.{html,ts}",
    "./projects/admin-mfe/src/**/*.{html,ts}"
  ],
  theme: {
    extend: {
      colors: {
        darkBg: '#0A0E1A',
        darkCard: '#121829',
        darkSidebar: '#090d16',
        limeGreen: '#A3E635',
        limeHover: '#84CC16',
      }
    },
  },
  plugins: [],
}
