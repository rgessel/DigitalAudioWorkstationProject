package assign11;

public enum PitchLetter {
	C(0), 
	Db(1), 
	D(2), 
	Eb(3), 
	E(4), 
	F(5), 
	Gb(6), 
	G(7), 
	Ab(8), 
	A(9), 
	Bb(10), 
	B(11);
	
	final int pitchNumber;
	
	PitchLetter (int pitchNumber){
		this.pitchNumber = pitchNumber;
	}
}
