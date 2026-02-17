/** @type {import('tailwindcss').Config} */
module.exports = {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx,svelte}",
  ],
  theme: {
    extend: {
      colors: {
        gruvbox: {
          // Dark mode colors
          bg: '#282828',
          bg0: '#282828',
          bg1: '#3c3836',
          bg2: '#504945',
          bg3: '#665c54',
          bg4: '#7c6f64',
          
          // Light mode colors
          fg: '#ebdbb2',
          fg0: '#fbf1c7',
          fg1: '#ebdbb2',
          fg2: '#d5c4a1',
          fg3: '#bdae93',
          fg4: '#a89984',
          
          // Accent colors
          red: '#cc241d',
          'red-light': '#fb4934',
          green: '#98971a',
          'green-light': '#b8bb26',
          yellow: '#d79921',
          'yellow-light': '#fabd2f',
          blue: '#458588',
          'blue-light': '#83a598',
          purple: '#b16286',
          'purple-light': '#d3869b',
          aqua: '#689d6a',
          'aqua-light': '#8ec07c',
          orange: '#d65d0e',
          'orange-light': '#fe8019',
          gray: '#928374',
        }
      }
    },
  },
  plugins: [],
}
