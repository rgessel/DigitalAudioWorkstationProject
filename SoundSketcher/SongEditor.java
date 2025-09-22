package assign11;

import java.awt.Color;
import java.awt.Graphics;

/**
 * This class represents an editor for a sequence of tracks.
 * 
 * @author Ryan Gessel
 * @version Nov 13, 2024
 */
public class SongEditor extends GridCanvas {
	private SimpleSequencer sequence;
	private BetterDynamicArray<TrackPanel> trackPanels;
	private int width, currentTrack;

	public SongEditor(int width, int height) {
		super(width, height, 1, 32, 5, 8);

		sequence = new SimpleSequencer(16);

		addMouseListener(this);
		addMouseMotionListener(this);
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
			addCell(((TrackEvent) newEvents.get(i)).getChannel(), ((TrackEvent) newEvents.get(i)).getTime(), 1,
					((TrackEvent) newEvents.get(i)).getDuration());
		}

		sequence.updateSequence(newEvents);
	}

	/**
	 * Setter method for the TrackPanel Array.
	 * 
	 * @param trackList - New TrackPanel Array to set.
	 */
	public void setTrackList(BetterDynamicArray<TrackPanel> trackList) {
		this.trackPanels = trackList;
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

		// rows
		setRows(trackPanels.size());

		// time
		g.setColor(Color.BLUE);
		g.fillRect((int) (sequence.getElapsedTime() * getWidth() / sequence.getLength()), 0, 3, getHeight());

		repaint();
	}

	/**
	 * Sets the current trackNumber to the row value of the cell.
	 * 
	 * @param row     - Row that determines pitch value.
	 * @param col     - Unused.
	 * @param rowSpan - Unused.
	 * @param colSpan - Unused.
	 */
	public void onCellPressed(int row, int col, int rowSpan, int colSpan) {
		currentTrack = row;
		setRestrictions(1, trackPanels.get(currentTrack).getSequencer().getLength());
	}

	/**
	 * Updates the restrictions when the track is moved.
	 * 
	 * @param row     - Row that determines pitch value.
	 * @param col     - Unused.
	 * @param rowSpan - Unused.
	 * @param colSpan - Unused.
	 */
	public void onCellDragged(int row, int col, int rowSpan, int colSpan) {
		if (row != currentTrack) {
			setRestrictions(1, trackPanels.get(currentTrack).getSequencer().getLength());
		}
	}

	/**
	 * Constructs a new TrackEvent object.
	 * 
	 * @param row     - Unused.
	 * @param col     - Column that determines time.
	 * @param rowSpan - Unused.
	 * @param colSpan - Span that determines duration.
	 */
	public void onCellReleased(int row, int col, int rowSpan, int colSpan) {
		TrackEvent newTrackEvent = new TrackEvent(col, "track:" + currentTrack, currentTrack, colSpan,
				trackPanels.get(currentTrack).getSequencer());
		sequence.add(newTrackEvent);
	}

	/**
	 * Removes the TrackEvent
	 * 
	 * @param row - The row where NoteEvent is removed.
	 * @param col - The column where NoteEvent is removed.
	 */
	public void onCellRemoved(int row, int col) {
		for (AudioEvent event : sequence) {
			if (event instanceof TrackEvent && event.getChannel() == row && event.getTime() == col) {
				sequence.remove(event);
			}
		}
	}

	private static final long serialVersionUID = 1L;
}
