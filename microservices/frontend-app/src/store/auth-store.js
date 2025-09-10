import { create } from 'zustand';  // Importing the 'create' function from zustand to create the store
import { persist } from 'zustand/middleware';  // Importing 'persist' middleware to persist store data across sessions

/**
 * Auth Store using Zustand
 *
 * This store is responsible for managing authentication-related data such as the user's details and login status.
 * The store persists data using localStorage with the 'persist' middleware, meaning the user's session will be maintained
 * even after the page reloads.
 */
export const useAuthStore = create()(
  persist(
    (set) => ({
      user: null, // Stores the user object, initially set to null
      setUser: (user) => set({ user }), // Function to update the user object
      logout: () => set({ user: null }) // Function to log out by setting the user to null
    }),
    { name: 'authStore' } // Name for the persisted storage, this will be stored in localStorage under 'authStore'
  )
);
