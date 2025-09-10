/**
 * Available component displays a list of available workouts and allows users to view coach profiles, 
 * book workouts, and handle login requirements if the user is not logged in.
 */
import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import LoginRequiredModal from "../../modals/loginRequiredModal";
import ConfirmBookingModal from "../../modals/ConfirmBookingModal";
import "./available.scss";
import starIcon from "/assets/star.svg";
import dumbellIcon from "/assets/dumbbell.svg";
import clockIcon from "/assets/Time.svg";
import calendarIcon from "/assets/Calendar.svg";
import { formatDisplayDate } from "../../../utils/utils";

function Available({ workouts = [] }) {
  // useNavigate hook to navigate between different routes
  const navigate = useNavigate();
  
  // State hooks to manage user data and modal visibility
  const [user, setUser] = useState(null); // Holds the current user
  const [isLoginModalOpen, setIsLoginModalOpen] = useState(false); // Controls the login modal visibility
  const [isBookingModalOpen, setIsBookingModalOpen] = useState(false); // Controls the booking modal visibility
  const [selectedWorkout, setSelectedWorkout] = useState(null); // Holds the selected workout for booking

  // Effect hook to check if a user is logged in by retrieving the user data from localStorage
  useEffect(() => {
    const storedUser = localStorage.getItem("user");
    if (storedUser) {
      setUser(JSON.parse(storedUser)); // Set user if found in localStorage
    }
  }, []);

  /**
   * Redirects to the coach's profile page when clicking on the coach profile button.
   * @param {string} coachId - ID of the coach
   */
  const handleCoachProfile = (coachId) => {
    navigate(`/coach/${coachId}`); // Navigate to the specific coach's profile page
  };

  /**
   * Handles the booking process. If the user is not logged in, opens the login modal.
   * Otherwise, opens the booking confirmation modal.
   * @param {Object} workout - The selected workout to be booked
   */
  const handleBookWorkout = (workout) => {
    if (!user) {
      setIsLoginModalOpen(true); // If the user is not logged in, show the login modal
      return;
    }
    setSelectedWorkout(workout); // Set the selected workout for booking
    setIsBookingModalOpen(true); // Open the booking modal
  };

  /**
   * Confirms the booking and closes the booking modal. 
   * TODO: Implement the booking logic (e.g., API request to confirm the booking).
   */
  const confirmBooking = () => {
    // TODO: Implement booking logic (e.g., API request)
    setIsBookingModalOpen(false); // Close the booking modal after confirmation
  };

  // Return null if no workouts are available
  if (!workouts.length) return null;

  return (
   
      <section className="available-content">
        <h3 className="available-title">Available Workouts</h3>
        <div className="row">
          {/* Loop through the workouts and render each workout card */}
          {workouts.map((workout) => (
            <div className="card" key={workout.id}>
              <div className="work-info">
                {/* Trainer Information */}
                <div className="trainer-info">
                  <img src={workout.coachAvatar} alt="Trainer Avatar" className="avatar" />
                  <div className="personal-info">
                    <h4 className="trainer-name">{workout.coachName}</h4>
                    <p className="trainer-description">{workout.coachDescription}</p>
                    <div className="grade">
                      {workout.rating} <img src={starIcon} alt="Rating" className="list-icon" />
                    </div>
                  </div>
                </div>

                {/* Booking Details */}
                <div className="booking-details">
                  <h4 className="details-text">Booking Details</h4>
                  <ul className="details-list">
                    <li>
                      <img className="list-icon" src={dumbellIcon} alt="Type" />
                      <span className="list-word">Type:</span> {workout.activity}
                    </li>
                    <li>
                      <img className="list-icon" src={clockIcon} alt="Time" />
                      <span className="list-word">Time:</span> {workout.duration}h
                    </li>
                    <li>
                      <img className="list-icon" src={calendarIcon} alt="Date" />
                      <span className="list-word">Date:</span> {formatDisplayDate(workout.date)}, {workout.time}
                    </li>
                  </ul>
                </div>
              </div>

              {/* Additional Availability */}
              <div className="content-details">
                {workout.description && <p className="content-text">{workout.description}</p>}
                {workout.alternateTimes?.length > 0 && (
                  <div className="speciality">
                    <p className="available-text">Also available for this date:</p>
                    <ul className="times">
                      {workout.alternateTimes.map((time, index) => (
                        <li key={index}>{time}</li> 
                      ))}

                    </ul>
                  </div>
                )}
              </div>

              {/* Actions */}
              <div className="actions">
                <button className="book-workout" onClick={() => handleCoachProfile(workout.coachId)}>
                  Coach Profile
                </button>
                <button className="book-workout1" onClick={() => handleBookWorkout(workout)}>
                  Book Workout
                </button>
              </div>
            </div>
          ))}
        </div>

        {/* Login Required Modal */}
        <LoginRequiredModal
          isOpen={isLoginModalOpen}
          onClose={() => setIsLoginModalOpen(false)}
          onLogin={() => navigate("/signin")}
        />

        {/* Booking Confirmation Modal */}
        {selectedWorkout && (
          <ConfirmBookingModal
            isOpen={isBookingModalOpen}
            workout={selectedWorkout}
            onClose={() => setIsBookingModalOpen(false)}
            onConfirm={confirmBooking}
          />
        )}
      </section>
  );
}

export default Available;

