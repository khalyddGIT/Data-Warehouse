/** Configuracion de compilacion de Tailwind para Anuario LatAm.
 *  Compilar con:
 *    npx tailwindcss@3.4.17 -c tailwind.config.js
 *        -i src/main/resources/static/css/src/input.css
 *        -o src/main/resources/static/css/tw.css --minify
 */
module.exports = {
  content: ['src/main/resources/templates/**/*.html'],
  theme: {
    extend: {
      colors: {
        papel: '#FCFBF8',
        tinta: '#131C33',
        rojo: '#D7263D',
        sol: '#E9A820',
        hueso: '#5B6478'
      },
      fontFamily: {
        display: ['Archivo', 'sans-serif'],
        sans: ['"IBM Plex Sans"', 'sans-serif'],
        mono: ['"IBM Plex Mono"', 'monospace']
      }
    }
  },
  plugins: []
};
