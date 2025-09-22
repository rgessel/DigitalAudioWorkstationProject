package assign11;

import java.io.File;

public class SongFileTester {
	public static void main(String[] args) {
		File myFile = new File("/Users/ryangessel/Documents/CS1420/src/assign11/songFileTest.song");
		BetterDynamicArray<TrackPanel> myTracks = new BetterDynamicArray<TrackPanel>();
		SongPanel mySong = new SongPanel(800, 800);
		
		TrackPanel t1 = new TrackPanel(1, 1, 1, new SimpleSynthesizer());
		TrackPanel t2 = new TrackPanel(2, 2, 2, new SimpleSynthesizer());
		
		t1.getSequencer().add(new NoteEvent(1, "a", 1, 1, 2, new SimpleSynthesizer()));
		t2.getSequencer().add(new NoteEvent(2, "b", 2, 2, 2, new SimpleSynthesizer()));
		
		myTracks.add(t1);
		myTracks.add(t2);
		
		mySong.setTrackList(myTracks);
		
		SongFiles.writeFile(myFile, 120, myTracks, mySong);
	}
	
	
}
