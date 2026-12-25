import { definePreset } from '@primeuix/themes';
import Aura from '@primeuix/themes/aura';

const sea = {
  50: '#eef3fd',
  100: '#d7e3fa',
  200: '#adc6f4',
  300: '#7da3ec',
  400: '#4a7ce0',
  500: '#175ae9',
  600: '#1146bb',
  700: '#0c3482',
  800: '#0a2a68',
  900: '#08214f',
  950: '#051534',
};

const stone = {
  0: '#ffffff',
  50: '#f6f8fb',
  100: '#e9edf3',
  200: '#d8dee7',
  300: '#b6c0ce',
  400: '#8b97a8',
  500: '#677489',
  600: '#55627a',
  700: '#35445a',
  800: '#28354a',
  900: '#1d2838',
  950: '#101826',
};

export const TallyoPreset = definePreset(Aura, {
  primitive: {
    borderRadius: {
      none: '0',
      xs: '10px',
      sm: '10px',
      md: '10px',
      lg: '10px',
      xl: '10px',
    },
  },
  semantic: {
    primary: sea,
    colorScheme: { light: { surface: stone } },
  },
});
