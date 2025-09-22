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
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JToggleButton;
import javax.swing.SpinnerListModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * This class represents a SongPanel that contains a songEditor and a
 * controlPanel.
 * 
 * @author Ryan Gessel
 * @version Nov 5, 2024
 */
public class SongPanel extends SketchingPanel implements ActionListener, ChangeListener {
	private static final long serialVersionUID = 1L;

	private SongEditor songEditor;
	private JPanel controlPanel;
	private JToggleButton playPauseButton;
	private JToggleButton loopButton;
	private JPanel songLengthPanel;
	private JSpinner songLengthSpinner;
	private JLabel songLengthLabel;

	/**
	 * Constructor for SongPanel Objects.
	 * 
	 * @param width  - The width of SongPanel.
	 * @param height - The height of SongPanel.
	 */
	public SongPanel(int width, int height) {
		songEditor = new SongEditor(100, 100);
		controlPanel = new JPanel();
		playPauseButton = new JToggleButton();
		loopButton = new JToggleButton();
		songLengthPanel = new JPanel();
		songLengthSpinner = new JSpinner(new SpinnerListModel(new Integer[] { 4, 8, 16, 32, 64, 128, 256, 512 }));
		songLengthLabel = new JLabel();

		Font comicSans = new Font("Chalkboard", Font.PLAIN, 20);
		GridBagConstraints constraints = new GridBagConstraints();
		constraints.insets = new Insets(10, 10, 0, 10);
		constraints.ipadx = 100;
		constraints.ipady = 10;
		constraints.fill = GridBagConstraints.HORIZONTAL;

		this.setPreferredSize(new Dimension(width, height));

		// main layout
		this.setLayout(new BorderLayout());
		this.add(songEditor, BorderLayout.CENTER);
		this.add(controlPanel, BorderLayout.WEST);

		// control panel layout
		controlPanel.setLayout(new GridBagLayout());

		// playPauseButton
		constraints.gridy = 1;
		playPauseButton.setFont(comicSans);
		playPauseButton.setText("play");
		playPauseButton.setOpaque(true);
		playPauseButton.setBackground(new Color(93, 223, 110));
		playPauseButton.setBorder(BorderFactory.createRaisedBevelBorder());
		controlPanel.add(playPauseButton, constraints);

		// loopButton
		constraints.gridy = 2;
		constraints.ipadx = 10;
		loopButton.setFont(comicSans);
		loopButton.setText("loop");
		loopButton.setOpaque(true);
		loopButton.setBorder(BorderFactory.createRaisedBevelBorder());
		controlPanel.add(loopButton, constraints);

		// songLength
		constraints.gridy = 3;
		songLengthPanel.setLayout(new BorderLayout());
		songLengthSpinner.setFont(comicSans);
		songLengthLabel.setFont(comicSans);
		songLengthSpinner.setValue(64);
		songLengthLabel.setText(" steps ");
		songLengthPanel.add(songLengthLabel, BorderLayout.EAST);
		songLengthPanel.add(songLengthSpinner, BorderLayout.CENTER);
		songLengthSpinner.setBorder(BorderFactory.createRaisedBevelBorder());
		songLengthPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		controlPanel.add(songLengthPanel, constraints);

		playPauseButton.addActionListener(this);
		loopButton.addActionListener(this);
		songLengthSpinner.addChangeListener(this);
	}

	/**
	 * Getter method for the SimpleSequencer.
	 * 
	 * @return Returns the SimpleSequencer provided by the SongEditor's getSequencer
	 *         method.
	 */
	public SimpleSequencer getSequencer() {
		return songEditor.getSequencer();
	}

	/**
	 * Setter method for the length of the songEditor and songLengthSpinner Objects.
	 * 
	 * @param length - New length to set for songEditor and songLengthSpinner.
	 */
	public void setLength(int length) {
		songEditor.setLength(length);
		try {
			songLengthSpinner.setValue(length);
		} catch (IllegalArgumentException e) {
			SpinnerListModel model = (SpinnerListModel) (songLengthSpinner.getModel());
			ArrayList<Integer> values = new ArrayList<Integer>((List<Integer>) model.getList());
			values.add(length);
			Collections.sort(values);
			model.setList(values);
			songLengthSpinner.setValue(length);
		}
	}

	/**
	 * Calls the SongEditor's setEvents method.
	 * 
	 * @param events - Array of AudioEvents to set.
	 */
	public void setEvents(BetterDynamicArray<AudioEvent> events) {
		songEditor.setEvents(events);
	}

	/**
	 * Calls the SongEditor's clear method.
	 */
	public void clear() {
		songEditor.clear();
	}

	/**
	 * Passes the list of TrackPanels along to the SongEditor by calling its
	 * setTrackList method.
	 * 
	 * @param trackList - Array of TrackPanels to set.
	 */
	public void setTrackList(BetterDynamicArray<TrackPanel> trackList) {
		songEditor.setTrackList(trackList);
	}

	/**
	 * Listens for state changes.
	 * 
	 * @param e - ChangeEvent to use.
	 */
	public void stateChanged(ChangeEvent e) {
		songEditor.setLength((int) songLengthSpinner.getValue());
	}

	/**
	 * Listens for performed actions.
	 * 
	 * @param e - ActionEvent to use.
	 */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == playPauseButton) {
			if (playPauseButton.isSelected()) {
				playPauseButton.setText("stop");
				playPauseButton.setBackground(new Color(223, 93, 93));
				play();
			} else {
				playPauseButton.setText("play");
				playPauseButton.setBackground(new Color(93, 223, 110));
				stop();
			}
		}

		if (e.getSource() == loopButton) {
			if (loopButton.isSelected()) {
				loopButton.setText("looping");
				loopButton.setBackground(new Color(223, 171, 93));
				setLoop(true);
			} else {
				loopButton.setText("loop");
				loopButton.setBackground(new Color(238, 238, 238));
				setLoop(false);
			}
		}

	}

}
