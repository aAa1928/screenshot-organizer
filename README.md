# Screenshot Organizer

Useful screenshots often get buried in a cluttered folder. Screenshot Organizer is a desktop app that lets you import screenshots, give them tags such as `Lecture Notes`, and find them again by searching those tags.

## Start Here

Use the **final version** for everyday use. It includes duplicate prevention and bulk tagging. The separate MVP build is available below for grading.

1. Install Java 21 for your computer. On Windows, choose the Windows installer for your machine and reopen PowerShell after installing. [Download Java 21](https://adoptium.net/temurin/releases/?version=21)
2. Create a folder you can write to, such as **Screenshot Organizer** in **Documents**. Save the downloaded file there and keep its name as `screenshot-organizer-final.jar`. A JAR is a file that holds the app and its libraries. [Download the final app](https://github.com/aAa1928/screenshot-organizer/raw/b38c2bd71071afbc85677ac26927c1bfd475dbb8/releases/final/screenshot-organizer-final.jar)
3. Open a terminal in that folder. On Windows, open the folder in File Explorer, click the address bar at the top, type `powershell`, and press Enter. On macOS, open Terminal, type `cd` followed by a space, drag the folder from Finder into Terminal, and press Return. On Linux, use your file manager's **Open in Terminal** option if available.
4. Type `java -version` and press Enter. Check that the version starts with `21`, then run this command.

   ```sh
   java -jar screenshot-organizer-final.jar
   ```

The **Screenshot Organizer** window will open. The gallery is empty the first time you run it. Java is enough to run the downloaded app. Git and Maven are only needed for the source instructions below.

## Use the App

1. **Import screenshots.** Click **Import Screenshots**, find your PNG, JPG, or JPEG files, and select **Open**. You can select more than one file in the picker. The app copies the images to its own folder and leaves your originals where they are. Identical files are skipped even if they have different names. The import dialog names the existing copy. If two different images have the same name, the new copy gets a suffix such as `notes-2.png`.
2. **Browse and open images.** The gallery shows a small preview and filename for each screenshot. Select one and click **Open Screenshot**, press Enter with the gallery focused, or double-click the preview. The viewer shows the original size. Use the scrollbars if the image is larger than the window. Close the viewer to return to the gallery.
3. **Add, edit, or remove a tag.** Click a screenshot. In the **Tags** panel on the right, type a label in **New tag** and click **Add** or press Enter. To rename or remove a tag, select it in the panel, then click **Edit** or **Remove**. Tags can include spaces.
4. **Tag several screenshots at once.** Hold **Ctrl** on Windows or Linux (**Command** on macOS) and click each thumbnail you want. To select a range, click the first thumbnail, then hold **Shift** and click the last. Check the selection count in the **Tags** panel, enter a tag, and click **Add**. The app adds it wherever it is missing and reports how many screenshots changed. Choose one screenshot when editing or removing a tag.
5. **Find a screenshot.** Type part of a tag into **Search tags** at the top. For example, `lec` finds screenshots tagged `Lecture Notes`. Capitalization does not affect the results. Clear the field to see the whole gallery again.
6. **Close and reopen.** Tag changes save automatically. Close the main window to exit. Run the same command from the same folder to see your screenshots and tags again.

Duplicate prevention compares file contents. An edited or re-encoded image can still import as a separate file. Search uses the tags you add.

## Where Your Collection Is Saved

The app creates a `screenshots` folder in the folder you ran the command from. It contains the imported image copies and a file named `collection.json` that records their filenames and tags. To back up your collection, close the app and copy the entire `screenshots` folder. To use a backup in a new location, put the backup folder beside the JAR and launch from there.

## Troubleshooting

| What you see | What to do |
| --- | --- |
| The terminal cannot find `java`, or reports an older Java version | Install Java 21, close and reopen the terminal, then run `java -version` again. |
| `Unable to access jarfile` | Open the terminal from the folder that contains the JAR and check the filename. If your browser renamed the download, use the actual filename or rename it back. |
| No screenshots after reopening | Launch the app from the original folder. Check that it still contains your `screenshots` folder and clear **Search tags**. |
| An image fails to import or open | Check whether it opens in your usual image viewer and is a real PNG or JPEG. If the imported copy was moved, put it back in the app's `screenshots` folder. You can also import a working copy. |
| A tag change cannot be saved | Check that you can write to the `screenshots` folder and close any editor that has `collection.json` open. Retry the change. |
| **Saved Tags Unavailable** appears | Images can still be browsed. Close the app, keep a copy of the unreadable `collection.json`, and restore a working backup if you have one. Reopen the app to reload the tags. |

## Demo

[Watch the Screenshot Organizer demo video](https://drive.google.com/file/d/1-_AVAQ-2H3hZBOG2j_XwHzkvRazY1Q1m/view?usp=sharing)

Import two different screenshots and a renamed copy of one of them. The gallery should show two images and the import dialog should identify the duplicate. Select both images, add the tag `Lecture Notes`, and search for `lec`. Close and reopen the app from the same folder, then search again and open one of the results.

## MVP Submission

[Download the MVP JAR](https://github.com/aAa1928/screenshot-organizer/raw/refs/heads/main/releases/mvp/screenshot-organizer-mvp.jar) or [browse the exact MVP source at commit `da9f4cd`](https://github.com/aAa1928/screenshot-organizer/tree/da9f4cd99e8be4cdf8ad8829999b4843e6f7dbdf). Follow **Start Here** using a separate folder and run `java -jar screenshot-organizer-mvp.jar` in place of the final app command.

If you prefer to clone the repository to get the MVP JAR, install Git and run the following from the folder where you keep projects.

```sh
git clone https://github.com/aAa1928/screenshot-organizer.git screenshot-organizer-mvp
cd screenshot-organizer-mvp
java -jar releases/mvp/screenshot-organizer-mvp.jar
```

## Run from Source

You need Git, JDK 21, and Maven. In a terminal, go to the folder where you want to keep the project and run:

```sh
git clone https://github.com/aAa1928/screenshot-organizer.git
cd screenshot-organizer
mvn clean compile exec:java
```

If you already cloned the project, open a terminal in its root folder and run only the Maven command. To build and run the exact MVP source in a separate checkout, use:

```sh
git clone https://github.com/aAa1928/screenshot-organizer.git screenshot-organizer-mvp-source
cd screenshot-organizer-mvp-source
git checkout --detach da9f4cd99e8be4cdf8ad8829999b4843e6f7dbdf
mvn clean compile exec:java
```

## Project History

The MVP covers importing PNG and JPEG files, browsing and opening screenshots, managing and searching tags, and keeping the collection after a restart. The final version adds [duplicate prevention](https://github.com/aAa1928/screenshot-organizer/pull/1) and [bulk tagging](https://github.com/aAa1928/screenshot-organizer/pull/2). Each feature was developed on its own branch and merged through a pull request.

The app uses Java Swing for the interface, ImageIO for previews, and Gson to save local tags. Maven builds the source.

## Roadmap

- [x] Set up the repository, Maven project, and Gson dependency.
- [x] Create the Swing application window.
- [x] Implement screenshot import.
- [x] Display the gallery and open selected images.
- [x] Add tag management.
- [x] Save and reload the collection using JSON.
- [x] Implement tag search.
- [x] Handle errors and document usage.
- [x] Prevent duplicate screenshot imports.
- [x] Add bulk tagging.
- [ ] Recognize text inside screenshots so it can be searched.
- [ ] Organize screenshots into named collections.

## Design Documents

- [Eisenhower Matrix](docs/eisenhower-matrix.pdf)
- [System Diagram Source](docs/system-diagram.drawio)

![System diagram](docs/system-diagram.png)
