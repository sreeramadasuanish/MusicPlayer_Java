
import java.util.*;
import java.io.*;
import javazoom.jl.player.Player;

// ================= INTERFACE =================
interface Playable {

    void play();
}

// ================= ABSTRACT MEDIA =================
abstract class Media {

    private int id;
    private String title;

    public Media(int id, String title) {
        this.id = id;
        this.title = title;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    abstract void display();
}

// ================= ABSTRACT AUDIO =================
abstract class Audio extends Media implements Playable {

    private String filePath;

    public Audio(int id, String title, String filePath) {
        super(id, title);
        this.filePath = filePath;
    }

    public String getFilePath() {
        return filePath;
    }
}

// ================= SONG =================
class Song extends Audio {

    private String artist;

    public Song(int id, String title, String artist, String filePath) {
        super(id, title, filePath);
        this.artist = artist;
    }

    public String getArtist() {
        return artist;
    }

    @Override
    void display() {
        System.out.println(getId() + " | " + getTitle() + " | " + artist);
    }

    @Override
    public void play() {
        if (getFilePath() == null || getFilePath().isEmpty()) {
            System.out.println("No File Linked");
            return;
        }
        try {
            FileInputStream fis = new FileInputStream(getFilePath());
            Player player = new Player(fis);

            System.out.println("Now Playing: " + getTitle() + " by " + artist);
            System.out.println("(Press Enter to stop)");

            Thread t = new Thread(() -> {
                try {
                    player.play();   //this play is from library jar file
                } catch (Exception e) {
                }
            });
            t.start();

            new Scanner(System.in).nextLine();
            player.close();
            t.interrupt();
            System.out.println("Stopped");

        } catch (Exception e) {
            System.out.println("Playback Error: " + e.getMessage());
        }
    }
}

// ================= PLAYLIST =================
class Playlist {

    private String name;
    private ArrayList<Song> songs = new ArrayList<>();

    public Playlist(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public ArrayList<Song> getSongs() {
        return songs;
    }

    public boolean containsSong(int id) {
        for (Song s : songs) {
            if (s.getId() == id) {
                return true;
            }
        }
        return false;
    }

    public void addSong(Song s) {
        if (!containsSong(s.getId())) {
            songs.add(s);
            System.out.println("Song Added");
        } else {
            System.out.println("Already Exists");
        }
    }

    public void removeSong(int id) {
        Iterator<Song> it = songs.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == id) {
                it.remove();
                System.out.println("Song Removed");
                return;
            }
        }
        System.out.println("Song Not Found");
    }

    public void display() {
        if (songs.isEmpty()) {
            System.out.println("Playlist Empty");
            return;
        }
        for (int i = 0; i < songs.size(); i++) {
            System.out.println((i + 1) + ". " + songs.get(i).getTitle() + " - " + songs.get(i).getArtist());
        }
    }

    public void playSelected() {
        if (songs.isEmpty()) {
            System.out.println("Playlist Empty");
            return;
        }
        display();
        int ch = Proto3.getValidInt("Select Song Number: ", 1, songs.size());
        Playable p = songs.get(ch - 1); // using Playable interface reference
        p.play();
    }
}

// ================= PROTO MAIN CLASS =================
public class Proto3 {

    static Scanner sc = new Scanner(System.in);

    static ArrayList<Song> library = new ArrayList<>();
    static ArrayList<Playlist> playlists = new ArrayList<>();

    static final String SONGS_DIR = "songs";
    static final String LIBRARY_FILE = "library.txt";
    static final String PLAYLIST_FILE = "playlists.txt";

    // ================= INPUT VALIDATOR =================
    static int getValidInt(String prompt) {
        return getValidInt(prompt, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    static int getValidInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = sc.nextInt();
                sc.nextLine();
                if (val >= min && val <= max) {
                    return val;
                }
                System.out.println("Invalid! Enter between " + min + " and " + max);
            } catch (Exception e) {
                sc.nextLine();
                System.out.println("Invalid input!");
            }
        }
    }

    // ================= MAIN =================
    public static void main(String[] args) {
        new File(SONGS_DIR).mkdirs();
        loadLibrary();
        loadPlaylists();

        while (true) {
            menu();
            int ch = getValidInt("Enter Choice: ");

            switch (ch) {
                case 1:
                    addSong();
                    break;
                case 2:
                    viewSongs();
                    break;
                case 3:
                    createPlaylist();
                    break;
                case 4:
                    addSongToPlaylist();
                    break;
                case 5:
                    removeSongFromPlaylist();
                    break;
                case 6:
                    playPlaylist();
                    break;
                case 7:
                    viewPlaylists();
                    break;
                case 8:
                    deleteSong();
                    break;
                case 9:
                    searchByName();
                    break;
                case 10:
                    searchByArtist();
                    break;
                case 11:
                    playDirectSong();
                    break;
                case 12:
                    saveLibrary();
                    savePlaylists();
                    System.out.println("Saved & Exited");
                    return;
                default:
                    System.out.println("Invalid Choice!");
            }
        }
    }

    static void menu() {
        System.out.println("\n1.Add Song");
        System.out.println("2.View Songs");
        System.out.println("3.Create Playlist");
        System.out.println("4.Add Song To Playlist");
        System.out.println("5.Remove Song From Playlist");
        System.out.println("6.Play Playlist");
        System.out.println("7.View Playlists");
        System.out.println("8.Delete Song");
        System.out.println("9.Search By Name");
        System.out.println("10.Search By Artist");
        System.out.println("11.Play Song Directly");
        System.out.println("12.Exit");
    }

    // ---- helpers ----
    static Song getSong(int id) {
        for (Song s : library) {
            if (s.getId() == id) {
                return s;
            }
        }
        return null;
    }

    static boolean isSongIdExists(int id) {
        return getSong(id) != null;
    }

    // Copies MP3 to songs/ folder and returns stored path
    static String storeMp3(String inputPath) {
        inputPath = inputPath.trim().replace("\"", "");
        File src = new File(inputPath);
        if (!src.exists()) {
            System.out.println("File not found!");
            return null;
        }
        if (!src.getName().toLowerCase().endsWith(".mp3")) {
            System.out.println("Not an MP3!");
            return null;
        }
        File dest = new File(SONGS_DIR + File.separator + src.getName());
        try {
            if (!dest.exists()) {
                java.nio.file.Files.copy(src.toPath(), dest.toPath());
            }
            return dest.getAbsolutePath();
        } catch (IOException e) {
            System.out.println("Copy failed, using original path.");
            return src.getAbsolutePath();
        }
    }

    // ---- CRUD ----
    static void addSong() {
        int id;
        while (true) {
            id = getValidInt("Enter ID: ");
            if (!isSongIdExists(id)) {
                break;
            }
            System.out.println("ID Already Exists!");
        }

        System.out.print("Enter Title: ");
        String title = sc.nextLine();
        System.out.print("Enter Artist: ");
        String artist = sc.nextLine();
        System.out.println("Paste MP3 file path (e.g. C:\\Music\\song.mp3):");
        System.out.print("> ");
        String path = storeMp3(sc.nextLine());
        if (path == null) {
            System.out.println("Song not added.");
            return;
        }

        library.add(new Song(id, title, artist, path));
        System.out.println("Song Added");
    }

    static void viewSongs() {
        if (library.isEmpty()) {
            System.out.println("Library Empty");
            return;
        }
        for (Song s : library) {
            s.display();
        }
    }

    static void deleteSong() {
        if (library.isEmpty()) {
            System.out.println("Library Empty");
            return;
        }

        viewSongs();
        int id;
        while (true) {
            id = getValidInt("Enter Song ID to Delete: ");
            Song s = getSong(id);
            if (s != null) {
                library.remove(s);
                for (Playlist p : playlists) {
                    p.removeSong(id);
                }
                System.out.println("Deleted");
                break;
            }
            System.out.println("Song Not Found! Try again.");
        }
    }

    static void createPlaylist() {
        System.out.print("Enter Playlist Name: ");
        String name = sc.nextLine();
        playlists.add(new Playlist(name));
        System.out.println("Playlist Created");
    }

    static void viewPlaylists() {
        if (playlists.isEmpty()) {
            System.out.println("No Playlists");
            return;
        }
        for (int i = 0; i < playlists.size(); i++) {
            System.out.println((i + 1) + ". " + playlists.get(i).getName());
        }
    }

    static void addSongToPlaylist() {
        if (playlists.isEmpty()) {
            System.out.println("No Playlists");
            return;
        }
        if (library.isEmpty()) {
            System.out.println("Library Empty");
            return;
        }

        viewPlaylists();
        int p = getValidInt("Select Playlist: ", 1, playlists.size());

        viewSongs();
        int id;
        while (true) {
            id = getValidInt("Enter Song ID: ");
            Song s = getSong(id);
            if (s != null) {
                playlists.get(p - 1).addSong(s);
                break;
            }
            System.out.println("Song Not Found! Try again.");
        }
    }

    static void removeSongFromPlaylist() {
        if (playlists.isEmpty()) {
            System.out.println("No Playlists");
            return;
        }
        viewPlaylists();
        int p = getValidInt("Select Playlist: ", 1, playlists.size());

        Playlist pl = playlists.get(p - 1);
        pl.display();
        if (pl.getSongs().isEmpty()) {
            System.out.println("Playlist Empty");
            return;
        }

        int id = getValidInt("Enter Song ID to Remove: ");
        pl.removeSong(id);
    }

    static void playPlaylist() {
        if (playlists.isEmpty()) {
            System.out.println("No Playlists");
            return;
        }
        viewPlaylists();
        int p = getValidInt("Select Playlist: ", 1, playlists.size());
        playlists.get(p - 1).playSelected();
    }

    static void playDirectSong() {
        if (library.isEmpty()) {
            System.out.println("Library Empty");
            return;
        }

        viewSongs();
        int id;
        while (true) {
            id = getValidInt("Enter Song ID: ");
            Song s = getSong(id);
            if (s != null) {
                s.play();
                break;
            }
            System.out.println("Song Not Found! Try again.");
        }
    }

    static void searchByName() {
        System.out.print("Enter Name: ");
        String key = sc.nextLine().toLowerCase();
        ArrayList<Song> results = new ArrayList<>();
        for (Song s : library) {
            if (s.getTitle().toLowerCase().contains(key)) {
                results.add(s);
                System.out.println(results.size() + ". " + s.getTitle() + " - " + s.getArtist());
            }
        }
        if (results.isEmpty()) {
            System.out.println("No Results");
            return;
        }
        int ch = getValidInt("Play Which? (0 to cancel): ", 0, results.size());
        if (ch >= 1) {
            results.get(ch - 1).play();
        }
    }

    static void searchByArtist() {
        System.out.print("Enter Artist: ");
        String key = sc.nextLine().toLowerCase();
        ArrayList<Song> results = new ArrayList<>();
        for (Song s : library) {
            if (s.getArtist().toLowerCase().contains(key)) {
                results.add(s);
                System.out.println(results.size() + ". " + s.getTitle() + " - " + s.getArtist());
            }
        }
        if (results.isEmpty()) {
            System.out.println("No Results");
            return;
        }
        int ch = getValidInt("Play Which? (0 to cancel): ", 0, results.size());
        if (ch >= 1) {
            results.get(ch - 1).play();
        }
    }

    // ---- Persistence ----
    static void saveLibrary() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(LIBRARY_FILE))) {
            for (Song s : library) {
                pw.println(s.getId() + "|" + s.getTitle() + "|" + s.getArtist() + "|" + s.getFilePath());
            }
        } catch (Exception e) {
            System.out.println("Save failed.");
        }
    }

    static void loadLibrary() {
        File f = new File(LIBRARY_FILE);
        if (!f.exists()) {
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|", 4);
                if (p.length == 4) {
                    library.add(new Song(Integer.parseInt(p[0]), p[1], p[2], p[3]));
                }
            }
        } catch (Exception e) {
            System.out.println("Load failed.");
        }
    }

    static void savePlaylists() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(PLAYLIST_FILE))) {
            for (Playlist pl : playlists) {
                pw.print(pl.getName() + "|");
                ArrayList<Song> s = pl.getSongs();
                for (int i = 0; i < s.size(); i++) {
                    pw.print(s.get(i).getId());
                    if (i != s.size() - 1) {
                        pw.print(",");
                    }
                }
                pw.println();
            }
        } catch (Exception e) {
            System.out.println("Save failed.");
        }
    }

    static void loadPlaylists() {
        File f = new File(PLAYLIST_FILE);
        if (!f.exists()) {
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|", 2);
                Playlist pl = new Playlist(parts[0]);
                if (parts.length > 1 && !parts[1].isEmpty()) {
                    for (String id : parts[1].split(",")) {
                        Song s = getSong(Integer.parseInt(id));
                        if (s != null) {
                            pl.addSong(s);
                        }
                    }
                }
                playlists.add(pl);
            }
        } catch (Exception e) {
            System.out.println("Load failed.");
        }
    }
}
