import { useEffect, useRef } from 'react';
import { useDispatch } from 'react-redux';
import { addNotification } from '../features/notifications/slice';
import { connectWebSocket, disconnectWebSocket } from '../websocket/client';
import { useAuth } from './useAuth';

export function useWebSocket() {
  const dispatch = useDispatch();
  const { isAuthenticated } = useAuth();
  const connected = useRef(false);

  useEffect(() => {
    if (isAuthenticated && !connected.current) {
      connected.current = true;
      connectWebSocket((payload) => {
        dispatch(addNotification({
          id: payload.notificationId || crypto.randomUUID(),
          eventType: payload.type,
          payload: payload.data,
          status: 'UNREAD',
          createdAt: new Date().toISOString(),
        }));
      });
    }
    return () => {
      if (connected.current) {
        disconnectWebSocket();
        connected.current = false;
      }
    };
  }, [isAuthenticated, dispatch]);
}
