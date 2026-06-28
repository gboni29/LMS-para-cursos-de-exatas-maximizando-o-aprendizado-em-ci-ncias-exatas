/* eslint-disable react-refresh/only-export-components */
import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react';
import { AnimatePresence, motion } from 'framer-motion';

const NotificationContext = createContext(null);

const ICONS = {
  success: '✓',
  error: '!',
  info: 'i',
};

export function NotificationProvider({ children }) {
  const [notifications, setNotifications] = useState([]);
  const [confirmation, setConfirmation] = useState(null);
  const timers = useRef(new Map());
  const confirmationResolver = useRef(null);

  const dismiss = useCallback((id) => {
    setNotifications((current) => current.filter((item) => item.id !== id));
    clearTimeout(timers.current.get(id));
    timers.current.delete(id);
  }, []);

  const notify = useCallback((message, type = 'success', duration = 4000) => {
    const id = crypto.randomUUID();
    setNotifications((current) => [...current, { id, message, type }]);
    timers.current.set(id, setTimeout(() => dismiss(id), duration));
    return id;
  }, [dismiss]);

  const confirmAction = useCallback((options) => {
    const config = typeof options === 'string' ? { message: options } : options;
    if (confirmationResolver.current) confirmationResolver.current(false);

    return new Promise((resolve) => {
      confirmationResolver.current = resolve;
      setConfirmation({
        title: 'Confirmar ação',
        confirmLabel: 'Confirmar',
        cancelLabel: 'Cancelar',
        tone: 'danger',
        ...config,
      });
    });
  }, []);

  const answerConfirmation = useCallback((accepted) => {
    confirmationResolver.current?.(accepted);
    confirmationResolver.current = null;
    setConfirmation(null);
  }, []);

  useEffect(() => {
    const activeTimers = timers.current;
    return () => activeTimers.forEach((timer) => clearTimeout(timer));
  }, []);

  useEffect(() => {
    if (!confirmation) return undefined;
    const handleKeyDown = (event) => {
      if (event.key === 'Escape') answerConfirmation(false);
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [confirmation, answerConfirmation]);

  const value = useMemo(() => ({ notify, dismiss, confirmAction }), [notify, dismiss, confirmAction]);

  return (
    <NotificationContext.Provider value={value}>
      {children}
      <div className="notification-region" aria-live="polite" aria-atomic="true">
        <AnimatePresence initial={false}>
          {notifications.map((item) => (
            <motion.div
              key={item.id}
              className={`notification notification-${item.type}`}
              role={item.type === 'error' ? 'alert' : 'status'}
              initial={{ opacity: 0, x: 28, scale: 0.96 }}
              animate={{ opacity: 1, x: 0, scale: 1 }}
              exit={{ opacity: 0, x: 20, scale: 0.96 }}
              transition={{ duration: 0.22 }}
            >
              <span className="notification-icon" aria-hidden="true">{ICONS[item.type] || ICONS.info}</span>
              <p>{item.message}</p>
              <button type="button" className="notification-close" onClick={() => dismiss(item.id)} aria-label="Fechar notificação">×</button>
            </motion.div>
          ))}
        </AnimatePresence>
      </div>
      <AnimatePresence>
        {confirmation && (
          <motion.div
            className="confirm-backdrop"
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            onMouseDown={() => answerConfirmation(false)}
          >
            <motion.div
              className="confirm-dialog"
              role="alertdialog"
              aria-modal="true"
              aria-labelledby="confirm-title"
              aria-describedby="confirm-message"
              initial={{ opacity: 0, y: 18, scale: 0.96 }}
              animate={{ opacity: 1, y: 0, scale: 1 }}
              exit={{ opacity: 0, y: 10, scale: 0.97 }}
              transition={{ duration: 0.2 }}
              onMouseDown={(event) => event.stopPropagation()}
            >
              <span className={`confirm-symbol confirm-${confirmation.tone}`} aria-hidden="true">?</span>
              <div className="confirm-copy">
                <h2 id="confirm-title">{confirmation.title}</h2>
                <p id="confirm-message">{confirmation.message}</p>
              </div>
              <div className="confirm-actions">
                <button type="button" className="secondary" onClick={() => answerConfirmation(false)}>{confirmation.cancelLabel}</button>
                <button type="button" className={confirmation.tone === 'danger' ? 'confirm-danger' : ''} onClick={() => answerConfirmation(true)} autoFocus>{confirmation.confirmLabel}</button>
              </div>
            </motion.div>
          </motion.div>
        )}
      </AnimatePresence>
    </NotificationContext.Provider>
  );
}

export function useNotification() {
  const context = useContext(NotificationContext);
  if (!context) throw new Error('useNotification deve ser usado dentro de NotificationProvider');
  return context;
}
