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
- Tag multiple screenshots at once.
- Detect duplicate screenshots during import.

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

Milestones 1 through 7 are complete. The app imports PNG and JPEG files, shows previews, opens screenshots at full size, and saves and searches tags.

## Run the Application

With JDK 21 and Maven installed, run this command from the project root:

```sh
mvn clean compile exec:java
```

The Screenshot Organizer window opens. Close it to end the Maven run.

Click **Import Screenshots** to select one or more PNG, JPG, or JPEG files. The app copies them into the `screenshots/` folder in the project. If a filename is already taken, the new copy gets a numbered suffix, such as `example-2.png`. The originals stay in place.

The gallery shows previews and the total saved count after each import and when you reopen the app. Select a preview and click **Open Screenshot**, press Enter, or double-click the preview. The viewer shows the image at its original size. Scroll to see any part that extends beyond the window.

Select a screenshot to see its tags. Type a tag in the **New tag** field and click **Add** or press Enter. Select an existing tag and click **Edit** to rename it or **Remove** to delete it. Tags can contain spaces, and duplicate tags on the same screenshot are treated as the same regardless of capitalization.

The app saves screenshot filenames and their tags in `screenshots/collection.json`. Changes save automatically. When you reopen the app, the gallery shows the images from `screenshots/`, including files imported before JSON saving was added. Select a screenshot to see its saved tags.

Type in **Search tags** to filter the gallery as you type. A screenshot matches when any of its tags contains the search text, regardless of capitalization. For example, `lec` finds `Lecture Notes`. Clear the field to show all screenshots again.
