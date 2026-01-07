package repository;

import model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DataRetriever {
    private DBConnection dbConfig = new DBConnection();
    public Team findTeamById(Integer id) {

        Team team = null;
        String teamSql = "SELECT id, name, continent FROM team WHERE id = ?";
        String playerSql = "SELECT id, name, age, position FROM player WHERE team_id = ?";

        try (Connection conn = dbConfig.getConnection()){
            PreparedStatement teamStmt = conn.prepareStatement(teamSql);
            PreparedStatement playerStmt = conn.prepareStatement(playerSql);

            teamStmt.setInt(1, id);
            ResultSet teamRs = teamStmt.executeQuery();

            if (teamRs.next()) {
                team = new Team(
                        teamRs.getInt("id"),
                        teamRs.getString("name"),
                        ContinentEnum.valueOf(teamRs.getString("continent")),
                        new ArrayList<>()
                );

                playerStmt.setInt(1, id);
                ResultSet playerRs = playerStmt.executeQuery();

                while (playerRs.next()) {
                    Player player = new Player(
                            playerRs.getInt("id"),
                            playerRs.getString("name"),
                            playerRs.getInt("age"),
                            PlayerPositionEnum.valueOf(playerRs.getString("position")),
                            team
                    );
                    team.getPlayers().add(player);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return team;
    }

    public List<Player> findPlayers(int page, int size) {
        List<Player> players = new ArrayList<>();
        int offset = (page - 1) * size;
        String sql = "SELECT id, name, age, position FROM player ORDER BY id LIMIT ? OFFSET ?";

        try (Connection conn = dbConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, size);
            stmt.setInt(2, offset);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                players.add(new Player(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        PlayerPositionEnum.valueOf(rs.getString("position")),
                        null
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return players;
    }

    public List<Player> createPlayers(List<Player> newPlayers) {
        String checkSql = "SELECT COUNT(*) FROM player WHERE id = ?";
        String insertSql = "INSERT INTO player(id, name, age, position, team_id) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dbConfig.getConnection()){
            conn.setAutoCommit(false);
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql);
                 PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {

                for (Player player : newPlayers) {
                    checkStmt.setInt(1, player.getId());
                    ResultSet rs = checkStmt.executeQuery();
                    rs.next();
                    if (rs.getInt(1) > 0) {
                        throw new RuntimeException("Player already exists : " + player.getName());
                    }
                }

                for (Player player : newPlayers) {
                    insertStmt.setInt(1, player.getId());
                    insertStmt.setString(2, player.getName());
                    insertStmt.setInt(3, player.getAge());
                    insertStmt.setString(4, player.getPosition().name());
                    insertStmt.setNull(5, Types.INTEGER);
                    insertStmt.executeUpdate();
                }
                conn.commit();
                return newPlayers;
            } catch (Exception e) {
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Team saveTeam(Team team) {
        String updateTeamSql = "UPDATE team SET name = ?, continent = ?::continent_name WHERE id = ?";
        String attachPlayerSql = "UPDATE player SET team_id = ? WHERE id = ?";

        try (Connection conn = dbConfig.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement teamStmt = conn.prepareStatement(updateTeamSql);
                 PreparedStatement attachStmt = conn.prepareStatement(attachPlayerSql)) {

                teamStmt.setString(1, team.getName());
                teamStmt.setString(2, team.getContinent().name());
                teamStmt.setInt(3, team.getId());
                teamStmt.executeUpdate();

                for (Player player : team.getPlayers()) {
                    attachStmt.setInt(1, team.getId());
                    attachStmt.setInt(2, player.getId());
                    attachStmt.executeUpdate();
                }
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return team;
    }

    public List<Team> findTeamsByPlayerName(String playerName) {
        List<Team> teams = new ArrayList<>();
        String sql = "SELECT DISTINCT t.id, t.name, t.continent FROM team t " +
                "JOIN player p ON p.team_id = t.id WHERE p.name ILIKE ?";

        try (Connection conn = dbConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + playerName + "%");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                teams.add(new Team(
                        rs.getInt("id"),
                        rs.getString("name"),
                        ContinentEnum.valueOf(rs.getString("continent")),
                        new ArrayList<>()
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return teams;
    }
}