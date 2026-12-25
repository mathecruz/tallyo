/** @type {import('tailwindcss').Config} */
import PrimeUI from "tailwindcss-primeui";

module.exports = {
  content: ["./src/**/*.{html,ts}"],
  theme: {
    extend: {
      colors: {
        navy: "#35445a",
        ink: "#1d2838",
        stone: "#f6f8fb",
        sea: { DEFAULT: "#175ae9", deep: "#1146bb" },
        shore: "#10bea2",
      },
      fontFamily: {
        sans: ["Sofia Sans", "Helvetica Neue", "Arial", "sans-serif"],
      },
    },
  },
  plugins: [PrimeUI],
};
