/**
 * Header Component
 * 
 * This component is responsible for rendering the header section of the application. It includes:
 * - A logo
 * - Navigation links for authenticated users and guests
 * - A user profile section with a dropdown menu containing account details, settings, and logout option
 * 
 * @component
 * @example
 * return (
 *   <Header />
 * )
 * 
 * The header adjusts its content based on whether the user is authenticated.
 * - For authenticated users, it shows a profile icon, notifications, and a dropdown menu with user details and logout.
 * - For unauthenticated users, it shows a "Log In" button.
 */

import React, { useEffect, useRef, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuthStore } from "../../../store/auth-store"; 
import "./header.scss";
import MenuIcon from "/assets/Icon.svg";
import NotificationIcon from "/assets/Notification.svg";
import ProfileIcon from "/assets/profile.svg";
import SettingsIcon from "/assets/Settings.svg";

/**
 * Header functional component.
 * 
 * This component provides a responsive header with navigation links and user profile options. 
 * It also includes functionality for handling logouts and displaying a dropdown menu for the user.
 */
function Header() {
  // State and store setup
  const user = useAuthStore((state) => state.user); // Accessing the user data from the Zustand store
  const logout = useAuthStore((state) => state.logout); // Accessing the logout action from the Zustand store
  const [showDropdown, setShowDropdown] = useState(false); // State for controlling the visibility of the dropdown menu
  const navigate = useNavigate(); // React Router hook for navigation
  const dropdownRef = useRef(null); // Ref for the dropdown menu to handle clicks outside of it

  /**
   * Handles the logout process by removing user information from localStorage 
   * and navigating the user to the home page.
   */
  const handleLogout = () => {
    localStorage.removeItem("access_token");
    localStorage.removeItem("user");
    console.log("Logging out...");
    logout(); // Calling the logout action from the store
    navigate("/"); // Redirect to home page after logout
  };

  // Effect to handle closing the dropdown when clicked outside
  useEffect(() => {
    const handleClickOutside = (event) => {
      if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
        setShowDropdown(false); // Close dropdown if clicked outside
      }
    };
    document.addEventListener("mousedown", handleClickOutside); // Attach event listener
    return () => document.removeEventListener("mousedown", handleClickOutside); // Cleanup event listener
  }, []);

  return (
    <header className="header-component">
      {/* Logo section */}
      <div className="header-logo">
        <img src={MenuIcon} alt="EnergyX logo" />
        <p className="logo-title">EnergyX</p>
      </div>

      {/* Navigation links */}
      <nav className="navbar">
        <ul className="nav-links">
          {/* Conditionally render navigation based on the user role */}
          {user ? (
            <>
              {/* For users who are not coaches */}
              {user.role !== "COACH" && (
                <>
                  <li><Link to="/">Home</Link></li>
                  <li><Link to="/coaches">Coaches</Link></li>
                </>
              )}
              {/* Common link for all authenticated users */}
              <li><Link to="/workouts">Workouts</Link></li>
            </>
          ) : (
            <>
              {/* Links for unauthenticated users */}
              <li><Link to="/">Home</Link></li>
              <li><Link to="/coaches">Coaches</Link></li>
            </>
          )}
        </ul>
      </nav>

      {/* User profile section */}
      {user ? (
        <div className="user-info">
          {/* Notifications icon */}
          <div className="notifications">
            <img src={NotificationIcon} alt="Notifications" />
          </div>

          {/* Profile icon that toggles dropdown */}
          <div className="profile" onClick={() => setShowDropdown((prev) => !prev)}>
            <img src={ProfileIcon} alt="Profile" />
          </div>

          {/* Dropdown menu for user details and logout */}
          {showDropdown && (
            <div className="dropdown-menu" ref={dropdownRef}>
              <div className="user-details">
                <p className="user-name">{user?.name} ({user?.role || "User"})</p>
                <p className="user-email">{user?.email}</p>
              </div>
              <hr />
              <div className="account-settings">
                <div className="settings-icon">
                  <img src={SettingsIcon} alt="Settings" />
                </div>
                <div className="settings-data">
                  <span>My Account</span>
                  <p>Edit account profile</p>
                </div>
              </div>
              {/* Logout button */}
              <button onClick={handleLogout} className="logout-btn">Log Out</button>
            </div>
          )}
        </div>
      ) : (
        <Link to="/signin" className="log-btn">Log In</Link>
      )}
    </header>
  );
}

export default Header;
