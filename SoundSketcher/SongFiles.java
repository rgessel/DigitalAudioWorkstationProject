package assign11;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.InputMismatchException;
import java.util.Iterator;
import java.util.Scanner;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

/**
 * This class contains several static methods for writing and reading files.
 * 
 * @author Ryan Gessel
 * @version Nov 20, 2024
 */

public class SongFiles {

	/**
	 * Writes a file from the TrackEditors and SongEditor.
	 * 
	 * @param file   - New file to be created.
	 * @param tempo  - Tempo to write.
	 * @param tracks - BetterDynamicArray of TrackPanels to write file from.
	 * @param song   - SongPanel to write file from.
	 */
	public static void writeFile(File file, int tempo, BetterDynamicArray<TrackPanel> tracks, SongPanel song) {
		try {
			FileWriter writer = new FileWriter(file);
			writer.write(fileString(tempo, tracks, song));
			writer.close();
		} catch (IOException e) {
			JOptionPane.showMessageDialog(new JFrame(), e);
		}
	}

	/**
	 * Reads a file and writes it to the track and song editors.
	 * 
	 * @param file        - File to read.
	 * @param synthesizer - Current instrument.
	 * @param tracks      - Collection of TrackPanels in SoundSketcher.
	 * @param song        - SongPanel in SoundSketcher.
	 * @param width       - Width of window.
	 * @param height      - Height of window.
	 * @return The tempo.
	 */
	public static int readFile(File file, SimpleSynthesizer synthesizer, BetterDynamicArray<TrackPanel> tracks,
			SongPanel song, int width, int height) {
		song.clear();
		tracks.clear();

		Scanner fileScanner;
		int tempo = 0;
		int numberOfTracks;

		try {
			fileScanner = new Scanner(file);
			try {
				tempo = fileScanner.nextInt();
				numberOfTracks = fileScanner.nextInt();
				trackBlockReader(synthesizer, tracks, width, height, numberOfTracks, fileScanner, song, tempo);
				songBlockReader(synthesizer, tracks, width, height, fileScanner, song, tempo);

				BetterDynamicArray<AudioEvent> songEvents = new BetterDynamicArray<AudioEvent>();
				Iterator<AudioEvent> songIterator = song.getSequencer().iterator();
				while (songIterator.hasNext()) {
					songEvents.add(songIterator.next());
				}

				song.setEvents(songEvents);

			} catch (InputMismatchException e) {
				JOptionPane.showMessageDialog(new JFrame(), e);
			}

			fileScanner.close();
		} catch (FileNotFoundException e) {
			JOptionPane.showMessageDialog(new JFrame(), e);
		}
		return tempo;
	}

	/**
	 * Reads and writes the track blocks.
	 * 
	 * @param synthesizer    - Current instrument.
	 * @param tracks         - Collection of TrackPanels in SoundSketcher.
	 * @param width          - Width of window.
	 * @param height         - Height of window.
	 * @param numberOfTracks - Number of tracks in the track panel.
	 * @param fileScanner    - Scanner that reads the files.
	 * @param song           - SongPanel in SoundSketcher.
	 * @param tempo          - Tempo of the song.
	 */
	private static void trackBlockReader(SimpleSynthesizer synthesizer, BetterDynamicArray<TrackPanel> tracks,
			int width, int height, int numberOfTracks, Scanner fileScanner, SongPanel song, int tempo) {
		for (int i = 0; i < numberOfTracks; i++) {
			fileScanner.next();
			TrackPanel trackPanel = new TrackPanel(width, height, fileScanner.nextInt(), synthesizer);
			trackPanel.setInstrument(fileScanner.nextInt());
			trackPanel.setVolume(fileScanner.nextInt());
			trackPanel.setLength(fileScanner.nextInt());
			trackPanel.setTempo(tempo);
			int numberOfAudioBlocks = fileScanner.nextInt();
			tracks.add(trackPanel);
			audioEventBlockReader(synthesizer, tracks, numberOfAudioBlocks, fileScanner, i, song);

			BetterDynamicArray<AudioEvent> trackEvents = new BetterDynamicArray<AudioEvent>();
			Iterator<AudioEvent> trackIterator = tracks.get(i).getSequencer().iterator();
			while (trackIterator.hasNext()) {
				trackEvents.add(trackIterator.next());
			}

			tracks.get(i).setEvents(trackEvents);
		}
	}

	/**
	 * Reads and writes the song blocks.
	 * 
	 * @param synthesizer - Current instrument.
	 * @param tracks      - Collection of TrackPanels in SoundSketcher.
	 * @param width       - Width of window.
	 * @param height      - Height of window.
	 * @param fileScanner - Scanner that reads the files.
	 * @param song        - SongPanel in SoundSketcher.
	 * @param tempo       - Tempo of the song.
	 */
	private static void songBlockReader(SimpleSynthesizer synthesizer, BetterDynamicArray<TrackPanel> tracks, int width,
			int height, Scanner fileScanner, SongPanel song, int tempo) {
		fileScanner.next();
		int songLength = fileScanner.nextInt();
		int numberOfAudioBlocks = fileScanner.nextInt();
		song.setLength(songLength);
		song.setTempo(tempo);
		song.setTrackList(tracks);
		for (int i = 0; i < songLength; i++) {
			audioEventBlockReader(synthesizer, tracks, numberOfAudioBlocks, fileScanner, i, song);
		}
	}

	/**
	 * Reads and writes the audio event blocks.
	 * 
	 * @param synthesizer         - Current instrument.
	 * @param tracks              - Collection of TrackPanels in SoundSketcher.
	 * @param numberOfAudioBlocks - Number of audio blocks in the track.
	 * @param fileScanner         - Scanner that reads the files.
	 * @param i                   - Current iteration.
	 * @param song                - SongPanel in the SoundSketcher.
	 */
	private static void audioEventBlockReader(SimpleSynthesizer synthesizer, BetterDynamicArray<TrackPanel> tracks,
			int numberOfAudioBlocks, Scanner fileScanner, int i, SongPanel song) {
		for (int j = 0; j < numberOfAudioBlocks; j++) {
			if (fileScanner.hasNext()) {
				String eventType = fileScanner.next();
				if (eventType.equals("change")) {
					String name = fileScanner.next();
					int time = fileScanner.nextInt();
					int channel = fileScanner.nextInt();
					int value = fileScanner.nextInt();
					fileScanner.nextInt();
					ChangeEvent changeEvent = new ChangeEvent(time, name, channel, value, synthesizer);
					tracks.get(i).getSequencer().add(changeEvent);
				} else if (eventType.equals("note")) {
					String name = fileScanner.next();
					int time = fileScanner.nextInt();
					int channel = fileScanner.nextInt();
					int pitch = fileScanner.nextInt();
					int duration = fileScanner.nextInt();
					NoteEvent noteEvent = new NoteEvent(time, name, channel, duration, pitch, synthesizer);
					tracks.get(i).getSequencer().add(noteEvent);
				} else if (eventType.equals("track")) {
					String name = fileScanner.next();
					int time = fileScanner.nextInt();
					int channel = fileScanner.nextInt();
					fileScanner.nextInt();
					int duration = fileScanner.nextInt();
					TrackEvent trackEvent = new TrackEvent(time, name, channel, duration, tracks.get(i).getSequencer());
					song.getSequencer().add(trackEvent);
				}
			}
		}
	}

	/**
	 * Creates a String from the current tracks and song.
	 * 
	 * @param tempo  - Tempo of the song.
	 * @param tracks - Collection of TrackPanels in SoundSketcher.
	 * @param song   - SongPanel in SoundSketcher.
	 * @return String representing the file.
	 */
	private static String fileString(int tempo, BetterDynamicArray<TrackPanel> tracks, SongPanel song) {
		StringBuilder fileString = new StringBuilder();
		fileString.append(tempo + "\n");
		fileString.append(tracks.size() + "\n");
		fileString.append(trackBlock(tracks));
		fileString.append(songBlock(song));
		return fileString.toString();
	}

	/**
	 * Creates a String from the track blocks.
	 * 
	 * @param tracks - Collection of TrackPanels in SoundSketcher.
	 * @return String representing the track blocks.
	 */
	private static String trackBlock(BetterDynamicArray<TrackPanel> tracks) {
		StringBuilder trackBlockString = new StringBuilder();
		for (int i = 0; i < tracks.size(); i++) {
			trackBlockString.append("track" + i + "\n");
			trackBlockString.append(i + "\n");
			trackBlockString.append(tracks.get(i).getInstrument() + "\n");
			trackBlockString.append(tracks.get(i).getVolume() + "\n");
			trackBlockString.append(tracks.get(i).getSequencer().getLength() + "\n");
			trackBlockString.append(tracks.get(i).getSequencer().getEventCount() + "\n");
			trackBlockString.append(audioEventBlockTracks(tracks, i));
		}
		return trackBlockString.toString();
	}

	/**
	 * Creates a String from the song block.
	 * 
	 * @param song - SongPanel in the SoundSketcher.
	 * @return String representing the song block.
	 */
	private static String songBlock(SongPanel song) {
		StringBuilder songBlockString = new StringBuilder();
		songBlockString.append("song\n");
		songBlockString.append(song.getLength() + "\n");
		songBlockString.append(song.getSequencer().getEventCount() + "\n");
		Iterator<AudioEvent> iterator = song.getSequencer().iterator();
		for (int i = 0; i < song.getSequencer().getEventCount(); i++) {
			songBlockString.append(audioEventBlockSong(song, iterator));
		}
		return songBlockString.toString();
	}

	/**
	 * Creates a String from the audio event blocks.
	 * 
	 * @param tracks - Collection of TrackPanels in SoundSketcher.
	 * @param i      - Index of current track.
	 * @return
	 */
	private static String audioEventBlockTracks(BetterDynamicArray<TrackPanel> tracks, int i) {
		StringBuilder audioEventBlockString = new StringBuilder();
		Iterator<AudioEvent> iterator = tracks.get(i).getSequencer().iterator();
		while (iterator.hasNext()) {
			AudioEvent event = iterator.next();
			if (event instanceof ChangeEvent) {
				audioEventBlockString.append("change\n");
				audioEventBlockString.append(audioEventBlockBody(event));
				audioEventBlockString.append(((ChangeEvent) iterator.next()).getValue() + "\n");
				audioEventBlockString.append(0 + "\n");
			} else if (event instanceof NoteEvent) {
				audioEventBlockString.append("note\n");
				audioEventBlockString.append(audioEventBlockBody(event));
				audioEventBlockString.append((((NoteEvent) event).getPitch() + "\n"));
				audioEventBlockString.append(((NoteEvent) event).getDuration() + "\n");
			}
		}
		return audioEventBlockString.toString();
	}

	/**
	 * Creates a String from the generic aspects of the audio event.
	 * 
	 * @param event - AudioEvent to create String from.
	 * @return String representing the generic aspects of the audio event.
	 */
	private static String audioEventBlockBody(AudioEvent event) {
		StringBuilder audioEventBlockString = new StringBuilder();
		audioEventBlockString.append(event.getName() + "\n");
		audioEventBlockString.append(event.getTime() + "\n");
		audioEventBlockString.append(event.getChannel() + "\n");
		return audioEventBlockString.toString();
	}

	/**
	 * Creates a String from the trackEvents in the song.
	 * 
	 * @param song - SongPanel in the SoundSketcher.
	 * @return String representing the trackEvents in the song.
	 */
	private static String audioEventBlockSong(SongPanel song, Iterator<AudioEvent> iterator) {
		StringBuilder audioEventBlockString = new StringBuilder();
		while (iterator.hasNext()) {
			AudioEvent event = iterator.next();
			audioEventBlockString.append("track\n");
			audioEventBlockString.append(audioEventBlockBody(event));
			audioEventBlockString.append(0 + "\n");
			audioEventBlockString.append(((TrackEvent) event).getDuration() + "\n");
		}
		return audioEventBlockString.toString();
	}
}
