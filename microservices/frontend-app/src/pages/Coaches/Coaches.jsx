/**
 * Coaches Component
 *
 * This component is responsible for displaying a list of coaches retrieved from a remote API.
 * It presents each coach in a card format including their image, name, summary, rating,
 * motivation pitch, and a “Book Workout” button that allows the user to navigate to the 
 * coach's detailed workout booking page.
 *
 * Key Features:
 * - Fetches coaches from an API upon mounting the component.
 * - Displays loading and error states gracefully.
 * - Renders a responsive grid of coach cards with relevant data.
 * - Enables user navigation to individual coach details using React Router.
 *
 * Styling: See related styles in `coaches.scss`.
 */

import { useNavigate } from "react-router-dom"; // Used for programmatic navigation
import React, { useEffect, useState } from "react"; // React hooks
import { fetchCoaches } from "../../api";
import "./coaches.scss"; // SCSS styles for the component
import starIcon from "/assets/star.svg"; // Icon used for coach rating display


function Coaches() {
    const navigate = useNavigate(); // React Router navigation function

    // State to hold fetched coach data
    const [coachesData, setCoachesData] = useState([]); 

    // Loading state to show spinner or loading message (if desired)
    const [loading, setLoading] = useState(true);

    // Error state to handle and display fetch-related issues
    const [error, setError] = useState(null);

    /**
     * useEffect hook to fetch coach data on component mount.
     */
    useEffect(() => {
        const getCoaches = async () => {
            try {
                const data = await fetchCoaches();

                console.log("API Response:", data);

                // Ensure the response is an array before updating state
                if (Array.isArray(data)) {
                    console.log("Setting coaches data:", data);
                    setCoachesData(data);
                } else {
                    console.warn("Unexpected API response format:", data);
                    setCoachesData([]); // fallback to empty array
                }
            } catch (err) {
                console.error("Error fetching coaches:", err);
                setError("Failed to load coaches"); // Set error state
            } finally {
                setLoading(false); // Hide loading regardless of outcome
            }
        };

        getCoaches();
    }, []); // Dependency array ensures this runs only once on mount

    /**
     * Navigate to the detailed coach workout page using the coach's ID.
     * 
     * @param {string} coachId - The ID of the coach to book with.
     */
    const handleBookWorkout = (coachId) => {
        navigate(`/coaches/${coachId}`);
    };

    return (
        <>
            <div className="coaches">
                <div className="row">
                    {/* Render each coach card */}
                    {coachesData.map((coach, index) => {
                        console.log(`Rendering Coach ${index + 1}:`, coach);

                        return (
                            <div className="card" key={coach.coachId || index}>
                                {/* Coach avatar */}
                                <img
                                    src={coach.imageUrl || "/default-avatar.jpg"} // Fallback avatar
                                    alt={coach.name}
                                    className="avatar"
                                />

                                {/* Main card content */}
                                <div className="content">
                                    <div className="content__header">
                                        {/* Left: Coach name and summary */}
                                        <div className="treiner__info">
                                            <h3 className="name">{coach.name}</h3>
                                            <p className="personal__achievements">{coach.summary}</p>
                                        </div>

                                        {/* Right: Coach rating */}
                                        <div className="trainer__grade">
                                            <p className="grade-number">
                                                {(coach.rating ?? 0).toFixed(1)} {/* Prevents undefined.toFixed() */}
                                            </p>
                                            <img src={starIcon} alt="star" className="star" />
                                        </div>
                                    </div>

                                    {/* Coach motivational pitch */}
                                    <div className="trainer__description">
                                        <p className="text">{coach.motivationPitch}</p>
                                    </div>

                                    {/* Book workout button */}
                                    <div className="book">
                                        <button
                                            type="button"
                                            className="workout__book"
                                            onClick={() => handleBookWorkout(coach.coachId)}
                                        >
                                            Book Workout
                                        </button>
                                    </div>
                                </div>
                            </div>
                        );
                    })}
                </div>
            </div>
        </>
    );
}

export default Coaches;
