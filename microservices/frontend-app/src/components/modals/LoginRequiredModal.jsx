import React from "react";
import "./loginrequiredmodal.scss"; // Importing the SCSS file for modal styling

/**
 * LoginRequiredModal Component
 * 
 * A reusable modal that prompts users to log in before booking a workout.
 * Appears only when `isOpen` prop is true.
 * 
 * Props:
 * - isOpen (boolean): Controls whether the modal is visible
 * - onClose (function): Function to call when closing the modal
 * - onLogin (function): Function to call when the "Log In" button is clicked
 */
function LoginRequiredModal({ isOpen, onClose, onLogin }) {
  // If modal is not open, render nothing
  if (!isOpen) return null;

  return (
    // Overlay that darkens the background
    <div className="modal-overlay">
      {/* Main modal box */}
      <div className="modal-content">

        {/* "×" button to close the modal */}
        <button className="close-button" onClick={onClose}>&times;</button>

        {/* Title of the modal */}
        <h2 className="login-title">Log in to book workout</h2>

        {/* Informative text prompting the user to log in */}
        <p className="login-text">
          You must be logged in to book a workout. Please log in to access available slots and book your session.
        </p>

        {/* Action buttons: Cancel and Log In */}
        <div className="modal-actions">
          {/* Cancel button triggers onClose to hide modal */}
          <button onClick={onClose} className="cancel-btn">Cancel</button>
          
          {/* Log In button triggers onLogin (likely redirect to login or open login modal) */}
          <button onClick={onLogin} className="login-btn">Log In</button>
        </div>
      </div>
    </div>
  );
}

export default LoginRequiredModal;
