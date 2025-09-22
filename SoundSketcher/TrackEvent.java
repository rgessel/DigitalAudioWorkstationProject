package assign11;

/**
 * This class represents a TrackEvent.
 * 
 * @author Ryan Gessel
 * @version 10-16-2024
 */
public class TrackEvent extends AudioEvent {
	private int duration;
	private SimpleSequencer sequence;

	/**
	 * Constructor for trackEvent Objects.
	 * 
	 * @param time      - Time the TrackEvent occurs at.
	 * @param trackName - Name of TrackEvent.
	 * @param channel   - Channel the TrackEvent will belong to.
	 * @param duration  - Duration of TrackEvent.
	 * @param sequence  - Array of AudioEvents.
	 */
	public TrackEvent(int time, String trackName, int channel, int duration, SimpleSequencer sequence) {
		super(time, trackName, channel);

		this.duration = duration;
		this.sequence = sequence;
	}

	/**
	 * Getter method for the duration.
	 * 
	 * @return integer representing the duration of TrackEvent.
	 */
	public int getDuration() {
		return duration;
	}

	/**
	 * Getter method for the sequence.
	 * 
	 * @return Sequence array of type AudioEvent.
	 */
	public SimpleSequencer getSequence() {
		return sequence;
	}

	/**
	 * Method that describes aspects of a TrackEvent Object (driver).
	 * 
	 * @return Descriptive String in the form of "track name["channel", "time",
	 *         "duration", "length of sequence"].
	 */
	public String toString() {
		return getName() + "[" + getChannel() + ", " + getTime() + ", " + getDuration() + ", " + getSequence().getLength()
				+ "]" + toString(0, getSequence().getLength());
	}

	/**
	 * Method that describes aspects of a TrackEvent Object (recursive).
	 * 
	 * @return Descriptive String in the form of "track name["channel", "time",
	 *         "duration", "length of sequence"].
	 */
	private String toString(int index, int sequenceLength) {
		// base case
		if (sequenceLength == index)
			return "";

		// recursive case
		return "\n" + "- " + getSequence().toString() + toString(index + 1, sequenceLength);
	}

	/**
	 * Executes the TrackEvent
	 */
	public void execute() {
		getSequence().start();
	}

	/**
	 * Completes the TrackEvent
	 */
	public void complete() {
	}

	/**
	 * Calls cancel on all events in the sequence array.
	 */
	public void cancel() {
		getSequence().stop();
	}

	/**
	 * Compares two Event Objects and returns a integer based on the time the Events
	 * occur. If the times are the same, the Events are ordered in the following:
	 * ChangeEvents, NoteEvents, and TrackEvents. Note: this class has a natural
	 * ordering that is inconsistent with equals
	 * 
	 * @param other - Object that is being compared to the TrackEvent.
	 * @return integer representing the order the events should be ordered in. 1 for
	 *         after other event, -1 for before other event, and 0 for either
	 *         ordering.
	 */
	public int compareTo(AudioEvent other) {
		if (this.getTime() < other.getTime()) {
			return -1;
		} else if (this.getTime() > other.getTime()) {
			return 1;
		} else if (other instanceof ChangeEvent) {
			return 1;
		} else if (other instanceof NoteEvent) {
			return 1;
		} else if (other instanceof TrackEvent) {
			return 0;
		} else {
			return 1;
		}

	}
}
