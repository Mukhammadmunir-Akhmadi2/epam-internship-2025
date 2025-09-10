/**
 * Content Component
 * 
 * The Content component is responsible for displaying a search form that allows users to filter workouts
 * by sport type, date, time, and coach. It fetches workout data from an external API based on the selected filters,
 * displays the available workouts, or shows a message and illustration if no workouts match the criteria.
 * 
 * @component
 * @example
 * return (
 *   <Content />
 * );
 */

import React, { useState,useEffect } from "react";
import SubHeader from "../subHeader/SubHeader";
import DatePicker from "react-datepicker";
import "react-datepicker/dist/react-datepicker.css";
import "./content.scss";
import Arrow from "/assets/Arrow.png";
import Available from "../available/Available";
import illustration from "/assets/Illustration.jpg";
import { getAvailableWorkouts } from "../../../api";

// API URL for fetching workouts data
// const API_URL =
//   "https://backend-fitness-app-run6team3-sb-dev.development.krci-dev.cloudmentor.academy/workouts/available";

function Content() {
    /**
     * State variables:
     * 
     * @state sport (string) - The selected sport type for filtering workouts. Default is "all".
     * @state selectedDate (Date) - The selected date for filtering workouts. Default is the current date.
     * @state time (string) - The selected time for filtering workouts. Default is "all".
     * @state coach (string) - The selected coach for filtering workouts. Default is "all".
     * @state filteredWorkouts (Array) - Holds the filtered list of workouts based on search criteria.
     * @state loading (boolean) - Tracks if the data is being fetched.
     * @state error (string|null) - Stores any error messages if fetching workouts fails.
     * @state searched (boolean) - Tracks if a search has been performed.
     */
    const [sport, setSport] = useState("all");
    const [selectedDate, setSelectedDate] = useState(new Date());
    const [time, setTime] = useState("all");
    const [coach, setCoach] = useState("all");
    const [filteredWorkouts, setFilteredWorkouts] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const [searched, setSearched] = useState(false); // Track if a search was performed

    /**
     * Fetch workouts based on the selected filters (sport, date, time, coach).
     * The results are filtered and displayed in the Available component.
     * 
     * @async
     * @function fetchWorkouts
     */
    const fetchWorkouts = async () => {
        setLoading(true);
        setError(null);
    
        try {
          const formattedDate = selectedDate.toISOString().split("T")[0];  // Format date as ISO string
    
          // Fetch data using the updated API function
          const data = await getAvailableWorkouts(sport, formattedDate, time, coach);
          console.log("Fetched Workouts:", data);
          setFilteredWorkouts(data); // Set the filtered workouts state
        } catch (err) {
          console.error("Error fetching workouts:", err);
          setError("Failed to fetch workouts. Please try again.");
        } finally {
          setLoading(false);
        }
      };
    
    /**
     * Handles the search form submission and triggers the workout fetch.
     * 
     * @param {Event} e - The form submission event.
     * @function handleFindWorkout
     */
    const handleFindWorkout = (e) => {
        e.preventDefault();
        setSearched(true); // Mark that a search has been performed
        fetchWorkouts(); // Fetch workouts based on the current filters
    };
    useEffect(() => {
        console.log("✅ Updated Filtered Workouts:", filteredWorkouts);
      }, [filteredWorkouts]);
    return (
        <>
            {/* SubHeader component */}
            <SubHeader />
            <div className="content-container">
            <section className="content">
                <h1 className="main-title">
                    Achieve your <span className="goals">fitness goals!</span>
                </h1>
                <h1 className="secondary-title">
                    Find a workout and book today.
                    <img src={Arrow} alt="Arrow" className="arrow-img" />
                </h1>

                {/* Workout Search Form */}
                <div className="search">
                    <h4 className="search-heading">Book a workout</h4>
                    <form className="search-section" onSubmit={handleFindWorkout}>
                        <div className="search-options">
                            {/* Dropdown for selecting sport */}
                            <div className="dropdown">
                                <label htmlFor="sport">Type of Sport</label>
                                <select id="sport" className="custom-select" value={sport} onChange={(e) => setSport(e.target.value)}>
                                    <option value="all">All</option>
                                    <option value="YOGA">Yoga</option>
                                    <option value="PILATES">Pilates</option>
                                    <option value="CARDIO">Cardio</option>
                                    <option value="STRENGTH">Strength</option>
                                    <option value="WEIGHTS">Weights</option>
                                    <option value="FLEXIBILITY">Flexibility</option>
                                    <option value="CLIMBING">Climbing</option>
                                    <option value="REHABILITATION">Rehabilitation</option>
                                    <option value="CROSS_FIT">Cross Fit</option>
                                </select>
                            </div>

                            {/* Date Picker for selecting date */}
                            <div className="dropdown">
                                <label htmlFor="date">Date</label>
                                <DatePicker
                                    id="date"
                                    selected={selectedDate}
                                    onChange={(date) => setSelectedDate(date || new Date())}
                                    className="custom-date-picker"
                                    dateFormat="yyyy-MM-dd"
                                    minDate={new Date()}
                                />
                            </div>

                            {/* Dropdown for selecting time */}
                            <div className="dropdown">
                                <label htmlFor="time">Time</label>
                                <select id="time" className="custom-select" value={time} onChange={(e) => setTime(e.target.value)}>
                                    <option value="all">All</option>
                                    <option value="07:00">07:00 AM</option>
                                    <option value="08:00">08:00 AM</option>
                                    <option value="09:00">09:00 AM</option>
                                    <option value="10:00">10:00 AM</option>
                                    <option value="11:00">11:00 AM</option>
                                    <option value="12:00">12:00 PM</option>
                                    <option value="13:00">01:00 PM</option>
                                    <option value="14:00">02:00 PM</option>
                                    <option value="15:00">03:00 PM</option>
                                </select>
                            </div>

                            {/* Dropdown for selecting coach */}
                            <div className="dropdown">
                                <label htmlFor="coach">Coach</label>
                                <select id="coach" className="custom-select" value={coach} onChange={(e) => setCoach(e.target.value)}>
                                    <option value="all">All</option>
                                    <option value="Jane Smith">Jane Smith</option>
                                    <option value="John Cena">John Cena</option>
                                    <option value="Dwayne Johnson">Dwayne Johnson</option>
                                </select>
                            </div>
                        </div>
    
                        {/* Search Button */}
                        <button type="submit" className="work-search">
                            Find Workout
                        </button>
                    </form>
                </div>

                {/* No workouts available message */}
                {!loading && searched && filteredWorkouts.length === 0 && (
                    <div className="message">
                        <div className="illustration">
                            <img src={illustration} alt="illustration" />
                        </div>
                        <div className="text-message">
                            <h3 className="title">No workouts available</h3>
                            <p className="subtitle">It looks like there are no available slots. Please try refining your search.</p>
                        </div>
                    </div>
                )}
            </section>
            </div>
            {/* Pass filtered workouts to Available component */}
            <Available workouts={filteredWorkouts} />
        </>
    );
}

export default Content;
