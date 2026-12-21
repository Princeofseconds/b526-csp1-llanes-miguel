package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.model.Song;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PlaylistRepositoryImpl implements PlaylistRepository {

    private static final String PLAYLIST_SELECT =
            "SELECT playlists.id AS playlist_id, playlists.name AS playlist_name, playlists.user_id, " +
            "users.username, playlists.is_archived AS playlist_archived " +
            "FROM playlists " +
            "JOIN users ON playlists.user_id = users.id ";

    private final DbConnection dbConnection;

    public PlaylistRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public List<Playlist> findAllActive() {
        String query = PLAYLIST_SELECT +
                "WHERE playlists.is_archived = 0 ORDER BY playlists.id ASC";
        return readPlaylists(query);
    }

    @Override
    public List<Playlist> findAllArchived() {
        String query = PLAYLIST_SELECT +
                "WHERE playlists.is_archived = 1 ORDER BY playlists.id ASC";
        return readPlaylists(query);
    }

    @Override
    public List<Playlist> findAllActiveByUserId(int userId) {
        String query = PLAYLIST_SELECT +
                "WHERE playlists.is_archived = 0 AND playlists.user_id = ? ORDER BY playlists.id ASC";
        return readPlaylists(query, userId);
    }

    @Override
    public List<Playlist> findAllArchivedByUserId(int userId) {
        String query = PLAYLIST_SELECT +
                "WHERE playlists.is_archived = 1 AND playlists.user_id = ? ORDER BY playlists.id ASC";
        return readPlaylists(query, userId);
    }

    @Override
    public boolean save(Playlist playlist) {
        String query = "INSERT INTO playlists (name, user_id) VALUES (?, ?)";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setString(1, playlist.getName());
            prep.setInt(2, playlist.getUserId());
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (save playlist): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Playlist playlist) {
        String query = "UPDATE playlists SET name = ?, user_id = ? WHERE id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setString(1, playlist.getName());
            prep.setInt(2, playlist.getUserId());
            prep.setInt(3, playlist.getId());
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (update playlist): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {
        String query = "DELETE FROM playlists WHERE id = ?";
        return executeIdUpdate(query, id, "delete playlist");
    }

    @Override
    public boolean archiveById(int id) {
        String query = "UPDATE playlists SET is_archived = 1 WHERE id = ?";
        return executeIdUpdate(query, id, "archive playlist");
    }

    @Override
    public boolean restoreById(int id) {
        String query = "UPDATE playlists SET is_archived = 0 WHERE id = ?";
        return executeIdUpdate(query, id, "restore playlist");
    }

    @Override
    public List<Playlist> searchByName(String keyword) {
        String query = PLAYLIST_SELECT +
                "WHERE playlists.is_archived = 0 AND playlists.name LIKE ? ORDER BY playlists.id ASC";
        return readPlaylists(query, "%" + keyword + "%");
    }

    @Override
    public List<Playlist> searchByNameAndUserId(String keyword, int userId) {
        String query = PLAYLIST_SELECT +
                "WHERE playlists.is_archived = 0 AND playlists.user_id = ? AND playlists.name LIKE ? " +
                "ORDER BY playlists.id ASC";
        return readPlaylists(query, userId, "%" + keyword + "%");
    }

    @Override
    public Playlist findById(int id) {
        String query = PLAYLIST_SELECT +
                "WHERE playlists.id = ? AND playlists.is_archived = 0";
        List<Playlist> matches = readPlaylists(query, id);
        return matches.isEmpty() ? null : matches.get(0);
    }

    @Override
    public Playlist findByIdAndUserId(int id, int userId) {
        String query = PLAYLIST_SELECT +
                "WHERE playlists.id = ? AND playlists.user_id = ?";
        List<Playlist> matches = readPlaylists(query, id, userId);
        return matches.isEmpty() ? null : matches.get(0);
    }

    @Override
    public List<Song> findSongsByPlaylistId(int playlistId) {
        List<Song> songs = new ArrayList<>();
        String query = "SELECT songs.id, songs.title, songs.genre, songs.length, songs.album_id, " +
                "albums.name AS album_name, songs.is_archived " +
                "FROM playlist_songs " +
                "JOIN songs ON playlist_songs.song_id = songs.id " +
                "JOIN albums ON songs.album_id = albums.id " +
                "WHERE playlist_songs.playlist_id = ? AND songs.is_archived = 0 " +
                "ORDER BY songs.title ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, playlistId);
            try (ResultSet rs = prep.executeQuery()) {
                while (rs.next()) {
                    songs.add(mapSong(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (find playlist songs): " + e.getMessage());
        }
        return songs;
    }

    @Override
    public boolean addSongToPlaylist(int playlistId, int songId) {
        String query = "INSERT IGNORE INTO playlist_songs (playlist_id, song_id) VALUES (?, ?)";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, playlistId);
            prep.setInt(2, songId);
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (add song to playlist): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean removeSongFromPlaylist(int playlistId, int songId) {
        String query = "DELETE FROM playlist_songs WHERE playlist_id = ? AND song_id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, playlistId);
            prep.setInt(2, songId);
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (remove song from playlist): " + e.getMessage());
            return false;
        }
    }

    private List<Playlist> readPlaylists(String query, Object... parameters) {
        List<Playlist> playlists = new ArrayList<>();

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            for (int index = 0; index < parameters.length; index++) {
                Object parameter = parameters[index];
                if (parameter instanceof Integer number) {
                    prep.setInt(index + 1, number);
                } else {
                    prep.setString(index + 1, String.valueOf(parameter));
                }
            }

            try (ResultSet rs = prep.executeQuery()) {
                while (rs.next()) {
                    playlists.add(mapPlaylist(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (read playlists): " + e.getMessage());
        }
        return playlists;
    }

    private boolean executeIdUpdate(String query, int id, String operation) {
        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, id);
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (" + operation + "): " + e.getMessage());
            return false;
        }
    }

    private Playlist mapPlaylist(ResultSet rs) throws SQLException {
        return new Playlist(
                rs.getInt("playlist_id"),
                rs.getString("playlist_name"),
                rs.getInt("user_id"),
                rs.getString("username"),
                rs.getBoolean("playlist_archived")
        );
    }

    private Song mapSong(ResultSet rs) throws SQLException {
        return new Song(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("genre"),
                rs.getString("length"),
                rs.getInt("album_id"),
                rs.getString("album_name"),
                rs.getBoolean("is_archived")
        );
    }
}
