**Mobile Development 2025/26 Portfolio**
# Requirements

Student ID: `c24029586`

Functional Requirements:
- The first page of the app must display the note that is currently playing to the user
- The user must be able to navigate to a routines page using a navigation bar
- The user must be able to navigate to a scores page using a navigation bar
- The routines page must contain a list of premade practice routines that the user can scroll through and see a description of
- If the user has completed a practice routines before then there best score should be next to the description
- The user must be able to start a practice routine from the routines page
- When the user starts a routine then the app must prompt them to play a note as part of the routine. Once the user plays the note, then the routine will move on to the next note
- When the user completes the full routine, then the app must display and store the average response time of the user and there score
- The scores page must display a list of routines alongside the latest scores of the user
- The user must be able to click on a routine on the score page and see a more in depth breakdown of there practice
- The user must be able to access all "behind the scenes" parameters for the note detection algorithm, in order to improve note detection on their device

Non-Functional Requirements:
- The routine description should be understandable to an intermediate level guitar player
- If the user denies microphone permissions then the app must show an error screen until the permissions are granted
- The routines should not be able to modify the data collected by the app to prevent cheating
- The app should function completely without any internet conection
- The note detection should be reliable, tunable and clearly show the user what note it think you are playing so the user knows if something is wrong
- The rate of notes being missed by the app under controlled conditions should be less than 10%
- The settings page should clearly describe the effect that each settings has on note detection
- The inbuilt practice routines should include random and sequencial varients of each routine
- The inbuilt practice routines should include longer and shorter varients of each routine
- The inbuilt practice routines should always have randomised root notes
- The inbuilt practice routines should include scale and chromatic
- The breakdown of the users practice should allow the user to easily track there performance over there attempts
- The ui should have minimal visual clutter and be very simple

<!-- 
Comments from SG

- I'd say that handling permissions refusal is more of a NFR? It's not exactly providing any functionality... if you didn't have an error screen, would the functionality of the app be the same? It might be less usable, but the functionality would, I'd say, be the same. So I reckon this is a NFR

- Good stuff describing the need to store the response times. Why do the response times get stored but the scores don't? (At least, that's my inference here, perhaps the scores are derived?) Remember, you need to imagine you've given these to a lazy third party who is going to implement exactly what you've asked for and nothing more. So if you don't specify storage of particular things, assume that they won't be.

- Are you handling errors with notes? How? Not quite clear to me from this set of reqs.

- Can a user modify any of the collected data (eg, delete routines) or is everything saved? I can understand either choice.

- Can you be more specific about detection reliability? You said there are limits here (ie, if you're so far away from a note it's closer to a different note). So how will you know if you've met your criterion of reliability here?

- Is there anything else you want to cover in terms of non-functional implementation. You've focused on musicology here, but what else does the app need to do to be 'nice' to use, if anything? (Think again of that lazy third party...)

-->