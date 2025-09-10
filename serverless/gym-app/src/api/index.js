import axios from 'axios'
import request from '../utils/axios';

const baseUrl = 'https://backend-fitness-app-run6team3-sb-dev.development.krci-dev.cloudmentor.academy';
const coachData = 'https://backend-fitness-app-run6team3-sb-dev.development.krci-dev.cloudmentor.academy';
//  const availableSlots = 'https://f56mqsv2hd.execute-api.eu-west-3.amazonaws.com/dev';
 const availableSlots ='https://backend-fitness-app-run6team3-sb-dev.development.krci-dev.cloudmentor.academy';
const feedbakcsData = 'https://backend-fitness-app-run6team3-sb-dev.development.krci-dev.cloudmentor.academy';
const availableWorkouts = 'https://backend-fitness-app-run6team3-sb-dev.development.krci-dev.cloudmentor.academy/workouts/available';
// const availableCoaches = 'https://f56mqsv2hd.execute-api.eu-west-3.amazonaws.com/dev/coaches';
const availableCoaches = 'https://backend-fitness-app-run6team3-sb-dev.development.krci-dev.cloudmentor.academy/coaches';
// const availableWorkouts = 'https://f56mqsv2hd.execute-api.eu-west-3.amazonaws.com/dev/workouts/available';
const confirmBookWorkout = 'https://backend-fitness-app-run6team3-sb-dev.development.krci-dev.cloudmentor.academy/workouts';
// const confirmBookWorkout = 'https://f56mqsv2hd.execute-api.eu-west-3.amazonaws.com/dev/workouts';



//availableWorkouts
export async function getAvailableWorkouts(sport="all", date="all" , time="all", coach="all") {
  const queryParams = new URLSearchParams();
  if (sport !== "all") queryParams.append("sport", sport);
  if (time !== "all") queryParams.append("time", time);
  if (coach !== "all") queryParams.append("coach", coach);

  queryParams.append("date", date);

  const finalURL = `${availableWorkouts}?${queryParams.toString()}`;

  console.log("Final URL:", finalURL);  // Log the final URL being used for the request

  try {
    const response = await axios.get(finalURL);
    console.log("API Response Data:", response.data);  // Log the response data

    return response.data; // Return the response data
  } catch (error) {
    console.error("Error fetching available workouts:", error);
    throw error; // Throw the error for handling in the calling function
  }
}

//availableCoaches
export async function  fetchCoaches () {
      const response = await axios.get(availableCoaches);
      return response.data;
};


//bookModal
export async function bookModal(bookingData){
  const response = await axios.post(confirmBookWorkout,
    bookingData,
    {
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${localStorage.getItem("access_token")}`,
      },
    });
  return response.data;
}

//coachDetails
export async function getCoachDetails(coachId){
  const response = await axios.get(`${coachData}/coaches/${coachId}`);
  return response.data;
}

//availableSlots
export async function getAvailableSlots(coachId, date){
  const formattedDate = date.toISOString().split("T")[0];
  const response = await axios.get(`${availableSlots}/coaches/${coachId}/available-slots/${formattedDate}`);
  return response.data;
}

//feedbacks 
export const getCoachFeedbacks = async (coachId, page, size, sort) => {
  const response = await axios.get(`${feedbakcsData}/coaches/${coachId}/feedbacks`, {
    params: {
      page,
      size,
      sort
    }
  });
  return response.data;
};

//login
export async function login(data) {
	const res = await request({
		url: '/auth/sign-in',
		method: 'post',
		data,
	});

	return res;
}

// SignUp function
export async function signup(data) {
	const res = await request({
		url: '/auth/sign-up',
		method: 'post',
		data,
	});

	return res;
}


//Booking new workout function

export async function booking(data) {
	const res = await request({
		url: '/workouts',
		method: 'post',
		data,
	});

	return res;
}

// Getting all workouts

export async function getUserWorkouts(params) {
	const res = await request({
		url: '/workouts/booked',
		method: 'get',
		params,
	});

	return res;
}

// Cancel workout

export async function cancelWorkout(workoutId) {
	const res = await request({
		url: `/workouts/${workoutId}`,
		method: 'delete',
	});

	return res;
}

// Leave feedback

export async function leaveFeedback(data) {
	const res = await request({
		url: '/feedbacks',
		method: 'post',
		data,
	});

	return res;
}
