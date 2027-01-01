# Calasal

![Calasal](art/name.svg)

A game for Android: an old southern town by the sea, and those who live in it, people and brums.
A brum is a giant of brick and stone, put together in a workshop, with a mind of its own. Freedie
is one, and does the jobs nobody else can. The town and the game share a name.

What there is so far: the shore, with its beach, street, pier and headland; the first quarter up the
hill, an avenue, two streets and a lane of steps, every roof of it to be run on, ways through the
houses and lifts in them up to the ridge; a river with its weirs, a stone bridge over it, and the road up to
the terrace; the upper town, a broad boulevard with houses of five and six storeys, the town hall with the town's crest on its balcony, the concert hall,
the workshop where brums are put together, and a second bridge from there to the terrace;
and between them the middle of the town, a street by the town hall down to the river, a bridge for those on foot and a garden path up to the terrace; people who come out of doors and go in at doors; a helicopter that goes round over it all; cars that give way, and carry whoever
lands on the roof; Freedie on foot; a
water scooter by the pier's landing; and the first story whole, a puppy gone into the sea in a storm,
brought ashore and up to the vets' white house; and after it a ride home in the bed of the pickup
on duty, a green brum at the wheel, over the river and out of the storm, to a house of Freedie's own,
where the evening ends on a sofa and the game begins with the morning after; and then the first real
job, called in the morning with a living picture, the task, and, for who asks, the whole story: five
brums with a fault in the board on the brow, too hot to stop; the way to the workshop they broke out of, the
last of them breaking out as one comes; a run through the whole town, and a mallet that, thrown, knocks the board off;
and the pickup that draws up afterwards to take one home. What can be used shows a floating sign: a ladder, a
lift, a pickup that will take one along, a door, a sofa, a window, whoever is to be stopped.
The second story is a race for a folder of old drawings over the roofs of the boulevard. The third is glass for the
boulevard's lamps, broken by the storm: crates loaded at the workshop, a pickup driven by oneself, and the street
alight behind it; the pickup stays, in the garage of that house.
The fourth is the concert hall: its windows go out one by one, the rows sit full in the dark, and with a light on
one's brow one finds the board of fuses, puts its wires together and throws the switch. The chair in the last row
bears a ton; a pianist lifts her hands, and one wakes in it in the morning, the hall empty and the sun in at the doors.

- Java and OpenGL ES 3 on the platform alone: no engine, no libraries, no picture files but the
  icon's. Every surface, plant, house, cloud, wave and hair is made by code when the app starts.
- The ground, and what is solid of every house, is there from the start; a house is put up whole as one
  comes near, away from the drawing, and until then stands as a few plain faces, each window where it will be.
- The town grows by pieces: a piece is a few lines, how far from them one may go, and a seed (`Ways.java`); houses,
  halls, lamps, walls and people follow from that, and the pieces before it stay as they were.
- One finger does it. On foot: held, a run; moved aside, a turn by just as much; let go, a stop;
  flicked up, or a second finger's tap, a jump, and again in the air for higher, and again to beat
  the arms; flicked down, a slide. Ladders are taken by running at
  them, by a moment at their foot, by the sign over it, or out of the air, and climbed without the finger;
  a flick up leaps off, a flick down lets go. On the water: held,
  gas; aside, steer; pulled down, brake, then back.
- At the wheel of one's own pickup (`Truck.java`) the finger does as on the water. It keeps to the right by itself, will not
  run into people, and is set back on the road if it gets nowhere. Lamps run into lean, fall and go out (`Lamps.java`);
  Freedie sets them up again, or the town does by the next hour. A button changes from the cab to behind it.
- Buttons, from the right: all stands still; the compass, which, touched, tells the place in meters
  (X to the east, Z to the north, H up; the sea is to the south); and, close to the water scooter or
  on it, on or off. The first opens the room behind the brow, where a slate has the rest: go on,
  about the job, skip it, the hour, the sound, the picture's quality, the language. The phone's
  back does the same.
- The first story teaches: one thing at a time, a line, a hand that shows it, a light on the button or the sign meant; the
  next comes when this one has been done (`Coach.java`). While the game gets ready, a lighthouse goes round by night and shows its name
  letter by letter; when all is ready the beam comes about, and the game comes out of its light.
- Rain wets the streets, and they dry by and by: stone goes dark, puddles stand where it is level and show the houses, the lamps and
  Freedie, found in the picture before this one, so nothing is drawn twice. The slate can turn that off.
- It is watched: hearts rise up the right side for a thing well done, and are counted at its foot.
- The house has a plate by its door, a garage with places drawn for what is to come (`Garage.java`), and on the table a book that gets a page for every story done (`Book.java`).
- Signs speak by colour: gold is that way, green is to be touched, dark red burns.
- The sign over a goal, touched, tells the job once more. At the left, frames a second, and how
  large the picture is drawn, in hundredths of the screen; it shrinks by itself when frames are late, and if that is not enough, the pace
  is an even thirty. When the phone runs hot, so does Freedie: the seams glow, there is steam, and it is a walk until
  it has cooled, soonest in water; a touch on the line that tells of it, and the run goes on.
- A journal is kept of what happens, with time and place (`Journal.java`); the slate's last line hands it on as a file, and so
  does the screen that tells of a fault.
- The words are in `assets/lang`, a file a language, chosen by the phone's list of languages, or on the slate.

## Building

`ANDROID_JAR`, `KEYSTORE`, `KEY_ALIAS`, `KS_PASS` set, run `./build.sh`; the APK is `out/calasal.apk`.

## The stand

`stand/run.sh <scene> <folder> [width height]` plays a scene on a computer with the phone's own
renderer and saves frames (`stand/shim` stands in for the platform's graphics class).
`stand/Bot.java` rides at random and reports any way out of the world; `stand/Play.java` plays the
prologue through by itself; `stand/Rungs.java` tries every ladder every way; `stand/Halls.java` runs through every house that has a way
through and rides every lift; `stand/Folks.java` watches whether everyone gets home; `stand/Drive.java` watches the traffic; the scene commands `row` and `folk` line cars and townsfolk up to be looked at; `stand/Ride.java` takes the way home, watched, skipped and walked; `stand/Clumsy.java` fetches the puppy with a thumb that never brakes; `stand/Chases.java` lives through the runaways, from the call to the way home, watched, skipped and walked; `stand/Fares.java` goes up in every lift and along with the pickups by their signs; `stand/Housed.java` plays the first evening into the morning and wanders the house; `stand/Even.java` tries the pace on a make-believe hot phone; `stand/Hot.java` times the cooling; `stand/Levels.java` jumps from every story to every other by the slate's list; `stand/Tired.java` never goes to bed and finds its way by the signs alone; `stand/Recitals.java` lives through the fourth, a finger on every piece of the board, and is skipped out of it at every moment; `stand/Drives.java` drives the third story with care and without, and runs down lamps; `stand/Roam.java` roams the town on foot and watches the camera; `stand/Feel.java` measures what the hand gets, `stand/Halt.java` how
the body comes from a run to standing, and any pose that jumps.

Zero-Clause BSD License, see `LICENSE`.
