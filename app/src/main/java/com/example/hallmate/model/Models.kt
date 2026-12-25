package com.example.hallmate.model

data class Hall(val name: String, val city: String, val guests: Int, val price: String)
data class Booking(val id: String, val hall: String, val event: String, val date: String, val status: String)

// Sample data stored inside the app
val sampleHalls = listOf(
    Hall("Grand Celebration Hall", "Kathmandu", 500, "Rs. 50,000"),
    Hall("Royal Banquet Hall", "Lalitpur", 300, "Rs. 35,000"),
    Hall("Community Event Hall", "Bhaktapur", 150, "Rs. 20,000")
)
val sampleBookings = listOf(
    Booking("HM-00124", "Grand Celebration Hall", "Wedding", "18 Jan 2027", "Pending"),
    Booking("HM-00125", "Royal Banquet Hall", "Birthday", "25 Jan 2027", "Approved"),
    Booking("HM-00126", "Community Event Hall", "Family event", "02 Dec 2026", "Rejected")
)
