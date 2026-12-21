# PUBRoom – Study Room Reservation App

## 1. Project Overview

PUBRoom is an Android-based application designed to help students reserve study rooms more easily and efficiently.

The application provides a centralized platform where students can explore available study rooms, submit reservations, manage their bookings, and view reservation information.

## 2. Main Features

### User Authentication
- User registration and login.
- Firebase Authentication integration.
- User profile information.
- Secure user account access.

### Room Management
- View available study rooms.
- Browse room information and details.
- View room capacity and location.

### Room Reservation
- Submit a study room reservation.
- Select booking date and time.
- Specify reservation purpose and number of participants.
- Validate reservation information before submission.
- Prevent overlapping reservations for the same room, date, and time.
- Confirm booking information before submitting a reservation.

### My Bookings
- View upcoming and ongoing reservations.
- View reservation details.
- Cancel upcoming reservations.
- Automatically determine reservation status based on booking date and time.

### Dashboard
- View booking summaries.
- Access room listings.
- Navigate to personal reservations.

### Profile Management
- View personal account information.
- Display registered user name and email.
- Log out from the application.

## 3. Technologies Used

| Technology | Purpose |
|---|---|
| Java | Android application development |
| Android Studio | Development environment |
| Firebase Authentication | User authentication |
| Firebase Realtime Database | Data storage |
| Gradle | Build and dependency management |
| XML | User interface layouts |
| Git | Version control |
| GitHub | Source code hosting and collaboration |

## 4. Application Structure

```text
PUBRoom-Mobile-App/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   ├── Adapter/
│   │       │   └── com/example/pubroom/
│   │       │       ├── model/
│   │       │       └── ui/
│   │       └── res/
│   │           └── layout/
│   └── build.gradle.kts
├── gradle/
├── build.gradle.kts
└── README.md
```

## 5. Installation and Setup

### Prerequisites

Before running the application, make sure you have:

- Android Studio installed.
- Java Development Kit (JDK) compatible with the project.
- Git installed.
- An Android device or emulator.
- A Firebase project.

### Clone the Repository

Clone the project using the following command:

```bash
git clone https://github.com/cyachlys/PUBRoom-Mobile-App.git
```

Open the cloned project folder in Android Studio.

### Firebase Configuration

PUBRoom uses Firebase services for authentication and database management.

Follow these steps to configure Firebase:

1. Create or access a Firebase project.
2. Register the Android application in Firebase using the correct application ID.
3. Enable Firebase Authentication and configure the required sign-in method.
4. Set up Firebase Realtime Database.
5. Download the `google-services.json` configuration file.
6. Place the configuration file inside the `app/` directory.

**Important:** Do not commit Firebase configuration files or other sensitive credentials to a public repository without reviewing the security implications. Configure appropriate Firebase security rules to protect user and reservation data.

### Run the Application

1. Open the project in Android Studio.
2. Allow Gradle to sync successfully.
3. Connect an Android device or start an emulator.
4. Select the `app` run configuration.
5. Click the **Run** button.
6. Wait for the application to install and launch.

## 6. Database

PUBRoom uses Firebase Realtime Database to store and manage application data.

The main data categories include:

### Users
Stores registered user information, including:
- User ID
- Name
- Email

### Rooms
Stores study room information, including:
- Room ID
- Room name
- Room location
- Room capacity

### Reservations
Stores booking information, including:
- Reservation ID
- User ID
- Full name
- Student ID
- Student ID image
- Batch
- Room name
- Location
- Booking date
- Start time
- End time
- Reservation purpose
- Number of participants
- Reservation status

## 7. Reservation Status

The application uses the following reservation statuses:

| Status | Description |
|---|---|
| Upcoming | Reservation has not started yet. |
| Ongoing | Reservation is currently in progress. |
| Completed | Reservation time has passed. |
| Cancelled | Reservation was cancelled by the user. |

## 8. Reservation Validation

PUBRoom includes reservation validation to help prevent booking conflicts.

Before a reservation is saved, the application checks:
- Required booking information.
- Selected room and location.
- Booking date and time.
- Participant capacity.
- Existing reservations for the same room, location, and date.
- Overlapping reservation time.

This validation helps prevent multiple reservations for the same room during overlapping time periods.

## 9. User Workflow

The general application workflow is:

1. User registers or logs into the application.
2. User accesses the dashboard.
3. User browses available study rooms.
4. User selects a room.
5. User fills in the reservation form.
6. User confirms the booking information.
7. The application checks room availability.
8. If the room is available, the reservation is saved.
9. User can view the reservation in My Bookings.
10. User can view reservation details or cancel an upcoming reservation.

## 10. Project Information

| Information | Details |
|---|---|
| Project Name | PUBRoom |
| Platform | Android |
| Application Type | Study Room Reservation App |
| Programming Language | Java |
| Database | Firebase Realtime Database |
| Authentication | Firebase Authentication |
| Development Environment | Android Studio |
| Repository | GitHub |

---

**PUBRoom – Making study room reservations easier and more organized.**
