package bus.java;

public class Bus {
	private int busNo;
	private boolean ac;
	private int capacity;
	
	Bus(int no, boolean ac, int cap, String name, long num){
		this.busNo = no;
		this.ac = ac;
		this.capacity = cap;
	}
	
	public int getCapacity() { 
		return capacity;
	}
	
	public int getBusNo() { 
		return busNo;
	}
	
	public boolean isAc() { 
		return ac;
	}
	
	public void setCapacity(int cap) {
		capacity = cap;
	}
	
	public void setBusNo(int no) {
		busNo = no;
	}
	
	public void setAc(boolean val) {
		ac = val;
	}
	
}
