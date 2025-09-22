package assign11;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.util.Iterator;
import java.util.Vector;

/**
 * This class represents an editor for a sequencer of audio events for a given
 * instrument.
 * 
 * @author Ryan Gessel
 * @version Nov 13, 2024
 */
public class TrackEditor extends GridCanvas {
	private SimpleSynthesizer synth;
	private SimpleSequencer sequence;
	private int trackNumber, width, currentPitch;
	private String chordType;
	private String displayPitch;

	/**
	 * Constructor for TrackEditor.
	 */
	public TrackEditor(int width, int height, int trackNumber, SimpleSynthesizer synthesizer, String chordType) {
		super(width, height, 120, 16, 12, 4);
		sequence = new SimpleSequencer(16);
		this.synth = synthesizer;
		this.trackNumber = trackNumber;
		this.chordType = chordType;

		setRestrictions(1, -1);

		this.addMouseListener(this);
		this.addMouseMotionListener(this);
	}

	/**
	 * Setter method for both the length of both sequence and column.
	 * 
	 * @param length - New length to be set.
	 */
	public void setLength(int length) {
		sequence.setLength(length);
		setColumns(length);
	}

	/**
	 * Getter method for the length of the of the sequence.
	 * 
	 * @return integer representing the length of the sequence.
	 */
	public int getLength() {
		return sequence.getLength();
	}

	/**
	 * Setter method for the volume of the synth.
	 * 
	 * @param volume - New volume to be set.
	 */
	public void setVolume(int volume) {
		synth.setVolume(trackNumber, volume);
	}

	/**
	 * Getter method for the volume of the synth.
	 * 
	 * @return integer representing the volume of the synth.
	 */
	public int getVolume() {
		return synth.getVolume(trackNumber);
	}

	/**
	 * Setter method for the synth's mute.
	 * 
	 * @param mute - Whether to set mute to true or false.
	 */
	public void setMute(boolean mute) {
		synth.setMute(trackNumber, mute);
	}

	/**
	 * Setter method for the instrument of the synth.
	 * 
	 * @param instrument - New instrument to be set.
	 */
	public void setInstrument(int instrument) {
		synth.setInstrument(trackNumber, instrument);
	}

	/**
	 * Getter method for the instrument names stored by the synth.
	 * 
	 * @return A Vector of type String that has stored the instrument names.
	 */
	public Vector<String> getInstrumentNames() {
		return new Vector<String>(synth.getInstrumentNames());
	}

	/**
	 * Setter method for the chordType.
	 * 
	 * @param chordType - New chordType to set.
	 */
	public void setChordType(String chordType) {
		this.chordType = chordType;
	}

	/**
	 * Getter method for the chordType.
	 * 
	 * @return The chordType.
	 */
	public String getChordType() {
		return chordType;
	}

	/**
	 * Determines from the chordType what intervals need to be placed.
	 * 
	 * @param chordType - chordType that determines interval.
	 */
	private void addChordNotes(String chordType, int row, int col, int rowSpan, int colSpan) {
		switch (chordType) {
		case "major":
			placeChordNotesTriad(4, 7, row, col, rowSpan, colSpan);
			return;
		case "minor":
			placeChordNotesTriad(3, 7, row, col, rowSpan, colSpan);
			return;
		case "augmented":
			placeChordNotesTriad(4, 8, row, col, rowSpan, colSpan);
			return;
		case "diminished":
			placeChordNotesTriad(3, 6, row, col, rowSpan, colSpan);
			return;
		case "major7":
			placeChordNotesSeventh(4, 7, 11, row, col, rowSpan, colSpan);
			return;
		case "dominant7":
			placeChordNotesSeventh(4, 7, 10, row, col, rowSpan, colSpan);
			return;
		case "minor7":
			placeChordNotesSeventh(3, 7, 10, row, col, rowSpan, colSpan);
			return;
		case "half-diminished":
			placeChordNotesSeventh(3, 6, 10, row, col, rowSpan, colSpan);
			return;
		case "diminished7":
			placeChordNotesSeventh(3, 6, 9, row, col, rowSpan, colSpan);
			return;
		case "stacked4ths":
			placeChordNotesSeventh(5, 10, 15, row, col, rowSpan, colSpan);
		default:
			return;
		}
	}

	/**
	 * Creates notes corresponding to a intervals.
	 * 
	 * @param interval3rd - Major or minor 3rd.
	 * @param interval5th - Perfect, augmented, or diminished 5ht.
	 * @param pitch       - Initial pitch to build chord from.
	 */
	private void placeChordNotesTriad(int interval3rd, int interval5th, int row, int col, int rowSpan, int colSpan) {
		NoteEvent newNote1 = new NoteEvent(col, "Pitch:" + rowToPitch(row) + rowToOctave(row) + "_Time:" + col,
				trackNumber, colSpan, row + interval3rd, synth);
		NoteEvent newNote2 = new NoteEvent(col, "Pitch:" + rowToPitch(row) + rowToOctave(row) + "_Time:" + col,
				trackNumber, colSpan, row + interval5th, synth);

		sequence.add(newNote1);
		sequence.add(newNote2);

		BetterDynamicArray<AudioEvent> trackEvents = new BetterDynamicArray<AudioEvent>();
		Iterator<AudioEvent> trackIterator = sequence.iterator();
		while (trackIterator.hasNext()) {
			trackEvents.add(trackIterator.next());
		}
		setEvents(trackEvents);
	}

	/**
	 * Creates notes corresponding to a intervals.
	 * 
	 * @param interval3rd - Major or minor 3rd.
	 * @param interval5th - Perfect, augmented, or diminished 5th.
	 * @param interval7th - Major, minor, or diminished 7th.
	 * @param pitch       - Initial pitch to build chord from.
	 */
	private void placeChordNotesSeventh(int interval3rd, int interval5th, int interval7th, int row, int col,
			int rowSpan, int colSpan) {
		NoteEvent newNote1 = new NoteEvent(col, "Pitch:" + rowToPitch(row) + rowToOctave(row) + "_Time:" + col,
				trackNumber, colSpan, row + interval3rd, synth);
		NoteEvent newNote2 = new NoteEvent(col, "Pitch:" + rowToPitch(row) + rowToOctave(row) + "_Time:" + col,
				trackNumber, colSpan, row + interval5th, synth);
		NoteEvent newNote3 = new NoteEvent(col, "Pitch:" + rowToPitch(row) + rowToOctave(row) + "_Time:" + col,
				trackNumber, colSpan, row + interval7th, synth);

		sequence.add(newNote1);
		sequence.add(newNote2);
		sequence.add(newNote3);

		BetterDynamicArray<AudioEvent> trackEvents = new BetterDynamicArray<AudioEvent>();
		Iterator<AudioEvent> trackIterator = sequence.iterator();
		while (trackIterator.hasNext()) {
			trackEvents.add(trackIterator.next());
		}
		setEvents(trackEvents);
	}

	/**
	 * Getter method for the sequence.
	 * 
	 * @return The sequence.
	 */
	public SimpleSequencer getSequencer() {
		return sequence;
	}

	/**
	 * Calls GridCanvas's clear method and stops and clears the sequence.
	 */
	public void clear() {
		super.clear();

		sequence.stop();
		sequence.clear();
	}

	/**
	 * Setter method for the events to be loaded from a file.
	 * 
	 * @param newEvents - BetterDynamicArray of events to be set.
	 */
	public void setEvents(BetterDynamicArray<AudioEvent> newEvents) {
		clear();

		for (int i = 0; i < newEvents.size(); i++) {
			addCell(((NoteEvent) newEvents.get(i)).getPitch(), ((NoteEvent) newEvents.get(i)).getTime(), 1,
					((NoteEvent) newEvents.get(i)).getDuration());
		}
		sequence.updateSequence(newEvents);
	}

	/**
	 * This method is called by the system when a component needs to be painted.
	 * Which can be at one of three times: -when the component first appears -when
	 * the size of the component changes (including resizing by the user) -when
	 * repaint() is called.
	 * 
	 * Partially overrides the paintComponent method from GridCanvas.
	 * 
	 * @param g - graphics context to draw onto.
	 */
	public void paintComponent(Graphics g) {
		super.paintComponent(g);

		// time
		g.setColor(Color.BLUE);
		g.fillRect((int) (sequence.getElapsedTime() * getWidth() / sequence.getLength()), 0, 3, getHeight());

		// middle C
		if (getRows() > 60) {
			g.setColor(Color.GREEN);
			g.fillRect(0, (getHeight() - 60 * getHeight() / getRows()) - 1, getWidth(), 2);
		}

		// display pitch
		if (displayPitch != null) {
			g.setColor(Color.BLACK);
			g.setFont(new Font("Chalkboard", Font.PLAIN, 25));
			g.drawString(displayPitch, 5, 20);
		}
		repaint();
	}

	/**
	 * Sets the current pitch to the row value of the cell. Starts playing that
	 * pitch through the synth.
	 * 
	 * @param row     - Row that determines pitch value.
	 * @param col     - Unused.
	 * @param rowSpan - Unused.
	 * @param colSpan - Unused.
	 */
	public void onCellPressed(int row, int col, int rowSpan, int colSpan) {
		currentPitch = row;
		synth.noteOn(trackNumber, currentPitch);
		updateDisplayPitch(row);
	}

	/**
	 * Adjusts the pitch if the cell is dragged, Starts playing pitch through the
	 * synth.
	 * 
	 * @param row     - Row that determines pitch value.
	 * @param col     - Unused.
	 * @param rowSpan - Unused.
	 * @param colSpan - Unused.
	 */
	public void onCellDragged(int row, int col, int rowSpan, int colSpan) {
		if (row != currentPitch) {
			synth.noteOff(trackNumber, currentPitch);
			currentPitch = row;
			synth.noteOn(trackNumber, currentPitch);
			updateDisplayPitch(row);
		}
	}

	/**
	 * Constructs a noteEvent once the cell is released.
	 * 
	 * @param row     - Row that determines pitch value.
	 * @param col     - Column that determines time.
	 * @param rowSpan - Unused.
	 * @param colSpan - Span that determines duration.
	 */
	public void onCellReleased(int row, int col, int rowSpan, int colSpan) {
		if (colSpan > 0) {
			NoteEvent newNote = new NoteEvent(col, "Pitch:" + rowToPitch(row) + rowToOctave(row) + "_Time:" + col,
					trackNumber, colSpan, row, synth);
			sequence.add(newNote);

			addChordNotes(chordType, row, col, rowSpan, colSpan);

			BetterDynamicArray<AudioEvent> trackEvents = new BetterDynamicArray<AudioEvent>();
			Iterator<AudioEvent> trackIterator = sequence.iterator();
			while (trackIterator.hasNext()) {
				trackEvents.add(trackIterator.next());
			}
			setEvents(trackEvents);
			clearDisplayPitch();
		}
		synth.noteOff(trackNumber, currentPitch);
	}

	/**
	 * Removes the NoteEvent.
	 * 
	 * @param row - The row where NoteEvent is removed.
	 * @param col - The column where NoteEvent is removed.
	 */
	public void onCellRemoved(int row, int col) {
		for (AudioEvent event : sequence) {
			if (event instanceof NoteEvent && row == ((NoteEvent) event).getPitch() && col == event.getTime()) {
				sequence.remove(event);
			}
		}
	}

	/**
	 * Changes a row value to an octave value.
	 * 
	 * @param row - The row to convert.
	 * @return integer representing the octave.
	 */
	private int rowToOctave(int row) {
		return (row / 12) - 1;
	}

	/**
	 * Changes a row value to a pitch value.
	 * 
	 * @param row - The row to convert.
	 * @return PitchLetter representing pitch.
	 */
	private PitchLetter rowToPitch(int row) {
		int pitchNumber = row % 12;

		switch (pitchNumber) {
		case 0:
			return PitchLetter.C;
		case 1:
			return PitchLetter.Db;
		case 2:
			return PitchLetter.D;
		case 3:
			return PitchLetter.Eb;
		case 4:
			return PitchLetter.E;
		case 5:
			return PitchLetter.F;
		case 6:
			return PitchLetter.Gb;
		case 7:
			return PitchLetter.G;
		case 8:
			return PitchLetter.Ab;
		case 9:
			return PitchLetter.A;
		case 10:
			return PitchLetter.Bb;
		case 11:
			return PitchLetter.B;
		default:
			return PitchLetter.C;
		}
	}

	/**
	 * Reassigns the displayPitch to a pitch.
	 * 
	 * @param row - New pitch for displayPitch.
	 */
	private void updateDisplayPitch(int row) {
		displayPitch = rowToPitch(row) + "";
	}
	
	private void clearDisplayPitch() {
		displayPitch = "";
	}

	private static final long serialVersionUID = 1L;
}
