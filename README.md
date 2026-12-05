# Reely

Reely is an Android application that helps users plan short-form
video content, such as Instagram Reels, TikTok videos, and
YouTube Shorts.

Users choose a category, enter a topic, and select a style.
Reely then creates a filming guide, caption, and suggested
hashtags using predefined local templates. Plans can be saved on
the device, and a Filming Assistant uses the accelerometer to
check phone movement before filming.

## Current Status: Milestone 3

Reely's screens are now built with Kotlin and Jetpack Compose.
Saved plans are stored in a local Room database and remain after
the app is closed and reopened. Milestones 1 and 2 were built
with Java Activities and XML layouts, and the full history is
available in this repository's commit history.

| Milestone 3 requirement | How Reely meets it |
|---|---|
| Persistent local storage | Room (SQLite) database for saved plans |
| At least 3 Activities sharing data | Five Activities sharing data with Intent extras and the database |
| At least one sensor | Accelerometer in the Filming Assistant |
| Optimisation for a mobile environment | See "Mobile optimisation" below |
| Version control | Git and GitHub, with a `compose-migration` branch and pull requests |

Design documentation:
`docs/Reely_Milestone3_Design_Documentation.docx`

## Features

- Five categories: Gym, Food, Gaming, Study, and General
- Topic input with validation
- Five styles: Motivational, Funny, Informative, Aesthetic,
  and Storytime
- Suggested filming guide with an opening, main clips,
  ending, and presentation tip
- Template-based captions
- Category-based hashtag suggestions
- Return to the Planner to edit the topic or style
- Share the full plan through Android's sharing interface
- Save plans to local storage and view them later
- Delete saved plans, with a confirmation prompt
- Filming Assistant that checks phone movement with the accelerometer

## Screens

1. MainActivity: choose a content category, or open saved plans.
2. PlannerActivity: enter a topic and select a style.
3. ResultActivity: view, save and share the generated plan.
4. SavedPlansActivity: view and delete saved plans, or open the
   Filming Assistant for a saved plan.
5. FilmingAssistantActivity: check phone movement before filming.

## Technologies

- Kotlin and Jetpack Compose (Material 3) for all screens
- Room database for persistent local storage, with KSP
- Android SensorManager for the accelerometer
- Gradle with Kotlin DSL for build configuration
- Android Studio, Git and GitHub

## Android Concepts Demonstrated

- Explicit intents for navigation between Activities
- Intent extras to pass category, topic, and style
- An implicit ACTION_SEND intent for sharing text
- Compose state and event handling for buttons and text input
- A dropdown menu for selecting a style
- Empty-topic validation
- Persistent storage with Room (entity, DAO and database)
- Background threads for database operations
- A hardware sensor (accelerometer) with a lifecycle-aware listener

## Running the Project

1. Open the project root folder in Android Studio.
2. Allow Gradle to sync.
3. Install any required SDK components if prompted.
4. Select an emulator or connected Android device.
5. Run the app module.

The app needs no permissions and no internet connection.

## Current Limitations

- Content generation uses local templates, not AI.
- Hashtags are predefined suggestions, not live trends.
- The app does not record, edit, or upload videos.
- Saved plans are stored only on the device, with no cloud backup.
- Saved plans cannot be edited after saving. They can only be deleted.
- Movement thresholds have not been validated on a physical phone.

## Milestone 1

Implemented with Java Activities and XML layouts.

This prototype demonstrates three functional layouts,
user interaction, explicit intents, and an implicit intent.

## Milestone 2: Filming Assistant

Implemented with Java Activities and XML layouts.

Reely now includes a Filming Assistant that helps users check
phone movement before filming their planned reel.

The assistant is opened from the Result screen using the
Prepare to Film button. The reel topic is passed to the
assistant using an explicit intent with an extra.

### Sensor functionality

The assistant reads the device's accelerometer using Android's
SensorManager and SensorEventListener.

Accelerometer readings include gravity. The app uses a low-pass
filter to estimate gravity, subtracts that estimate, calculates
the movement magnitude, and smooths the result.

The processed value dynamically updates:

- A movement indicator bar
- A movement status
- Practical filming advice

Raw X, Y and Z readings are also displayed.

The sensor listener is registered when the Activity resumes and
unregistered when it pauses. The app checks whether an
accelerometer is available and displays a fallback message if not.

The movement value is compared with two prototype thresholds:

| Smoothed movement | Status |
|---|---|
| Below 0.35 m/s² | Low movement detected |
| 0.35 to 1.20 m/s² | Hold steady |
| 1.20 m/s² or above | Movement detected |

### Testing

The feature was tested using the Android emulator's
Extended Controls > Virtual sensors > Device Pose controls.

Manual checks passed for:

- Movement feedback changing when the simulated phone moves
- The movement estimate settling when movement stops
- Returning to the existing reel plan
- Reopening the assistant and restarting sensor readings

### Limitations

The movement thresholds are prototype values and have not been
validated on a physical phone.

The assistant is a simple movement aid, not video stabilisation.
Low detected movement does not guarantee a sharp, correctly
framed, or well-lit video.

## Milestone 3: Persistent Storage and Jetpack Compose

### Persistent local storage

Reel plans can be saved from the Result screen. They are stored
in a local Room database (SQLite) and listed on the Saved Plans
screen, newest first. Saved plans remain after the app is fully
closed and reopened. Database work runs on a background thread
so the screen stays responsive. Plans can be deleted after a
confirmation prompt.

### Kotlin and Jetpack Compose migration

All screens were converted from Java and XML to Kotlin and
Jetpack Compose. The migration was done on a separate
compose-migration branch, one screen at a time, and merged into
master with pull requests. The existing features, intents,
extras and sensor logic were kept the same. The five Activities
still share data using Intent extras.

### Mobile optimisation

- Screens use edge-to-edge layout with system bar padding.
- Content scrolls on small screens.
- Sensor updates are limited to about ten per second.
- The accelerometer listener is unregistered when the screen is
  paused, so the sensor is not used in the background.
- Typed text and the selected style survive screen rotation on
  the Planner screen.

### Sensor use

The accelerometer is used in the Filming Assistant, as described
in Milestone 2. The sensor logic is unchanged by the Compose
migration. The processed values now drive Compose state, which
updates the status, progress bar, advice and raw readings.

### Testing

- Saved plans persist after fully closing and reopening the app.
- Saving and deleting plans updates the Saved Plans list.
- Each screen was checked after its Compose conversion.
- Physical-device testing: not yet tested.