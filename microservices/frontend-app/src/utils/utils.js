export const formatDisplayDate = (dateString) => {
    const date = new Date(dateString);
    return date.toLocaleDateString("en-GB", {
        day: "numeric",
        month: "long",
    });
};



export function convertTo12HourFormatWithoutAMPM(time) {
    console.log("🔍 Received time:", `"${time}"`, "| Type:", typeof time);

    if (!time || typeof time !== "string") {
        console.error("❌ Invalid time format:", time);
        return "Invalid Time";
    }

    time = time.trim();

    // Extract the start time and AM/PM part
    const [startTime, period] = time.split(" "); // Splits "10:30-11:30 AM" → ["10:30-11:30", "AM"]

    if (!startTime.includes(":")) {
        console.error("⚠️ Unexpected startTime format:", startTime);
        return "Invalid Time";
    }

    let [hours, minutes] = startTime.split("-")[0].split(":"); // Extract "10:30" from "10:30-11:30 AM"
    hours = parseInt(hours, 10); // Convert hours to a number

    console.log("🕒 Extracted Hours & Minutes:", hours, minutes, "| Period:", period);

    // Convert to 12-hour format
    const hours12 = hours % 12 || 12; // Convert 0 to 12 for 12-hour format

    // Return formatted time with AM/PM
    return `${hours12}:${minutes} ${period}`;
}


export function convertDateToISO(dateString) {
    // Create a new Date object from the input string
    const date = new Date(dateString);

    // Extract year, month, and day, ensuring proper formatting
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0'); // getMonth() is zero-indexed, so add 1
    const day = String(date.getDate()).padStart(2, '0'); // pad single digit days with leading zero

    // Return the formatted date as "YYYY-MM-DD"
    return `${year}-${month}-${day}`;
}



export function fixedTimeSlot(time) {
    const dates = time.split(":");
    const hour = dates[0]
    const minute = dates[1]
    return String(hour).padStart(2, '0') + ":" + minute; 
}