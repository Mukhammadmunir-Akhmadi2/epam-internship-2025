/**
 * ConfirmBookingModal Component
 * 
 * The ConfirmBookingModal component displays a confirmation modal for users to review 
 * and confirm their workout booking. The modal shows details about the selected workout, 
 * the coach, and the date/time, allowing the user to finalize their booking.
 * 
 * It utilizes the Zustand store to retrieve the currently logged-in user and the workout 
 * details passed as props. The component sends the booking request to an API and displays 
 * a success or error notification based on the API response.
 * 
 * Features:
 * - Displays workout details like coach name, activity type, and time.
 * - Allows the user to confirm the booking or cancel.
 * - Sends a booking request to an API and handles the response.
 * - Shows notifications based on the booking status (success or failure).
 * 
 * @param {Object} props - The props for the component.
 * @param {boolean} props.isOpen - Controls whether the modal is open or closed.
 * @param {function} props.onClose - Callback function to close the modal.
 * @param {Object} props.workout - The workout details to be confirmed.
 * 
 * @returns {JSX.Element|null} The rendered ConfirmBookingModal component or null if the modal is closed.
 */

import React from "react";
import "./confirmbookingmodal.scss"; // Styles for the ConfirmBookingModal component
import starIcon from "/assets/star.svg"; // Star icon for ratings
import calendarIcon from "/assets/Calendar.svg"; // Calendar icon for date
import clockIcon from "/assets/Time.svg"; // Clock icon for time
import dumbellIcon from "/assets/dumbbell.svg"; // Dumbbell icon for activity type
import { formatDisplayDate } from "../../utils/utils"; // Helper function for date formatting
import { notification } from "antd"; // Ant Design notification for success/error messages
import { bookModal } from "../../api";
import { useAuthStore } from "../../store/auth-store"; // Zustand store for user state
import { convertDateToISO } from "../../utils/utils"; // Helper function to convert date to ISO format
import { fixedTimeSlot } from "../../utils/utils"; // Helper function to handle fixed time slots

function ConfirmBookingModal({ isOpen, onClose, workout }) {
  // Retrieve the user data from Zustand store
  const { user } = useAuthStore(); // Get user from Zustand

  // If the modal is not open or workout data is missing, return null (no render)
  if (!isOpen || !workout) return null;

  /**
   * handleConfirmBooking function
   * 
   * This function handles the booking confirmation process. It formats the workout
   * date, constructs the booking data, and sends it to an API endpoint to create a 
   * new workout booking. Notifications are displayed based on the success or failure 
   * of the API request.
   */

  const handleConfirmBooking = async () => {
    console.log(" User from Zustand:", user);
  
    const time24hr = convertDateToISO(workout.date);
  
    const bookingData = {
      clientId: user.userId,
      coachId: workout.coachId,
      date: time24hr,
      timeSlot: fixedTimeSlot(workout.time.split(" ")[0]),
    };
  
    console.log(" Sending booking data:", bookingData);
  
    try {
      const response = await bookModal(bookingData);
      console.log("API Response:", response);
  
      notification.success({
        message: "Success",
        description: "The new workout has been scheduled successfully.",
        placement: "top",
        duration: 4,
      });
  
      onClose();
    } catch (error) {
      console.error("Booking error:", error);
  
      const errorMessage =
        error?.response?.data?.message || error.message || "Unknown error occurred";
  
      notification.error({
        message: "Booking Failed",
        description: errorMessage,
        placement: "top",
        duration: 4,
      });
    }
  };
  



  // JSX structure for the modal component rendering
  return (
    <div className="modal-overlay">
      <div className="modal-content">
        {/* Close Button */}
        <button className="close-button" onClick={onClose}>✕</button>

        <h2 className="modal-title">Confirm your booking</h2>
        <p className="modal-subtitle">Please double-check your workout details.</p>

        <div className="workout-details">
          {/* Coach Info */}
          <div className="trainer-information">
            <img src={workout.coachAvatar} alt="Coach Avatar" className="trainer-photo" />
            <div>
              <h3 className="trainer-name">{workout.coachName}</h3>
              <p className="trainer-description">{workout.coachDescription}</p>
              <div className="rating">
                {workout.rating} <img src={starIcon} alt="Star" className="icon" />
              </div>
            </div>
          </div>

          {/* Workout Info */}
          <div className="workout-info">
            <ul className="details-list">
              <li>
                <img src={dumbellIcon} alt="Type" className="icon" />
                <span>Type: </span>{workout.activity}
              </li>
              <li>
                <img src={clockIcon} alt="Time" className="icon" />
                <span>Time: </span>{workout.duration}h
              </li>
              <li>
                <img src={calendarIcon} alt="Date" className="icon" />
                <span>Date: </span>
                <div className="date-time">
                  {formatDisplayDate(workout.date)}, {workout.time}
                </div>
              </li>
            </ul>
          </div>
        </div>

        {/* Confirmation Button */}
        <button className="confirm-button" onClick={handleConfirmBooking}>
          Confirm
        </button>
      </div>
    </div>
  );
}

export default ConfirmBookingModal;
