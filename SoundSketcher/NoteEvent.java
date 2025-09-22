package assign11;

/**
 * This class represents a NoteEvent.
 * 
 * @author Ryan Gessel
 * @version 10-16-2024
 */
public class NoteEvent extends AudioEvent {
	private int duration;
	private int pitch;
	private SimpleSynthesizer synth;

	/**
	 * Constructor for NoteEvent Objects.
	 * 
	 * @param time       - Time the NoteEvent occurs at.
	 * @param instrument - Name of the instrument being used.
	 * @param channel    - Channel the NoteEvent will belong to.
	 * @param duration   - Length of NoteEvent
	 * @param pitch      - Pitch of NoteEvent
	 */
	public NoteEvent(int time, String instrument, int channel, int duration, int pitch, SimpleSynthesizer synth) {
		super(time, instrument, channel);

		this.duration = duration;
		this.pitch = pitch;
		this.synth = synth;

	}

	/**
	 * Getter method for the duration.
	 * 
	 * @return integer representing the duration of NoteEvent.
	 */
	public int getDuration() {
		return duration;
	}

	/**
	 * Getter method for the pitch.
	 * 
	 * @return integer representing the pitch value of NoteEvent.
	 */
	public int getPitch() {
		return pitch;
	}

	/**
	 * Method that describes aspects of a NoteEvent Object.
	 * 
	 * @return Descriptive String in the form of "instrument"["channel", "time",
	 *         "duration", "pitch"].
	 */
	public String toString() {
		return (getName() + "[" + getChannel() + ", " + getTime() + ", " + getDuration() + ", " + getPitch() + "]");
	}

	/**
	 * Executes the NoteEvent
	 */
	public void execute() {
		synth.noteOn(getChannel(), pitch);
	}

	/**
	 * Completes the NoteEvent
	 */
	public void complete() {
		synth.noteOff(getChannel(), pitch);
	}

	/**
	 * Cancels the NoteEvent
	 */
	public void cancel() {
		synth.noteOff(getChannel(), pitch);
	}

	/**
	 * Compares two Event Objects and returns a integer based on the time the Events
	 * occur. If the times are the same, the Events are ordered in the following:
	 * ChangeEvents, NoteEvents, and TrackEvents. Note: this class has a natural
	 * ordering that is inconsistent with equals
	 * 
	 * @param other - Object that is being compared to the NoteEvent.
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
			return 0;
		} else if (other instanceof TrackEvent) {
			return -1;
		} else {
			return 1;
		}

	}
}
