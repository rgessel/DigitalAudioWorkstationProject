package assign11;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTabbedPane;
import javax.swing.JToggleButton;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * This class represents a frame for the SoundSketcher class.
 * 
 * @author Ryan Gessel
 * @version Nov 5, 2024
 * 
 */
public class SoundSketcherFrame extends JFrame implements ActionListener, ChangeListener {
	private static final long serialVersionUID = 1L;
	private SongPanel songPanel = new SongPanel(800, 800);
	private BetterDynamicArray<TrackPanel> trackPanels = new BetterDynamicArray<TrackPanel>();
	private SimpleSynthesizer synth;

	private final int maxTracks = 16;
	private boolean addingTrack;

	private JPanel controlPanel;
	private JToggleButton playPauseButton;
	private JToggleButton loopButton;
	private JSlider tempoSlider;
	private JLabel tempoSliderLabel;
	private JPanel tempoSliderPanel;
	private JTabbedPane tracksPane;
	private JPanel mainPanel;
	private JMenuItem saveItem;
	private JMenuItem loadItem;
	private JMenu fileMenu;
	private JMenuBar menuBar;

	/**
	 * Default constructor for the SoundSketcherFrame class
	 */
	public SoundSketcherFrame() {
		controlPanel = new JPanel();
		playPauseButton = new JToggleButton();
		loopButton = new JToggleButton();
		tempoSlider = new JSlider(1, 300, 120);
		tempoSliderLabel = new JLabel();
		tempoSliderPanel = new JPanel();
		tracksPane = new JTabbedPane();
		mainPanel = new JPanel();
		synth = new SimpleSynthesizer();

		this.setPreferredSize(new Dimension(1000, 900));
		this.setTitle("Sound Sketcher");
		this.setDefaultCloseOperation(EXIT_ON_CLOSE);

		TrackPanel initialTrack = new TrackPanel(800, 800, 0, synth);
		initialTrack.setTempo(120);
		songPanel.setLength(64);

		trackPanels.add(initialTrack);
		songPanel.setTrackList(trackPanels);

		Font comicSans = new Font("Chalkboard", Font.PLAIN, 20);
		GridBagConstraints constraints = new GridBagConstraints();
		constraints.insets = new Insets(10, 10, 0, 10);
		constraints.ipadx = 10;

		// playPauseButton
		constraints.gridx = 1;
		playPauseButton.setPreferredSize(new Dimension(140, 50));
		playPauseButton.setFont(comicSans);
		playPauseButton.setText("play track");
		playPauseButton.setOpaque(true);
		playPauseButton.setBackground(new Color(93, 223, 110));
		playPauseButton.setBorder(BorderFactory.createRaisedBevelBorder());
		controlPanel.add(playPauseButton, constraints);

		// loopButton
		constraints.gridx = 2;
		loopButton.setPreferredSize(new Dimension(100, 50));
		loopButton.setFont(comicSans);
		loopButton.setText("loop");
		loopButton.setOpaque(true);
		loopButton.setBorder(BorderFactory.createRaisedBevelBorder());
		controlPanel.add(loopButton, constraints);

		// tempoSlider
		constraints.gridx = 3;
		tempoSliderLabel.setFont(comicSans);
		tempoSliderPanel.setLayout(new BorderLayout());
		tempoSlider.setBorder(BorderFactory.createRaisedBevelBorder());
		tempoSlider.setPreferredSize(new Dimension(400, 50));
		tempoSlider.setMajorTickSpacing(25);
		tempoSlider.setMinorTickSpacing(5);
		tempoSlider.setPaintTicks(true);
		tempoSliderLabel.setText(" tempo ");
		tempoSlider.setOpaque(true);
		tempoSlider.setBackground(new Color(205, 205, 255));
		tempoSliderPanel.add(tempoSlider, BorderLayout.CENTER);
		tempoSliderPanel.add(tempoSliderLabel, BorderLayout.EAST);
		tempoSliderPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		controlPanel.add(tempoSliderPanel, constraints);

		// tracksPane
		tracksPane.setFont(comicSans);
		tracksPane.addTab("Song", songPanel);
		tracksPane.addTab("Track 0", trackPanels.get(0));
		tracksPane.setBorder(BorderFactory.createEtchedBorder());

		tracksPane.addTab("Add Track", new JPanel()); // "Add Track" tab for adding tracks
		tracksPane.setSelectedIndex(1); // make the first track panel visible (0 is the song panel)
		addingTrack = false;

		// mainPanel
		mainPanel.setLayout(new BorderLayout());
		mainPanel.add(tracksPane, BorderLayout.CENTER);
		mainPanel.add(controlPanel, BorderLayout.NORTH);

		// menu
		menuBar = new JMenuBar();
		fileMenu = new JMenu("File");
		saveItem = new JMenuItem("Save");
		loadItem = new JMenuItem("Load");
		fileMenu.setFont(comicSans);
		saveItem.setFont(comicSans);
		loadItem.setFont(comicSans);
		fileMenu.add(saveItem);
		fileMenu.add(loadItem);
		menuBar.add(fileMenu);
		this.setJMenuBar(menuBar);

		loopButton.addActionListener(this);
		tempoSlider.addChangeListener(this);
		playPauseButton.addActionListener(this);
		tracksPane.addChangeListener(this);
		saveItem.addActionListener(this);
		loadItem.addActionListener(this);

		setContentPane(mainPanel);
		this.pack();
	}

	/**
	 * Adds a new track panel to the next tab if possible. This is only possible if
	 * the number of tracks is less than the maximum. If it is not possible, this
	 * has no effect.
	 */
	public void addTrack() {
		addingTrack = true;
		if (trackPanels.size() < maxTracks) {
			TrackPanel newTrack = new TrackPanel(800, 800, trackPanels.size(), synth);
			newTrack.setTempo(tempoSlider.getValue());
			newTrack.setLoop(loopButton.isSelected());
			trackPanels.add(newTrack);
			tracksPane.insertTab("Track " + (trackPanels.size() - 1), null, trackPanels.get(trackPanels.size() - 1),
					null, tracksPane.getTabCount() - 1);
		}
		tracksPane.setSelectedIndex(tracksPane.getTabCount() - 2);
		addingTrack = false;
	}

	/**
	 * Updates the tabbed pane after loading a file.
	 */
	private void updateTabs() {
		addingTrack = true;
		// remove all old tracks
		while (tracksPane.getTabCount() > 2)
			tracksPane.remove(1);
		// add all new tracks
		int trackNumber = 0;
		while (trackNumber < trackPanels.size()) {
			tracksPane.insertTab("Track " + trackNumber, null, trackPanels.get(trackNumber), null, trackNumber + 1);
			trackNumber++;
		}
		tracksPane.setSelectedIndex(1);
		addingTrack = false;
	}

	/**
	 * Setter method for the tempo in case of unexpected values.
	 * 
	 * @param newTempo - integer that represents new tempo to set.
	 */
	private void setTempoSlider(int newTempo) {
		if (newTempo < tempoSlider.getMinimum())
			tempoSlider.setMinimum(newTempo);
		if (newTempo > tempoSlider.getMaximum())
			tempoSlider.setMaximum(newTempo);
		tempoSlider.setValue(newTempo);
	}

	/**
	 * Listens for state changes.
	 * 
	 * @param e - ChangeEvent to use.
	 */
	public void stateChanged(ChangeEvent e) {
		tempoSlider.setBackground(new Color(255 - tempoSlider.getValue() / 3, 255 - tempoSlider.getValue() / 3, 255));
		if (!playPauseButton.isSelected()) {
			songPanel.setTempo(tempoSlider.getValue() * 4);
			for (int i = 0; i < trackPanels.size(); i++) {
				trackPanels.get(i).setTempo(tempoSlider.getValue() * 4);
			}
		}

		if ((e.getSource() == tracksPane) && (tracksPane.getSelectedIndex() == tracksPane.getTabCount() - 1)
				&& !addingTrack)
			addTrack();

	}

	/**
	 * Listens for performed actions.
	 * 
	 * @param e - ActionEvent to use.
	 */
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == playPauseButton) {
			if (playPauseButton.isSelected()) {
				tempoSlider.setBackground(
						new Color(255 - tempoSlider.getValue() / 3, 255 - tempoSlider.getValue() / 3, 255));
				songPanel.setTempo(tempoSlider.getValue() * 4);
				for (int i = 0; i < trackPanels.size(); i++) {
					trackPanels.get(i).setTempo(tempoSlider.getValue() * 4);
				}
				playPauseButton.setText("stop track");
				playPauseButton.setBackground(new Color(223, 93, 93));
				for (int i = 0; i < trackPanels.size(); i++) {
					trackPanels.get(i).play();
				}

			} else {
				playPauseButton.setText("play track");
				playPauseButton.setBackground(new Color(93, 223, 110));
				for (int i = 0; i < trackPanels.size(); i++) {
					trackPanels.get(i).stop();
				}
			}
		}

		if (e.getSource() == loopButton) {
			if (loopButton.isSelected()) {
				loopButton.setText("looping");
				loopButton.setBackground(new Color(223, 171, 93));
				for (int i = 0; i < trackPanels.size(); i++) {
					trackPanels.get(i).setLoop(true);
				}
			} else {
				loopButton.setText("loop");
				loopButton.setBackground(new Color(238, 238, 238));
				for (int i = 0; i < trackPanels.size(); i++) {
					trackPanels.get(i).setLoop(true);
				}
			}

		}

		if (e.getSource() == saveItem) {
			JFileChooser chooser = new JFileChooser();
			chooser.setSelectedFile(new File("mySong.song"));
			chooser.setFileFilter(new FileNameExtensionFilter("Song files", "song"));
			chooser.setDialogTitle("Select the location for the new file.");
			if (chooser.showSaveDialog(null) != JFileChooser.APPROVE_OPTION) {
				JOptionPane.showMessageDialog(null, "Save file cancelled.");
				return;
			}
			BufferedImage img = new BufferedImage(mainPanel.getWidth(), mainPanel.getHeight(),
					BufferedImage.TYPE_INT_RGB);
			mainPanel.paint(img.getGraphics());
			try {
				ImageIO.write(img, "jpg", chooser.getSelectedFile());
			} catch (IOException ex) {
				JOptionPane.showMessageDialog(null, "The drawing cannot be written to file.");
			}
			SongFiles.writeFile(chooser.getSelectedFile(), tempoSlider.getValue(), trackPanels, songPanel);
		}

		if (e.getSource() == loadItem) {
			JFileChooser chooser = new JFileChooser();
			chooser.setFileFilter(new FileNameExtensionFilter("Song files", "song"));
			if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
				setTempoSlider(SongFiles.readFile(chooser.getSelectedFile(), synth, trackPanels, songPanel, getWidth(),
						getHeight()));
				updateTabs();
			} else {
				JOptionPane.showMessageDialog(this, "Open file cancelled");
			}

		}

	}

}
