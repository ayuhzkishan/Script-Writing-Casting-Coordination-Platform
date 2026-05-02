import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client/dist/sockjs.min.js';
import { getAuthToken } from '../api/apiClient';

let stompClient = null;

export function connectWebSocket(onNotification) {
  const token = getAuthToken();
  stompClient = new Client({
    webSocketFactory: () => new SockJS('/ws'),
    connectHeaders: { Authorization: `Bearer ${token}` },
    onConnect: () => {
      console.log('WebSocket connected');
      stompClient.subscribe('/user/queue/notifications', (frame) => {
        try {
          const payload = JSON.parse(frame.body);
          onNotification(payload);
        } catch (e) {
          console.error('Failed to parse notification', e);
        }
      });
    },
    onDisconnect: () => console.log('WebSocket disconnected'),
    onStompError: (frame) => console.error('STOMP error', frame),
    reconnectDelay: 5000,
  });
  stompClient.activate();
}

export function disconnectWebSocket() {
  stompClient?.deactivate();
  stompClient = null;
}
