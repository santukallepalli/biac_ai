package com.biac.vehicle.fleet.entity;

import java.io.Serializable;

public class StatutoryDt implements Serializable {

	private static final long serialVersionUID = 1L;
	public int VendorID ;

    public int getVendorID() {
		return VendorID;
	}

	public void setVendorID(int vendorID) {
		VendorID = vendorID;
	}

	public String getVendorName() {
		return VendorName;
	}

	public void setVendorName(String vendorName) {
		VendorName = vendorName;
	}

	public int getNoofBusses() {
		return NoofBusses;
	}

	public void setNoofBusses(int noofBusses) {
		NoofBusses = noofBusses;
	}

	public int getValidInsureance() {
		return ValidInsureance;
	}

	public void setValidInsureance(int validInsureance) {
		ValidInsureance = validInsureance;
	}

	public int getInsureanceExpired() {
		return InsureanceExpired;
	}

	public void setInsureanceExpired(int insureanceExpired) {
		InsureanceExpired = insureanceExpired;
	}

	public int getValidRaodTax() {
		return ValidRaodTax;
	}

	public void setValidRaodTax(int validRaodTax) {
		ValidRaodTax = validRaodTax;
	}

	public int getRoadTaxExpired() {
		return RoadTaxExpired;
	}

	public void setRoadTaxExpired(int roadTaxExpired) {
		RoadTaxExpired = roadTaxExpired;
	}

	public int getValidPollution() {
		return ValidPollution;
	}

	public void setValidPollution(int validPollution) {
		ValidPollution = validPollution;
	}

	public int getPollutionExpired() {
		return PollutionExpired;
	}

	public void setPollutionExpired(int pollutionExpired) {
		PollutionExpired = pollutionExpired;
	}

	public int getValidFitness() {
		return ValidFitness;
	}

	public void setValidFitness(int validFitness) {
		ValidFitness = validFitness;
	}

	public int getFitnessExpired() {
		return FitnessExpired;
	}

	public void setFitnessExpired(int fitnessExpired) {
		FitnessExpired = fitnessExpired;
	}

	public int getValidPermit() {
		return ValidPermit;
	}

	public void setValidPermit(int validPermit) {
		ValidPermit = validPermit;
	}

	public int getPermitExpired() {
		return PermitExpired;
	}

	public void setPermitExpired(int permitExpired) {
		PermitExpired = permitExpired;
	}

	public int getOverAllScore() {
		return OverAllScore;
	}

	public void setOverAllScore(int overAllScore) {
		OverAllScore = overAllScore;
	}

	public int getDeviations() {
		return Deviations;
	}

	public void setDeviations(int deviations) {
		Deviations = deviations;
	}

	public String VendorName ;

    public int NoofBusses ;

    public int ValidInsureance ;

    public int InsureanceExpired ;

    public int ValidRaodTax ;

    public int RoadTaxExpired ;

    public int ValidPollution ;

    public int PollutionExpired ;

    public int ValidFitness ;

    public int FitnessExpired ;

    public int ValidPermit ;

    public int PermitExpired ;

    public int OverAllScore ;

    public int Deviations ;
}
