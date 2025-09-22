package assign11;

/**
 * This class represents a ChangeEvent.
 * 
 * @author Ryan Gessel
 * @version 10-16-2024
 */
public class ChangeEvent extends AudioEvent {
	private int value;
	private SimpleSynthesizer synth;

	/**
	 * Constructor for ChangeEvent Objects.
	 * 
	 * @param time    - Time the AudioEvent occurs at.
	 * @param type    - Specific to the particular Event.
	 * @param channel - Channel the AudioEvent will belong to.
	 * @param value   - New value for property being changed.
	 */
	public ChangeEvent(int time, String type, int channel, int value, SimpleSynthesizer synth) {
		super(time, type, channel);
		
		this.synth = synth;
		this.value = value;
	}

	/**
	 * Getter method for the value of ChangeEvent Object.
	 * 
	 * @return integer value of ChangeEvent.
	 */
	public int getValue() {
		return value;
	}

	/**
	 * Method that describes aspects of a ChangeEvent Object.
	 * 
	 * @return Descriptive String in the form of "type"["channel", "time", "value"].
	 */
	public String toString() {
		return (getName() + "[" + getChannel() + ", " + getTime() + ", " + getValue() + "]");
	}

	/**
	 * Executes the ChangeEvent
	 */
	public void execute() {
	}

	/**
	 * Completes the ChangeEvent
	 */
	public void complete() {
	}

	/**
	 * Cancels the ChangeEvent
	 */
	public void cancel() {
	}

	/**
	 * Compares two Event Objects and returns a integer based on the time the Events
	 * occur. If the times are the same, the Events are ordered in the following:
	 * ChangeEvents, NoteEvents, and TrackEvents. Note: this class has a natural
	 * ordering that is inconsistent with equals
	 * 
	 * @param other - Object that is being compared to the ChangeEvent.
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
			return 0;
		} else if (other instanceof NoteEvent) {
			return -1;
		} else if (other instanceof TrackEvent) {
			return -1;
		} else {
			return 1;
		}

	}
}
