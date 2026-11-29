# Screenshot Organizer

A Java desktop application that helps users organize and find saved screenshots through tags and a searchable gallery.

## Project Goal

Useful screenshots often get buried in cluttered folders. This project aims to make them easier to retrieve by letting users import screenshots, assign descriptive tags, and search their collection.

## MVP Scope

- Import PNG and JPG screenshots into a local collection.
- Browse image previews in a gallery and open selected screenshots.
- Add, edit, and remove tags.
- Search and filter screenshots by tags.
- Save images and metadata locally so the collection persists between sessions.

## Future Plans

- Recognize text inside screenshots to make their contents searchable.
- Organize screenshots into named collections.

## Duplicate Prevention

The current version skips an import if the file is identical to one already in the collection, even when the filenames differ. The import dialog names the existing copy. Images that have been edited or re-encoded can still import as separate files.

## Bulk Tagging

In the gallery, hold **Ctrl** and click thumbnails to select them individually, or hold **Shift** and click to select a range. Type a tag and click **Add** or press Enter. The app saves the tag on each selected screenshot that does not already have it. To edit or remove a tag, select one screenshot.

## Tech Stack

- **Language:** Java
- **Interface:** Java Swing
- **File selection:** JFileChooser
- **Image handling:** ImageIO and Java image-scaling utilities
- **File management:** java.nio.file
- **Metadata:** JSON using Gson
- **Build tool:** Maven
- **Version control:** Git and GitHub

The MVP uses local files and does not require an external API or internet connection.

## Design Documents

- [Eisenhower Matrix](docs/eisenhower-matrix.pdf)
- [System Diagram Source](docs/system-diagram.drawio)

![System diagram](docs/system-diagram.png)

## Build Milestones

1. Set up the repository, Maven project, and Gson dependency.
2. Create the Swing application window.
3. Implement screenshot import.
4. Display the gallery and open selected images.
5. Add tag management.
6. Save and reload the collection using JSON.
7. Implement tag search.
8. Handle errors and document usage.

## Project Status

All eight MVP milestones are complete. The app imports PNG and JPEG files, shows previews, opens screenshots at full size, and saves and searches tags.

## MVP Submission

### Run the packaged MVP

Install Java 21 and check it with `java -version`. With Git installed, open a terminal in the folder where you want to keep the project and run:

```sh
git clone https://github.com/aAa1928/screenshot-organizer.git screenshot-organizer-mvp
cd screenshot-organizer-mvp
java -jar releases/mvp/screenshot-organizer-mvp.jar
```

You can also [download the MVP JAR directly](releases/mvp/screenshot-organizer-mvp.jar?raw=true). Save it in its own folder, open a terminal in that folder, and run `java -jar screenshot-organizer-mvp.jar`. The JAR includes its dependencies and runs without Maven.

### Run the exact MVP source

[Browse the MVP source at commit `da9f4cd`](https://github.com/aAa1928/screenshot-organizer/tree/da9f4cd99e8be4cdf8ad8829999b4843e6f7dbdf). To build it locally, install Git, JDK 21, and Maven. Open a terminal in the folder where you want to keep a separate copy of the MVP source and run:

```sh
git clone https://github.com/aAa1928/screenshot-organizer.git screenshot-organizer-mvp-source
cd screenshot-organizer-mvp-source
git checkout --detach da9f4cd99e8be4cdf8ad8829999b4843e6f7dbdf
mvn clean compile exec:java
```

## Run the Current Version from Source

With Git, JDK 21, and Maven installed, run the following from the folder where you want to keep the project. If you already cloned the repository, open its root folder and run only the Maven command.

```sh
git clone https://github.com/aAa1928/screenshot-organizer.git
cd screenshot-organizer
mvn clean compile exec:java
```

## Use the Application

The Screenshot Organizer window opens. Close the window to exit.

Click **Import Screenshots** to select one or more PNG, JPG, or JPEG files. The app copies them into a `screenshots/` folder in the directory you ran the command from. If a filename is already taken, the new copy gets a numbered suffix, such as `example-2.png`. The originals stay in place.

The gallery shows previews and the total saved count after each import and when you reopen the app. Select a preview and click **Open Screenshot**, press Enter, or double-click the preview. The viewer shows the image at its original size. Scroll to see any part that extends beyond the window.

Select a screenshot to see its tags. Type a tag in the **New tag** field and click **Add** or press Enter. Select an existing tag and click **Edit** to rename it or **Remove** to delete it. Tags can contain spaces, and duplicate tags on the same screenshot are treated as the same regardless of capitalization.

The app saves screenshot filenames and their tags in `screenshots/collection.json`. Changes save automatically. When you reopen the app, the gallery shows the images from `screenshots/`, including files imported before JSON saving was added. Select a screenshot to see its saved tags.

Type in **Search tags** to filter the gallery as you type. A screenshot matches when any of its tags contains the search text, regardless of capitalization. For example, `lec` finds `Lecture Notes`. Clear the field to show all screenshots again.

## Quick MVP Check

Import a PNG or JPEG, select its preview, and add a tag such as `Lecture Notes`. Close and reopen the app from the same folder, then type `lec` in **Search tags**. The screenshot should appear. Select it to see its saved tag, then open it at full size.

## Troubleshooting

- **An image failed to import.** Check that the file opens in an image viewer and is a PNG or JPEG. Renaming an extension does not convert the image. If you selected several files, the import dialog lists the ones that failed.
- **A preview shows a warning icon or an image won't open.** Check the copy in `screenshots/`. If you moved it, restore it to that folder or import the original again. If the copy is unreadable, import a working copy.
- **Tags couldn't be saved.** Make sure the app can write to `screenshots/` and that another program isn't locking `collection.json`. Retry the tag change once the file is writable.
- **Saved tags are unavailable.** The app keeps an unreadable `screenshots/collection.json` in place. Close the app, keep a copy of that file, and restore a known-good backup if you have one. Reopen the app to load it again.
