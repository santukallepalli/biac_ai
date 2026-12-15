package com.biac.vehicle.fleet.model;

import java.util.List;



public class MRAGSplitList {
	
	private List<MRAGPrecen> Red;
	
	private List<MRAGPrecen> Ambergran;
	
	private List<MRAGPrecen> Green;

	public List<MRAGPrecen> getRed() {
		return Red;
	}

	public void setRed(List<MRAGPrecen> red) {
		Red = red;
	}

	public List<MRAGPrecen> getAmbergran() {
		return Ambergran;
	}

	public void setAmbergran(List<MRAGPrecen> ambergran) {
		Ambergran = ambergran;
	}

	public List<MRAGPrecen> getGreen() {
		return Green;
	}

	public void setGreen(List<MRAGPrecen> green) {
		Green = green;
	}

}
