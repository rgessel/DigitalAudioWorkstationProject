package assign11;

/**
 * This class represents an abstract AudioEvent.
 * 
 * @author Ryan Gessel
 * @version 10-16-2024
 */
public abstract class AudioEvent implements Comparable<AudioEvent> {
	private int time;
	private String name;
	private int channel;

	/**
	 * Constructor for AudioEvent Objects.
	 * 
	 * @param time    - Time the AudioEvent occurs at.
	 * @param name    - Name specific to the particular Event.
	 * @param channel - Channel the AudioEvent will belong to.
	 */
	public AudioEvent(int time, String name, int channel) {
		this.time = time;
		this.name = name;
		this.channel = channel;
	}

	/**
	 * Getter method for time.
	 * 
	 * @return integer representing the time the event occurs.
	 */
	public int getTime() {
		return this.time;
	}

	/**
	 * Getter method for the name.
	 * 
	 * @return String representing name of the Event.
	 */
	public String getName() {
		return this.name;
	}

	/**ß
	 * Getter method for the channel.
	 *
	 * @return integer representing channel Event occurs in.
	 */
	public int getChannel() {
		return this.channel;
	}

	/**
	 * Executes Events at a specific time.
	 */
	public abstract void execute();

	/**
	 * Instructions for after an Event is completed.
	 */
	public abstract void complete();

	/**
	 * Cancels an Event.
	 */
	public abstract void cancel();
}
