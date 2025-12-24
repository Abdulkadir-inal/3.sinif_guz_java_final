import javax.swing.*;
import java.awt.*;
import java.sql.*;



public class final_proje {

    static final String url = "jdbc:mysql://localhost:3306/projem";
    static final String user = "root";
    static final String password = "root123";

    static final String QUERY = "SELECT name, email FROM users";
    public static void main(String[] args){

        JFrame pencere = new JFrame("Movie Finder");
        pencere.setSize(400,300);
        pencere.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel Main = new JPanel();
        Main.setLayout(new BoxLayout(Main, BoxLayout.Y_AXIS));

        String[] seçenekler = {"Director","Actor","Year"};
        JPanel combopanel = new JPanel();
        JComboBox<String> comboBox = new JComboBox<>(seçenekler);
        combopanel.add(comboBox);

        JPanel arama = new JPanel();
        JLabel search = new JLabel("Search:");
        JTextField aramaKutusu = new JTextField(20);
        arama.add(search);
        arama.add(aramaKutusu);
        

        JPanel sonuc = new JPanel();
        JTextArea sonucAlani = new JTextArea(10,30);
        sonucAlani.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(sonucAlani);
        sonuc.add(scrollPane);
        sonuc.add(sonucAlani);

        aramaKutusu.addActionListener(e -> {
            String kriter = (String) comboBox.getSelectedItem();
            String aramaTerimi = aramaKutusu.getText().trim();
            StringBuilder sonuçMetni = new StringBuilder();

            String aranacak = switch (kriter) {
                case "Director" -> "SELECT movie_title FROM movies WHERE director_name LIKE ?";
                case "Actor" -> "SELECT movie_title FROM movies WHERE actor_1_name LIKE ?";
                case "Year" -> "SELECT movie_title FROM movies WHERE title_year LIKE ?";
                default -> "";  
            };

        
            try (Connection conn = DriverManager.getConnection(url, user, password);
                 PreparedStatement sorgu = conn.prepareStatement(aranacak)) {

                sorgu.setString(1, "%" + aramaTerimi + "%");
                ResultSet rs = sorgu.executeQuery();

                if (!rs.isBeforeFirst()) {
                    sonuçMetni.append("Sonuç bulunamadı!");
                } else {
                    while (rs.next()) {
                        String movieTitle = rs.getString("movie_title");
                        sonuçMetni.append(movieTitle).append("\n");
                    }
                }
            } catch (SQLException ex) {
                sonuçMetni.append("Hata: ").append(ex.getMessage());
                ex.printStackTrace();
            }

            sonucAlani.setText(sonuçMetni.toString());
        });


        Main.add(combopanel);
        Main.add(arama);
        Main.add(sonuc);

        pencere.add(Main);
        pencere.setVisible(true);   



    
     
    }
}
