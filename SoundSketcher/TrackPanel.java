package assign11;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JToggleButton;
import javax.swing.SpinnerListModel;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * This class represents a TrackPanel that contains a trackEditor and a
 * controlPanel.
 * 
 * @author Ryan Gessel
 * @version Nov 6, 2024
 */
public class TrackPanel extends SketchingPanel implements ActionListener, ChangeListener {
	private static final long serialVersionUID = 1L;
	private TrackEditor trackEditor;
	private JPanel controlPanel;
	private JToggleButton muteButton;
	private JSpinner trackLengthSpinner;
	private JPanel trackLengthPanel;
	private JSlider volumeSlider;
	private JComboBox<String> instrumentList;
	private JLabel trackLengthLabel;
	private JLabel volumeSliderLabel;
	private JPanel volumeSliderPanel;
	private JButton clearButton;
	private JComboBox<String> chordList;

	private int trackNumber;
	private int instrumentNumber;

	/**
	 * Constructor for TrackPanel Objects.
	 * 
	 * @param width       - The width of TrackPanel.
	 * @param height      - The height of TrackPanel.
	 * @param trackNumber - The id of the track to show up in the editor.
	 */
	public TrackPanel(int width, int height, int trackNumber, SimpleSynthesizer synth) {
		trackEditor = new TrackEditor(100, 100, trackNumber, synth, "none");
		controlPanel = new JPanel();
		muteButton = new JToggleButton();
		trackLengthSpinner = new JSpinner(new SpinnerListModel(new Integer[] { 4, 8, 16, 32, 64, 128, 256, 512 }));
		trackLengthPanel = new JPanel();
		volumeSlider = new JSlider(SwingConstants.VERTICAL, 0, 127, trackEditor.getVolume());
		instrumentList = new JComboBox<String>(trackEditor.getInstrumentNames());
		trackLengthLabel = new JLabel();
		volumeSliderLabel = new JLabel();
		volumeSliderPanel = new JPanel();
		clearButton = new JButton();

		String[] chords = new String[] { "none", "minor", "major", "augmented", "diminished", "major7", "dominant7", "minor7", "half-diminished", "diminished7", "stacked4ths"};
		chordList = new JComboBox<String>(chords);

		Font comicSans = new Font("Chalkboard", Font.PLAIN, 20);
		GridBagConstraints constraints = new GridBagConstraints();
		constraints.insets = new Insets(10, 10, 0, 10);
		constraints.ipadx = 10;
		constraints.ipady = 10;
		constraints.fill = GridBagConstraints.HORIZONTAL;

		this.setPreferredSize(new Dimension(width, height));
		this.trackNumber = trackNumber;

		// main layout
		this.setLayout(new BorderLayout());
		this.add(trackEditor, BorderLayout.CENTER);
		this.add(controlPanel, BorderLayout.WEST);

		// control panel layout
		controlPanel.setLayout(new GridBagLayout());

		// clearButton
		constraints.gridy = 0;
		clearButton.setFont(comicSans);
		clearButton.setText("clear");
		clearButton.setOpaque(true);
		clearButton.setBorder(BorderFactory.createRaisedBevelBorder());
		controlPanel.add(clearButton, constraints);

		// muteButton
		constraints.gridy = 1;
		muteButton.setFont(comicSans);
		muteButton.setText("mute");
		muteButton.setOpaque(true);
		muteButton.setBorder(BorderFactory.createRaisedBevelBorder());
		muteButton.setOpaque(true);
		controlPanel.add(muteButton, constraints);

		// trackLength
		constraints.gridy = 2;
		trackLengthPanel.setLayout(new BorderLayout());
		trackLengthSpinner.setFont(comicSans);
		trackLengthSpinner.setValue(16);
		trackLengthLabel.setFont(new Font("Chalkboard", Font.PLAIN, 15));
		trackLengthLabel.setText(" steps ");
		trackLengthPanel.add(trackLengthLabel, BorderLayout.EAST);
		trackLengthPanel.add(trackLengthSpinner, BorderLayout.CENTER);
		trackLengthSpinner.setBorder(BorderFactory.createRaisedBevelBorder());
		trackLengthPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		controlPanel.add(trackLengthPanel, constraints);

		// volumeSlider
		constraints.gridy = 3;
		volumeSliderLabel.setFont(comicSans);
		volumeSliderPanel.setLayout(new BorderLayout());
		volumeSlider.setBorder(BorderFactory.createRaisedBevelBorder());
		volumeSlider.setPreferredSize(new Dimension(40, 400));
		volumeSlider.setMajorTickSpacing(12);
		volumeSlider.setMinorTickSpacing(1);
		volumeSlider.setPaintTicks(true);
		volumeSliderLabel.setText("       	 volume");
		volumeSlider.setOpaque(true);
		volumeSlider.setBackground(new Color(255, 155, 125));
		volumeSliderPanel.add(volumeSlider, BorderLayout.SOUTH);
		volumeSliderPanel.add(volumeSliderLabel, BorderLayout.CENTER);
		volumeSliderPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		controlPanel.add(volumeSliderPanel, constraints);

		// instrumentList
		constraints.gridy = 4;
		constraints.ipady = 20;
		instrumentList.setFont(new Font("Chalkboard", Font.PLAIN, 15));
		instrumentList.setBorder(BorderFactory.createLoweredBevelBorder());
		controlPanel.add(instrumentList, constraints);

		// chordList
		constraints.gridy = 5;
		constraints.ipady = 20;
		chordList.setFont(new Font("Chalkboard", Font.PLAIN, 15));
		chordList.setBorder(BorderFactory.createLoweredBevelBorder());
		controlPanel.add(chordList, constraints);

		trackLengthSpinner.addChangeListener(this);
		volumeSlider.addChangeListener(this);
		muteButton.addActionListener(this);
		instrumentList.addActionListener(this);
		clearButton.addActionListener(this);
		chordList.addActionListener(this);
	}

	/**
	 * Calls TrackEditor's getVolume method.
	 * 
	 * @return The result of the getVolume method.
	 */
	public int getVolume() {
		return trackEditor.getVolume();
	}

	/**
	 * Sets the value of the volume slider by passing the volume to TrackEditor's
	 * setVolume method.
	 * 
	 * @param volume - New volume to set for volumeSlider.
	 */
	public void setVolume(int volume) {
		trackEditor.setVolume(volume);
	}

	/**
	 * Getter method for the instrument number.
	 * 
	 * @return The instrument number.
	 */
	public int getInstrument() {
		return this.instrumentNumber;
	}

	/**
	 * Setter method for the instrument number.
	 * 
	 * @param instrument - New instrument number to set.
	 */
	public void setInstrument(int instrument) {
		this.instrumentNumber = instrument;
		instrumentList.setSelectedIndex(instrument);
		trackEditor.setInstrument(instrument);
	}

	/**
	 * Getter method for the SimpleSequencer.
	 * 
	 * @return - Returns the SimpleSequencer provided by the TrackEditor's
	 *         getSequencer method.
	 */
	public SimpleSequencer getSequencer() {
		return trackEditor.getSequencer();
	}

	/**
	 * Setter method for the length of the trackEditor and trackLengthSpinner
	 * Objects.
	 * 
	 * @param length - New length to set for trackEditor and trackLengthSpinner.
	 */
	public void setLength(int length) {
		trackEditor.setLength(length);
		try {
			trackLengthSpinner.setValue(length);
		} catch (IllegalArgumentException e) {
			SpinnerListModel model = (SpinnerListModel) (trackLengthSpinner.getModel());
			ArrayList<Integer> values = new ArrayList<Integer>((List<Integer>) model.getList());
			values.add(length);
			Collections.sort(values);
			model.setList(values);
			trackLengthSpinner.setValue(length);
		}
	}

	/**
	 * Calls the TrackEditor's setEvents method.
	 * 
	 * @param events - Array of AudioEvents to set.
	 */
	public void setEvents(BetterDynamicArray<AudioEvent> events) {
		trackEditor.setEvents(events);
	}

	/**
	 * Calls the TrackEditor's clear method.
	 */
	public void clear() {
		trackEditor.clear();
	}

	/**
	 * Listens for state changes.
	 * 
	 * @param e - ChangeEvent to use.
	 */
	public void stateChanged(ChangeEvent e) {
		if (e.getSource() == trackLengthSpinner) {
			trackEditor.setLength((int) trackLengthSpinner.getValue());
		}

		if (e.getSource() == volumeSlider) {
			trackEditor.setVolume((int) volumeSlider.getValue());
			volumeSlider.setBackground(new Color(255, 255 - volumeSlider.getValue(), 255 - volumeSlider.getValue()));
		}
	}

	/**
	 * Listens for performed actions.
	 * 
	 * @param e - ActionEvent to use.
	 */
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == clearButton) {
			trackEditor.clear();
		}

		if (e.getSource() == muteButton) {
			if (muteButton.isSelected()) {
				muteButton.setText("unmute");
				muteButton.setBackground(new Color(136, 149, 238));
				trackEditor.setMute(true);
			} else {
				muteButton.setText("mute");
				muteButton.setBackground(new Color(238, 238, 238));
				trackEditor.setMute(false);
			}
		}

		if (e.getSource() == instrumentList) {
			trackEditor.setInstrument(instrumentList.getSelectedIndex());
			requestFocus();
		}

		if (e.getSource() == chordList) {
			trackEditor.setChordType(chordList.getItemAt(chordList.getSelectedIndex()));
			requestFocus();
		}

	}
}
