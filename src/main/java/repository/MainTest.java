package repository;

import model.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static model.ContinentEnum.EUROPA;
import static model.PlayerPositionEnum.MIDF;
import static model.PlayerPositionEnum.STR;

public class MainTest {
     static void main(String[] args) throws SQLException {
         DBConnection dbConfig = new DBConnection();
        Connection conn = dbConfig.getConnection();
        DataRetriever retriever = new DataRetriever();
conn.close();
        try {
            Team real = retriever.findTeamById(1);
            System.out.println("a) Team: " + real.getName() + ", Joueurs: " + real.getPlayers().size());

            Team miami = retriever.findTeamById(5);
            System.out.println("b) Team: " + miami.getName() + ", Joueurs: " + miami.getPlayers().size());

            List<Player> pPage1 = retriever.findPlayers(1, 2);
            System.out.println("c) " + pPage1.get(0).getName() + " & " + pPage1.get(1).getName());

            List<Player> pPage3 = retriever.findPlayers(3, 5);
            System.out.println("d) Liste vide" );


        List<Team> teamsAn = retriever.findTeamsByPlayerName("an");
            System.out.print("e) Équipes trouvées: ");
            teamsAn.forEach(t -> System.out.print(t.getName() + "  "));
            System.out.println();

//            Player vini = new Player(6, "Vini", 25, PlayerPositionEnum.STR, null);
//            ArrayList<Player> newPlayers = new ArrayList<>();
//            newPlayers.add(vini);
//            Team teamOne = new Team(
//                    1,
//                    "Real Madrid",
//                    ContinentEnum.EUROPA,
//                    newPlayers
//            );
//            retriever.saveTeam(teamOne);


            Team barcaToEmpty = new Team(
                        2,
                        "FC Barcelone",
                        ContinentEnum.EUROPA,
                        new ArrayList<>()
                );

            Team result = retriever.saveTeam(barcaToEmpty);

                if (result != null) {
                    System.out.println("Team: " + result.getName());
                    System.out.println("Joueurs: " + result.getPlayersCount());
                }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
