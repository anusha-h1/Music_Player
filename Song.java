import java.io.File;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class Song {
    private String title;
    private double duration;
    private String filePath;

    public Song(String title, double duration, String filePath){
        this.title = title;
        this.duration = duration;
        this.filePath = filePath;
    }

    public Song(String title, double duration){
        this(title, duration, null);
    }

    public Song(){
    }

    public String getTitle(){
        return title;
    }

    public double getDuration(){
        return duration;
    }

    public String getFilePath(){
        return filePath;
    }

    public String toString(){
        return "Song{" + "title='" + title + '\'' + ", duration=" + duration + '}';
    }

    public void playAudio(){
        if (filePath == null || filePath.isEmpty()) {
            System.out.println("No audio file assigned for " + title);
            return;
        }

        File audioFile = new File(filePath);
        if (!audioFile.exists()) {
            System.out.println("Audio file not found: " + filePath);
            return;
        }

        try (AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioFile)) {
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            clip.start();
            System.out.println("Playing audio: " + title);

            while (!clip.isRunning()) {
                Thread.sleep(10);
            }

            while (clip.isRunning()) {
                Thread.sleep(100);
            }

            clip.close();
        } catch (Exception e) {
            System.out.println("Unable to play audio for " + title + ": " + e.getMessage());
        }
    }
}
