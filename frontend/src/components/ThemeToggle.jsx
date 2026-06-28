import { motion } from 'framer-motion';
import { useTheme } from '../theme/ThemeContext';

export default function ThemeToggle({ compact = false }) {
  const { theme, toggleTheme } = useTheme();
  const isDark = theme === 'dark';

  return (
    <motion.button
      type="button"
      className={`theme-toggle${compact ? ' compact' : ''}`}
      onClick={toggleTheme}
      whileTap={{ scale: 0.9, rotate: 12 }}
      aria-label={isDark ? 'Ativar modo claro' : 'Ativar modo escuro'}
      title={isDark ? 'Ativar modo claro' : 'Ativar modo escuro'}
    >
      <motion.span key={theme} initial={{ opacity: 0, rotate: -45, scale: 0.6 }} animate={{ opacity: 1, rotate: 0, scale: 1 }} aria-hidden="true">
        {isDark ? '☀' : '☾'}
      </motion.span>
      {!compact && <span>{isDark ? 'Modo claro' : 'Modo escuro'}</span>}
    </motion.button>
  );
}
