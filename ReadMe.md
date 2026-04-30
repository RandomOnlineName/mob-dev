When testing in an emulator you must enable microhone passthrough.
In android studio this means 
Extended controls(3 dots next to the emulator screen) -> microphone -> enable microphone host access

go to [onlinepianist.com](https://www.onlinepianist.com/virtual-piano) on another device and play the notes directly into the microphone that the emulator is accessing. Even though this app is targeted at guitar players, the note detection algorithm is the same for all stringed instruments (which pianos kind of are).

If you are testing with an actaul device then either plug a digital interface (eg: [fender link io](https://uk.fender.com/products/fender-link-i-o?shpxid=061134f6-297d-4628-9490-e63050821b21&t-p-c=GB&_s=_s-c-u&t-p-r=)) or play the instrument directly into the microphone in an environment with very little contant background noise (talking, loud fan, etc)

It is quite important that you reed the information card button in the home screen

THE ALGORITHM PICKS UP SPEACH NOTES (since they are musical notes after all). IF YOU ARE USING A MICROPHONE, THIS WILL CAUSE INTERFERENCE

THE ALGORITHM DOES NOT DO WELL WHEN MULTIPLE NOTES ARE PLAYED