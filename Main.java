import java.awt.Desktop;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Scanner;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class Main{

    private static ArrayList<Album> albums = new ArrayList<>();
    private static Clip currentClip;
    public static void main(String[] args) {
        
        Album album = new Album("Ariana Grande Hits", "Ariana Grande");
        album.addSongToAlbum("God Is a Woman", 3.0, "audio/Ariana_Grande_-_god_is_a_woman_(mp3.pm).mp3");
        album.addSongToAlbum("Hate That You Made Me Love You", 4.1, "audio/Ariana_Grande_-_Hate_That_You_Made_Me_Love_You_Why_Would_You_Unreleased_(mp3.pm).mp3");
        album.addSongToAlbum("Into You (Steven Redant Club Mix)", 3.8, "audio/Ariana_Grande_-_Into_You_Steven_Redant_Club_Mix_(mp3.pm).mp3");
        album.addSongToAlbum("thank u, next", 4.1, "audio/thank_u_next_-_ariana_grande_(mp3.pm).mp3");
        albums.add(album);

        LinkedList<Song> playlist_1 = new LinkedList<>();
        albums.get(0).addToPlaylist("God Is a Woman", playlist_1);
        albums.get(0).addToPlaylist("Hate That You Made Me Love You", playlist_1);
        albums.get(0).addToPlaylist("Into You (Steven Redant Club Mix)", playlist_1);
        albums.get(0).addToPlaylist("thank u, next", playlist_1);

        play(playlist_1);

    }

    private static void stopCurrentClip(){
        if (currentClip != null && currentClip.isOpen()) {
            currentClip.stop();
            currentClip.close();
        }
    }

    private static void playSong(Song song){
        stopCurrentClip();

        String path = song.getFilePath();
        if (path == null || path.isEmpty()) {
            System.out.println("[No audio file for " + song.getTitle() + "]");
            return;
        }

        File audioFile = new File(path);
        if (!audioFile.exists()) {
            System.out.println("[Audio file not found: " + path + "]");
            return;
        }

        String lowerPath = path.toLowerCase();
        if (lowerPath.endsWith(".mp3")) {
            openExternalPlayer(audioFile, song.getTitle());
            return;
        }

        try (AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioFile)) {
            currentClip = AudioSystem.getClip();
            currentClip.open(audioStream);
            currentClip.start();
            System.out.println("Now playing audio: " + song.getTitle());
        } catch (Exception e) {
            System.out.println("Unable to play audio: " + e.getMessage());
        }
    }

    private static void openExternalPlayer(File audioFile, String songTitle) {
        try {
            if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                System.out.println("Desktop open is not supported on this system.");
                return;
            }
            Desktop.getDesktop().open(audioFile);
            System.out.println("Opened MP3 in default player: " + songTitle);
        } catch (Exception e) {
            System.out.println("Unable to open MP3 file: " + e.getMessage());
        }
    }

    private static void play(LinkedList<Song> playList){
        Scanner scn = new Scanner(System.in);
        boolean quit = false;
        boolean forward = true;
        ListIterator<Song> listIterator = playList.listIterator();

        if(playList.size()==0){
            System.out.println("Playlist has no songs.");
        }
        else{
            Song currentSong = listIterator.next();
            System.out.println("Now playing " + currentSong.toString());
            playSong(currentSong);
            printMenu();
        }
        while(!quit){
            int action = scn.nextInt();
            scn.nextLine();

            switch (action){

                case 0:
                    System.out.println("Playlist complete");
                    quit = true;
                    break;

                case 1:
                    if(!forward){
                        if(listIterator.hasNext()){
                            listIterator.next();
                        }
                        forward = true;
                    }
                    if(listIterator.hasNext()){
                        Song nextSong = listIterator.next();
                        System.out.println("Now playing " + nextSong.toString());
                        playSong(nextSong);
                    }else {
                        System.out.println("no song available, reached the end of the list");
                        forward = false;
                    }
                    break;
                case 2:
                    if(forward){
                        if (listIterator.hasPrevious()){
                            listIterator.previous();
                        }
                        forward = false;
                    }
                    if(listIterator.hasPrevious()){
                        Song previousSong = listIterator.previous();
                        System.out.println("Now playing " + previousSong.toString());
                        playSong(previousSong);
                    }else {
                        System.out.println("we are the first song");
                        forward = false;
                    }
                    break;

                case 3:
                    if(forward){
                        if(listIterator.hasPrevious()){
                            Song replaySong = listIterator.previous();
                            System.out.println("\nNow playing " + replaySong.toString());
                            playSong(replaySong);
                            forward = false;
                        }else {
                            System.out.println("we are at the start of the list");
                        }
                    }else {
                        if(listIterator.hasNext()){
                            Song replaySong = listIterator.next();
                            System.out.println("\nNow playing " + replaySong.toString());
                            playSong(replaySong);
                            forward = true;
                        }else {
                            System.out.println("we have reached the end of the list");
                        }
                    }
                    break;

                case 4:
                    printList(playList);
                    break;
                case 5:
                    printMenu();
                    break;
                case 6:
                    if (playList.size() > 0){
                        listIterator.remove();
                        stopCurrentClip();
                        if(listIterator.hasNext()){
                            Song nextSong = listIterator.next();
                            System.out.println("\nNow playing " + nextSong.toString());
                            playSong(nextSong);
                        }
                        else if(listIterator.hasPrevious()){
                            Song previousSong = listIterator.previous();
                            System.out.println("\nNow playing " + previousSong.toString());
                            playSong(previousSong);
                        }
                    }
                    break;
            }
        }
    }

    private static void printMenu(){
        System.out.println("Choose :\n");
        System.out.println("0 - to quit\n" + 
        "1 - to play next song\n" + 
        "2 - to play previous song\n" +
        "3 - to replay the current song\n" +
        "4 - list of all songs\n" + 
        "5 - print all available options\n" +
        "6 - delete current song");
    }

    private static void printList(LinkedList<Song> playlistt){
        Iterator<Song> iterator = playlistt.iterator();
        while(iterator.hasNext()){
            System.out.println(iterator.next());
        }
    }
}