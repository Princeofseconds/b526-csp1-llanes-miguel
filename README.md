# Recording Studio Console App

A Java console application for managing a small recording studio music catalog. It supports role-based access for `ADMIN` and `USER` accounts, full catalog maintenance, soft-delete archiving, search, and personal playlist management.

## Instructor Test Credentials

Import `schema.sql` first, then use these ready-made accounts to test both roles:

| Role | Username | Password |
|---|---|---|
| ADMIN | `admin` | `admin123` |
| USER | `user` | `user123` |

The passwords are stored in the database as BCrypt hashes. Use the plain-text passwords above only when logging in.

## Overview

The application uses a layered console architecture:

```text
Console View -> Service -> Repository -> MySQL Database
```

- **ADMIN** accounts manage the full music catalog, users, playlists, and playlist songs.
- **USER** accounts can browse the catalog and manage only their own playlists.
- Passwords are stored as BCrypt hashes, never as plain text.
- Records use soft delete through `is_archived`, so archived rows can be restored later.

## Features

### Authentication and RBAC

- Login with BCrypt password verification
- `ADMIN` and `USER` accounts both sign in with username and password; the account role decides which dashboard opens
- Public registration for normal `USER` accounts
- Registration rejects existing usernames and emails, including archived accounts
- Role-based dashboards for `ADMIN` and `USER`
- Logout returns safely to the authentication menu
- The application exits only from the authentication menu's Exit option

### Admin use cases

An admin can:

- Create, view, update, search, archive, restore, and permanently delete artists
- Create, view, update, search, archive, restore, and permanently delete albums
- Create, view, update, search, archive, restore, and permanently delete songs
- Create, view, update, search, archive, restore, and permanently delete users
- Create, view, update, search, archive, restore, and permanently delete playlists
- View playlist contents
- Add songs to playlists
- Remove songs from playlists

### User use cases

A normal user can:

- Browse active artists, albums, and songs
- Search the catalog by keyword
- Create personal playlists
- Rename personal playlists
- Search personal playlists
- Add catalog songs to personal playlists
- Remove songs from personal playlists
- Archive, restore, and permanently delete personal playlists

A normal user cannot open admin management menus or modify another user's playlist.

## Sample Usage

```text
=== RECORDING STUDIO ===
1. Login
2. Register
0. Exit
```

After logging in as an admin:

```text
=== ADMIN DASHBOARD ===
1. Song Management
2. Artist Management
3. Album Management
4. Playlist Management
5. Users Management
0. Logout
```

After logging in as a normal user:

```text
=== USER DASHBOARD ===
1. Browse Catalog
2. My Playlists
0. Logout
```

## Tech Stack

- Java 17
- JDBC
- MySQL/MariaDB
- Maven
- MySQL Connector/J 8.4.0
- jBCrypt 0.4
- XAMPP for the local database server

## Architecture

### Layer wiring

`App.java` constructs the application in this order:

```text
DbConnection
  -> Repositories
  -> Services
  -> CLI Views
  -> App menu router
```

### Responsibility of each layer

- `model` — simple Java objects representing database rows
- `repository` — SQL and JDBC access using `PreparedStatement`
- `service` — validation, password hashing, ownership checks, and business rules
- `cliview` — console menus, prompts, tables, and user feedback
- `config` — database connection settings
- `App.java` — object wiring, authentication menu, and role-based routing

## Project Structure

```text
src/main/java/com/joysistvi/recordingapp/
├── App.java
├── cliview/
│   ├── AlbumView.java
│   ├── ArtistView.java
│   ├── AuthView.java
│   ├── CatalogView.java
│   ├── ConsoleUI.java
│   ├── PlaylistView.java
│   ├── SongView.java
│   ├── UserPlaylistView.java
│   └── UserView.java
├── config/
│   └── DbConnection.java
├── model/
│   ├── Album.java
│   ├── Artist.java
│   ├── Playlist.java
│   ├── Song.java
│   └── User.java
├── repository/
│   ├── AlbumRepository.java
│   ├── AlbumRepositoryImpl.java
│   ├── ArtistRepository.java
│   ├── ArtistRepositoryImpl.java
│   ├── PlaylistRepository.java
│   ├── PlaylistRepositoryImpl.java
│   ├── SongRepository.java
│   ├── SongRepositoryImpl.java
│   ├── UserRepository.java
│   └── UserRepositoryImpl.java
└── service/
    ├── AlbumService.java
    ├── AlbumServiceImpl.java
    ├── ArtistService.java
    ├── ArtistServiceImpl.java
    ├── PlaylistService.java
    ├── PlaylistServiceImpl.java
    ├── SongService.java
    ├── SongServiceImpl.java
    ├── UserService.java
    └── UserServiceImpl.java
```

## Database Design

The database schema is stored in the repository root:

```text
schema.sql
```

Main tables:

- `artists`
- `albums`
- `songs`
- `users`
- `playlists`
- `playlist_songs`

Relationships:

```text
artists 1 ---- many albums
albums  1 ---- many songs
users   1 ---- many playlists
playlists many ---- many songs through playlist_songs
```

Important columns:

- `is_archived` supports soft delete and restore
- `users.password` stores a BCrypt hash
- `users.role` stores either `ADMIN` or `USER`
- `playlist_songs` uses a composite primary key `(playlist_id, song_id)` to prevent duplicate songs in the same playlist

## Getting Started

### Requirements

- JDK 17 or newer
- Maven
- XAMPP or another local MySQL/MariaDB server
- MySQL running on `localhost:3306`

### Database setup

1. Start Apache/MySQL in XAMPP. Only MySQL is required for this app.
2. Open phpMyAdmin.
3. Import or paste the contents of `schema.sql`.
4. Run the SQL script. It creates `studio_db`, the tables, foreign keys, sample catalog rows, and demo accounts.

### Demo accounts

| Role | Username | Password |
|---|---|---|
| ADMIN | `admin` | `admin123` |
| USER | `user` | `user123` |

These are local demo credentials only. New registered accounts are always created as `USER`.

### Database connection

The default connection settings are in:

```text
src/main/java/com/joysistvi/recordingapp/config/DbConnection.java
```

Default values:

```text
Database: studio_db
Username: root
Password: empty
Port: 3306
```

Adjust them only if your local MySQL setup uses different credentials.

## Running the App

### In IntelliJ IDEA

1. Open the project folder.
2. Let Maven load `pom.xml`.
3. Open `App.java`.
4. Run the `main` method.

### In a terminal on macOS/Linux

```bash
mvn clean compile
mvn dependency:build-classpath -Dmdep.outputFile=target/classpath.txt
java -cp "target/classes:$(cat target/classpath.txt)" com.joysistvi.recordingapp.App
```

On Windows, use `;` instead of `:` in the Java classpath.

## Console UI/UX Notes

- Menus clear the screen during major transitions.
- Tables use fixed-width columns and truncate long values with `...`.
- Numeric prompts re-ask when letters, symbols, or blank values are entered.
- Create, update, archive, restore, delete, login, and logout actions print feedback messages.
- Archived rows are hidden from active lists but remain available for restoration.

## Design Decisions

### Soft delete instead of immediate deletion

Archive/restore uses `is_archived`. Permanent delete is still available where required, but archiving is safer during normal use.

### Owner-scoped playlists

The playlist service exposes owner-specific queries. The user playlist menu checks ownership before changing a playlist, preventing a normal user from modifying another user's playlist by guessing an ID.

### BCrypt password hashing

BCrypt automatically uses a random salt for each password hash. Two users with the same password will still have different hashes.

### PreparedStatement

SQL statements use `PreparedStatement` placeholders instead of concatenating user input directly into SQL. This reduces SQL injection risk and keeps JDBC code consistent.

### Layer separation

The console view does not run SQL directly. It calls services, and services call repositories. This makes the project easier to test and explain.

## Learning Path / 3-Day Plan

### Day 1 — Model, repository, and database

- Understand the tables and relationships
- Create model classes
- Implement repository CRUD methods
- Practice `PreparedStatement` and `ResultSet`

### Day 2 — Service validation and authentication

- Validate blank text and invalid IDs
- Hash passwords with BCrypt
- Verify login credentials
- Add role-based behavior

### Day 3 — CLI polish and final testing

- Build menus and tables
- Add screen clearing and consistent feedback
- Test archive/restore/search
- Test invalid input, empty lists, wrong IDs, login failure, logout, and exit

## Troubleshooting

### `Access denied` or database connection error

Check the username, password, port, and database name in `DbConnection.java`. Make sure MySQL is running.

### `Table 'studio_db.xxx' doesn't exist`

Import `schema.sql` first and confirm that `studio_db` was selected/created.

### Login always fails for the demo account

Re-import `schema.sql`. The password column must contain the BCrypt hash, not the plain text `admin123` or `user123`.

### Duplicate username or email

Usernames and emails are unique. Choose a different value or restore/update the existing account.

### Screen does not clear in an IDE console

Some IDE consoles do not fully interpret ANSI clear-screen escape sequences. The application still works normally; running it in a real terminal usually shows the clearing behavior correctly.

## Final Manual Test Checklist

- Login as admin
- Open every admin management menu
- Create, update, search, archive, restore, and delete test records
- Logout and confirm the authentication menu appears again
- Login as a normal user
- Browse and search the catalog
- Create a playlist and add/remove a song
- Archive, restore, and delete the playlist
- Enter letters into numeric prompts
- Press Enter on blank inputs
- Try non-existent IDs
- Logout again and choose Exit only from the authentication menu

## Author

Miguel R. Llanes II
