package com.biac.vms.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

@Entity
@Table(name="VISITING_SCHEDULE_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "visitingScheduleId")
public class VisitingSchedule implements Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 4346817070629226934L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="VISITING_SCHEDULE_ID")
	private Long visitingScheduleId;
	
	@Column(name="IS_MULTIPLE_DAYS")
	private String isMultipleDays;
	
	@Column(name="IS_APPROVED")
	private String isApproved;
	
	@Column(name="REASON")
	private String reason;
	
	@Column(name="START_DATE")
	@JsonFormat(pattern="yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	private Date startDate;
	
	@Column(name="END_DATE")
	@JsonFormat(pattern="yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	private Date endDate;
	
	@Column(name="START_TIME_OF_DAY")
//	@Temporal(TemporalType.TIME)
	private String startTimeOfDay;
	
	@Column(name="END_TIME_OF_DAY")
//	@Temporal(TemporalType.TIME)
	private String endTimeOfDay;
	
	@Column(name="OTP")
	private Integer otp;
	
	@Column(name="IS_MULTIPLE_TIMES")
	private String isMultipleTimes;
	
	@Column(name="FROM_TIME")
	private String fromTime;
	
	@Column(name="TO_TIME")
	private String toTime;
	
	@Column(name="IS_ACTIVE")
	private String isActive;
	
	@Column(name="UNIT_CHECKIN")
	private String unitCheckIn;
	
	@Column(name="UNIT_CHECKOUT")
	private String unitCheckOut;
	
	@Column(name="UNIT_STATUS")
	private String unitStatus;
	
	@Column(name="MAINGATE_STATUS")
	private String mainGateStatus;

	@Column(name="REMARKS")
	private String remarks;
	
	@ManyToOne(cascade = CascadeType.ALL)
	@JoinColumn(name="VISITING_DETAILS_ID", referencedColumnName="VISITING_DETAILS_ID")
	@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
	private VisitingDetails visitingDetails;


	/*
	 * @ManyToOne(cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	 * 
	 * @JoinColumn(name="VISITOR_ID") private Visitor visitor;
	 * 
	 * public Visitor getVisitor() { return visitor; }
	 * 
	 * 
	 * public void setVisitor(Visitor visitor) { this.visitor = visitor; }
	 * 
	 */
	public Long getVisitingScheduleId() {
		return visitingScheduleId;
	}


	public void setVisitingScheduleId(Long visitingScheduleId) {
		this.visitingScheduleId = visitingScheduleId;
	}


	public String getIsMultipleDays() {
		return isMultipleDays;
	}


	public void setIsMultipleDays(String isMultipleDays) {
		this.isMultipleDays = isMultipleDays;
	}


	public String getIsApproved() {
		return isApproved;
	}


	public void setIsApproved(String isApproved) {
		this.isApproved = isApproved;
	}


	public String getReason() {
		return reason;
	}


	public void setReason(String reason) {
		this.reason = reason;
	}


	public Date getStartDate() {
		return startDate;
	}


	public void setStartDate(Date startDate) {
		this.startDate = startDate;
	}


	public Date getEndDate() {
		return endDate;
	}


	public void setEndDate(Date endDate) {
		this.endDate = endDate;
	}




	public String getStartTimeOfDay() {
		return startTimeOfDay;
	}


	public void setStartTimeOfDay(String startTimeOfDay) {
		this.startTimeOfDay = startTimeOfDay;
	}


	public String getEndTimeOfDay() {
		return endTimeOfDay;
	}


	public void setEndTimeOfDay(String endTimeOfDay) {
		this.endTimeOfDay = endTimeOfDay;
	}


	public VisitingDetails getVisitingDetails() {
		return visitingDetails;
	}


	public void setVisitingDetails(VisitingDetails visitingDetails) {
		this.visitingDetails = visitingDetails;
	}


	public Integer getOtp() {
		return otp;
	}


	public void setOtp(Integer otp) {
		this.otp = otp;
	}


	public String getIsMultipleTimes() {
		return isMultipleTimes;
	}


	public void setIsMultipleTimes(String isMultipleTimes) {
		this.isMultipleTimes = isMultipleTimes;
	}

	
	public String getFromTime() {
		return fromTime;
	}


	public void setFromTime(String fromTime) {
		this.fromTime = fromTime;
	}


	public String getToTime() {
		return toTime;
	}


	public void setToTime(String toTime) {
		this.toTime = toTime;
	}


	public String getIsActive() {
		return isActive;
	}


	public void setIsActive(String isActive) {
		this.isActive = isActive;
	}
	
	
	public String getUnitCheckIn() {
		return unitCheckIn;
	}

	public void setUnitCheckIn(String unitCheckIn) {
		this.unitCheckIn = unitCheckIn;
	}

	public String getUnitCheckOut() {
		return unitCheckOut;
	}

	public void setUnitCheckOut(String unitCheckOut) {
		this.unitCheckOut = unitCheckOut;
	}

	public String getUnitStatus() {
		return unitStatus;
	}

	public void setUnitStatus(String unitStatus) {
		this.unitStatus = unitStatus;
	}

	public String getMainGateStatus() {
		return mainGateStatus;
	}

	public void setMainGateStatus(String mainGateStatus) {
		this.mainGateStatus = mainGateStatus;
	}
	
	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}



	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((endDate == null) ? 0 : endDate.hashCode());
		result = prime * result + ((endTimeOfDay == null) ? 0 : endTimeOfDay.hashCode());
		result = prime * result + ((fromTime == null) ? 0 : fromTime.hashCode());
		result = prime * result + ((isActive == null) ? 0 : isActive.hashCode());
		result = prime * result + ((isApproved == null) ? 0 : isApproved.hashCode());
		result = prime * result + ((isMultipleDays == null) ? 0 : isMultipleDays.hashCode());
		result = prime * result + ((isMultipleTimes == null) ? 0 : isMultipleTimes.hashCode());
		result = prime * result + ((otp == null) ? 0 : otp.hashCode());
		result = prime * result + ((reason == null) ? 0 : reason.hashCode());
		result = prime * result + ((startDate == null) ? 0 : startDate.hashCode());
		result = prime * result + ((startTimeOfDay == null) ? 0 : startTimeOfDay.hashCode());
		result = prime * result + ((toTime == null) ? 0 : toTime.hashCode());
		result = prime * result + ((visitingScheduleId == null) ? 0 : visitingScheduleId.hashCode());
		
		result = prime * result + ((unitCheckIn == null) ? 0 : unitCheckIn.hashCode());
		result = prime * result + ((unitCheckOut == null) ? 0 : unitCheckOut.hashCode());
		result = prime * result + ((unitStatus == null) ? 0 : unitStatus.hashCode());
		result = prime * result + ((mainGateStatus == null) ? 0 : mainGateStatus.hashCode());
		result = prime * result + ((remarks == null) ? 0 : remarks.hashCode());
		return result;
	}


	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		VisitingSchedule other = (VisitingSchedule) obj;
		if (endDate == null) {
			if (other.endDate != null)
				return false;
		} else if (!endDate.equals(other.endDate))
			return false;
		if (endTimeOfDay == null) {
			if (other.endTimeOfDay != null)
				return false;
		} else if (!endTimeOfDay.equals(other.endTimeOfDay))
			return false;
		if (fromTime == null) {
			if (other.fromTime != null)
				return false;
		} else if (!fromTime.equals(other.fromTime))
			return false;
		if (isActive == null) {
			if (other.isActive != null)
				return false;
		} else if (!isActive.equals(other.isActive))
			return false;
		if (isApproved == null) {
			if (other.isApproved != null)
				return false;
		} else if (!isApproved.equals(other.isApproved))
			return false;
		if (isMultipleDays == null) {
			if (other.isMultipleDays != null)
				return false;
		} else if (!isMultipleDays.equals(other.isMultipleDays))
			return false;
		if (isMultipleTimes == null) {
			if (other.isMultipleTimes != null)
				return false;
		} else if (!isMultipleTimes.equals(other.isMultipleTimes))
			return false;
		if (otp == null) {
			if (other.otp != null)
				return false;
		} else if (!otp.equals(other.otp))
			return false;
		if (reason == null) {
			if (other.reason != null)
				return false;
		} else if (!reason.equals(other.reason))
			return false;
		if (startDate == null) {
			if (other.startDate != null)
				return false;
		} else if (!startDate.equals(other.startDate))
			return false;
		if (startTimeOfDay == null) {
			if (other.startTimeOfDay != null)
				return false;
		} else if (!startTimeOfDay.equals(other.startTimeOfDay))
			return false;
		if (toTime == null) {
			if (other.toTime != null)
				return false;
		} else if (!toTime.equals(other.toTime))
			return false;
		if (visitingScheduleId == null) {
			if (other.visitingScheduleId != null)
				return false;
		} else if (!visitingScheduleId.equals(other.visitingScheduleId))
			return false;
		
		if (unitCheckIn == null) {
			if (other.unitCheckIn != null)
				return false;
		} else if (!unitCheckIn.equals(other.unitCheckIn))
			return false;
	
		if (unitCheckOut == null) {
			if (other.unitCheckOut != null)
				return false;
		} else if (!unitCheckOut.equals(other.unitCheckOut))
			return false;
	
		if (unitStatus == null) {
			if (other.unitStatus != null)
				return false;
		} else if (!unitStatus.equals(other.unitStatus))
			return false;
	
		if (mainGateStatus == null) {
			if (other.mainGateStatus != null)
				return false;
		} else if (!mainGateStatus.equals(other.mainGateStatus))
			return false;
		
		if (remarks == null) {
			if (other.remarks != null)
				return false;
		} else if (!remarks.equals(other.remarks))
			return false;
	
		return true;
	}


	@Override
	public String toString() {
		return "VisitingSchedule [visitingScheduleId=" + visitingScheduleId + ", isMultipleDays=" + isMultipleDays
				+ ", isApproved=" + isApproved + ", reason=" + reason + ", startDate=" + startDate + ", endDate="
				+ endDate + ", startTimeOfDay=" + startTimeOfDay + ", endTimeOfDay=" + endTimeOfDay + ", otp=" + otp
				+ ", isMultipleTimes=" + isMultipleTimes + ", fromTime=" + fromTime + ", toTime=" + toTime
				+ ", isActive=" + isActive + ",unitCheckIn="+ unitCheckIn +","
						+ "unitCheckOut="+ unitCheckOut +",unitStatus="+ unitStatus +",mainGateStatus="+ mainGateStatus +",remarks="+ remarks +"]";
	}


}
