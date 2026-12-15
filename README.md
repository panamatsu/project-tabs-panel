


# Panel: Project Tabs
https://github.com/user-attachments/assets/a3ab9466-79e9-4b0b-9863-5c2c88dc4f53

Moves the project tabs out of the window header into a **Projects** panel on the browser side. Its button sits in the bottom bar with the browser side's buttons.

The panel has two sections, each in its own box and with its own scrolling:

- **Open projects** (the top half): Bitwig's own project tabs, one under another, so they work as the header's tabs do: click one to switch to its project, close a project from its tab, see which project has the audio engine and which has unsaved changes. Drag something (a track, a clip, a file) over a tab and hold it there to switch to that project, then drop it there.
- **Recent projects** (the bottom half): **+ New** starts a new project, as the dashboard's New Project does; **Browse** opens the dashboard on its My Projects page. Below them, the recent projects, as the dashboard lists them: each with its icon, its name and an **Open** button.

The window header no longer shows the tab strip, so it stays one line high however many projects are open.

Requires Framework: Interface (panel-management-framework) 0.3.0-dev.8 or later (included in Patchbay). Built against Bitwig 6.1.4. Restart Bitwig after installing.
