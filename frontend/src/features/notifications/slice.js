import { createSlice } from '@reduxjs/toolkit';

const notificationsSlice = createSlice({
  name: 'notifications',
  initialState: {
    items: [],
    unreadCount: 0,
  },
  reducers: {
    addNotification: (state, action) => {
      state.items.unshift(action.payload);
      state.unreadCount += 1;
    },
    setNotifications: (state, action) => {
      state.items = action.payload.items;
      state.unreadCount = action.payload.unreadCount;
    },
    markRead: (state, action) => {
      const notif = state.items.find(n => n.id === action.payload);
      if (notif && notif.status === 'UNREAD') {
        notif.status = 'READ';
        state.unreadCount = Math.max(0, state.unreadCount - 1);
      }
    },
    markAllRead: (state) => {
      state.items.forEach(n => { n.status = 'READ'; });
      state.unreadCount = 0;
    },
  },
});

export const { addNotification, setNotifications, markRead, markAllRead } = notificationsSlice.actions;
export default notificationsSlice.reducer;
