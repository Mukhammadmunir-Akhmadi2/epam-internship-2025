/**
 * SubHeader Component
 * 
 * The SubHeader component displays a dynamic page title based on the user's role 
 * and the current page in the application. It uses the `useLocation` hook from 
 * `react-router-dom` to determine the current route and the `useAuthStore` hook 
 * from the application's state store to retrieve user information (if logged in).
 * 
 * Depending on the user's role (either "COACH" or a regular user) and the page 
 * they are visiting, the title will either greet the user or display a default 
 * message like "Welcome" or "My Workouts".
 * 
 * Features:
 * - Conditional rendering based on route (`/workouts`, `/`, etc.).
 * - Dynamic greeting based on the user's role and login status.
 * 
 * @returns {JSX.Element} The rendered SubHeader component with a dynamic title.
 */

import React from "react";
import { useLocation } from "react-router-dom"; // Hook to get current page location
import "./subheader.scss"; // Styles for the SubHeader component
import { useAuthStore } from "../../../store/auth-store"; // Access to the user state

function SubHeader() {
    // Retrieving the user state from the store
    const user = useAuthStore((state) => state.user);
    const location = useLocation(); // Getting the current URL path

    // Default page title
    let pageTitle = "Welcome"; 

    // Conditional logic to set the page title based on route and user role
    if (location.pathname.includes("/workouts")) {
        if (user?.role === "COACH") {
            pageTitle = `Welcome, ${user.name}!`; // Coach-specific greeting
        } else {
            pageTitle = "My Workouts"; // For regular users visiting the workouts page
        }
    } else if (location.pathname === "/") {
        if (user) {
            // Different greetings for logged-in users based on their role
            pageTitle = user.role === "COACH" 
                ? `Welcome, ${user.name}!` // Greeting for coaches
                : `Hello, ${user.name}!`; // Greeting for regular users
        } else {
            pageTitle = "Welcome!"; // Default message when no user is logged in
        }
    }

    // JSX structure for the component rendering
    return (
        <div className="sub-head">
            <h3 className="sub-title">{pageTitle}</h3>
        </div>
    );
}

export default SubHeader;
