import { createSlice } from '@reduxjs/toolkit';
import { setAuthToken, clearAuthToken } from '../../api/apiClient';

const initialState = {
  user: null,
  accessToken: null,
  isAuthenticated: false,
};

const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    setCredentials: (state, action) => {
      const { accessToken, userId, role, name } = action.payload;
      state.accessToken = accessToken;
      state.user = { id: userId, role, name };
      state.isAuthenticated = true;
      setAuthToken(accessToken);
    },
    clearCredentials: (state) => {
      state.user = null;
      state.accessToken = null;
      state.isAuthenticated = false;
      clearAuthToken();
    },
  },
});

export const { setCredentials, clearCredentials } = authSlice.actions;
export default authSlice.reducer;

export const selectCurrentUser = (state) => state.auth.user;
export const selectIsAuthenticated = (state) => state.auth.isAuthenticated;
