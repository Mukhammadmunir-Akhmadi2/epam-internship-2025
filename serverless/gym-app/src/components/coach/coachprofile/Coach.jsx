/**
 * Coach Component
 * 
 * This component renders the profile and details of a specific coach, allows users to select available workout slots,
 * and handles the booking of workouts. It displays coach information, feedback, and allows for sorting of feedback 
 * based on the selected criteria. A modal is shown to confirm the booking of a workout.
 * 
 * @component
 * @example
 * return (
 *   <Coach />
 * )
 */
import React, { useState, useEffect } from "react";
import { useParams } from "react-router-dom";
import ConfirmBookingModal from "../../modals/ConfirmBookingModal";
import iconPDF from "/assets/PDF.svg";
import clockIcon from "/assets/Time.svg";
import Vector from "/assets/Vector.svg";
import { convertTo12HourFormatWithoutAMPM } from "../../../utils/utils";
import Avatar from "/assets/Avatar.jpg";
import { getCoachDetails, getAvailableSlots, getCoachFeedbacks } from "../../../api";
import AavatarFeedback from "/assets/Aavatar-feedback.png";
import DatePicker from "react-datepicker";
import starIcon from "/assets/star.svg";
import "./coach.scss";

/**
 * Coach component manages state and fetches data related to a specific coach's profile, available slots, 
 * and feedback. It also handles the booking process by interacting with a modal for confirmation.
 */
function Coach() {
  // Extract coachId from the URL params (used to fetch coach data)
  const { coachId } = useParams();

  // State hooks to manage coach data, available slots, feedback, selected date, etc.
  const [coach, setCoach] = useState(null); // Holds coach details
  const [selectedDate, setSelectedDate] = useState(new Date()); // Holds the selected workout date
  const [availableSlots, setAvailableSlots] = useState([]); // Holds available time slots for the selected date
  const [feedbacks, setFeedbacks] = useState([]); // Holds feedback for the coach
  const [currentPage, setCurrentPage] = useState(1); // Current page for pagination of feedback
  const [totalPages, setTotalPages] = useState(1); // Total number of pages for feedback pagination
  const [sortBy, setSortBy] = useState("date,desc"); // Sort criterion for feedback (e.g., by date or rating)
  const [isModalOpen, setIsModalOpen] = useState(false); // State to control the visibility of the booking confirmation modal
  const [selectedWorkout, setSelectedWorkout] = useState(null); // Holds the details of the selected workout to be booked
  const [selectedSlot, setSelectedSlot] = useState(null); // Holds the selected time slot for the workout
  const reviewsPerPage = 3; // Number of reviews to display per page

  // Fetch coach details when the component mounts or when coachId changes
  useEffect(() => {
    const fetchCoachData = async () => {
      try {
        const response = await getCoachDetails(coachId);
        setCoach(response); // Set coach data to state
      } catch (error) {
        console.error("Error fetching coach data:", error);
      }
    };

    fetchCoachData();
  }, [coachId]);

  // Fetch available slots based on the selected date when it changes
  useEffect(() => {
    const fetchSlots = async () => {
      try {
        const data = await getAvailableSlots(coachId, selectedDate);
        if (Array.isArray(data) && data[0]?.timeSlots) {
          setAvailableSlots(data[0].timeSlots);
        } else {
          setAvailableSlots([]);
        }
      } catch (error) {
        console.error("Error fetching available slots:", error);
        setAvailableSlots([]);
      }
    };

    fetchSlots();
  }, [coachId, selectedDate]);


  // Fetch feedbacks when coachId, currentPage, or sortBy changes
  useEffect(() => {
    const fetchFeedbacks = async () => {
      try {
        const data = await getCoachFeedbacks(coachId, currentPage-1, reviewsPerPage, sortBy);
        setFeedbacks(data.content || []);
        setTotalPages(Math.ceil(data.totalElements / reviewsPerPage));
      }catch (error) {
        console.error("Error fetching feedbacks:", error);
      }
    };

    fetchFeedbacks();
  }, [coachId, currentPage, sortBy]);

  // Handle slot selection, update the selectedSlot state
  const handleSlotSelection = (slot) => {
    setSelectedSlot(slot); // Set selected slot
  };

  // Handle the booking of the workout
  const handleBookWorkout = () => {
    if (!selectedSlot) {
      alert("Please select a slot before booking!"); // Ensure a slot is selected before booking
      return;
    }

    // Convert the selected 24-hour time slot to 12-hour format
    const time24hr = convertTo12HourFormatWithoutAMPM(selectedSlot);

    // Log selected workout details for debugging
    setSelectedWorkout({
      coachId: coach.coachId,
      coachName: coach.name,
      coachAvatar: coach.imageUrl || Avatar,
      coachDescription: coach.summary,
      rating: coach.rating,
      activity: "Yoga", // Hardcoded activity for now
      duration: "1", // Hardcoded duration for now
      date: selectedDate.toDateString(),
      time: time24hr, // Use the selected slot time directly
    });

    // Open the modal to confirm the booking
    setIsModalOpen(true);
  };

  // Loading state when coach data is being fetched
  if (!coach) return <p>Loading...</p>;

  return (
    <>
      {/* Coach Profile Section */}
      <div className="coach-profile">
        <div className="coach-reference">
          <h4 className="coach-path">Coaches</h4>
          <span className="arrow-next">
            <img src={Vector} alt="arrow-next" />
          </span>
          <p className="coach-name">{coach.name}</p>
        </div>

        <div className="main">
          {/* Coach Information Sidebar */}
          <aside className="aside">
            <img
              src={coach.imageUrl || Avatar}
              alt="Coach"
              className="aside__image"
            />
            <div className="aside__content">
              <div className="info-head">
                <div className="head-left">
                  <p className="head-name">{coach.name}</p>
                  <p className="head-description">{coach.summary}</p>
                </div>
                <div className="head-grade">
                  <p className="grade-number">{coach.rating.toFixed(2)}</p>
                  <img src={starIcon} alt="star icon" />
                </div>
              </div>

              <div className="aside__about">
                <h3>About coach</h3>
                <p className="coach-story">{coach.about}</p>
              </div>


              <div className="aside__specialization">
                <h3>Specialization</h3>
                <div className="specialization__list">
                  <ul>
                    {coach.specializations.map((item, index) => (
                      <li key={index}>{item}</li>
                    ))}
                  </ul>
                </div>
              </div>

              <div className="aside__certificates">
                <h3>Certificates</h3>
                <ul className="certification__list">
                  {coach.fileUrls.map((item, index) => (
                    <li key={index} className="certification__item">
                      <img
                        src={iconPDF}
                        alt="PDF icon"
                        className="certification__icon"
                      />
                      <a
                        href={item} // Replace with real file URL
                        target="_blank"
                        rel="noopener noreferrer"
                      >
                        {item.replace("/assets/", "").replace(/_/g, " ")}
                      </a>
                    </li>
                  ))}
                </ul>


              </div>

              <button className="aside__button aside__button--primary" onClick={handleBookWorkout}>
                Book Workout
              </button>
              <button className="aside__button aside__button--secondary">Repeat Previous Workout</button>
            </div>
          </aside>



          {/* Main Content Section */}
          <section className="content">
            <div className="schedule">
              <h3 className="schedule-title">SCHEDULE</h3>
              <div className="date-container">
                <div className="calendar-time">
                  {/* Date Picker to select date for available slots */}
                  <DatePicker selected={selectedDate} onChange={setSelectedDate} inline />
                </div>
                <div className="slots">
                  <div className="slots-title">
                    <h4>{new Intl.DateTimeFormat("en-US", { month: "long", day: "numeric" }).format(selectedDate)}</h4>
                    <p className="available-text">{availableSlots.length} slots available</p>
                  </div>
                  <div className="slots-list">
                    <ul>
                      {availableSlots.length > 0 ? (
                        availableSlots.map((slot, index) => (
                          <li key={index} onClick={() => handleSlotSelection(slot)} className="slot-item">
                            <div>{slot}</div> {/* Display slot time */}
                          </li>
                        ))
                      ) : (
                        <li>No available slots</li> // Message when no slots are available
                      )}
                    </ul>
                  </div>
                </div>
              </div>
            </div>

            {/* Upcoming Workouts Section */}
            <div className="upcoming-workouts">
              <h3 className="schedule-title">UPCOMING WORKOUTS</h3>
              <div className="event">
                <div className="event-details">
                  <p className="event-name">Yoga</p>
                  <p className="event-time">July 9, 9:30</p>
                </div>
                <div className="duration">
                  <img src={clockIcon} alt="Clock icon" className="duration-icon" />
                  <p className="duration-text">1 hour</p>
                </div>
              </div>
            </div>

            {/* Feedback Section */}
            <div className="feedback">
              <div className="feedback-part">
                <div className="feedback__slogan">
                  <h3 className="feedback-title">FEEDBACK</h3>
                </div>
                <div className="down">
                  <label htmlFor="sort">Sort by</label>
                  <select id="sort" className="custom-select" value={sortBy} onChange={(e) => setSortBy(e.target.value)}>
                    <option value="rating,asc">Rating (Low to High)</option>
                    <option value="rating,desc">Rating (High to Low)</option>
                    <option value="date,asc">Date (Oldest First)</option>
                    <option value="date,desc">Date (Newest First)</option>
                  </select>
                </div>
              </div>
              <div className="feedbacks-container">
                {feedbacks.length > 0 ? (
                  feedbacks.map((feedback, index) => (
                    <div key={`${feedback.id}-${index}`} className="review">
                      <div className="headline">
                        <img src={feedback.clientImageUrl || AavatarFeedback} alt="Avatar" />
                        <div className="headline-top">
                          <div className="headline-info">
                            <p className="user-name">{feedback.clientName}</p>
                            <p className="user-feedback-date">{new Date(feedback.date).toLocaleDateString()}</p>
                          </div>

                          <div className="headline-grade">
                            {[...Array(Math.round(feedback.rating))].map((_, i) => (
                              <img key={i} src={starIcon} alt="star" />
                            ))}
                          </div>


                        </div>
                      </div>
                      <div className="text-part">
                        <p className="feedback-text">{feedback.message}</p>
                      </div>
                    </div>
                  ))
                ) : (
                  <p>No feedbacks available.</p>
                )}
              </div>

              {/* Pagination for feedback */}
              <div className="pagination">
                {[...Array(totalPages)].map((_, index) => (
                  <span
                    key={index}
                    className={`page-number ${currentPage === index + 1 ? "active" : ""}`}
                    onClick={() => setCurrentPage(index + 1)}
                  >
                    {index + 1}
                  </span>
                ))}
                {currentPage < totalPages && (
                  <span className="next" onClick={() => setCurrentPage(currentPage + 1)}>»</span>
                )}
              </div>
            </div>
          </section>
        </div>
      </div>

      {/* Confirm Booking Modal */}
      <ConfirmBookingModal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        workout={selectedWorkout}
      />
    </>
  );
}

export default Coach;
