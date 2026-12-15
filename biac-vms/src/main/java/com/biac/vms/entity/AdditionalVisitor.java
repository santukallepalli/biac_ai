package com.biac.vms.entity;

import java.io.Serializable;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.ColumnResult;
import javax.persistence.ConstructorResult;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SqlResultSetMapping;
import javax.persistence.SqlResultSetMappings;
import javax.persistence.Table;

import com.biac.vms.model.AditionalVisitorDetails;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

@Entity
@SqlResultSetMappings({
	   
	 @SqlResultSetMapping(
	            name = "AditionalVisitorDetailsmapping",
	            classes = @ConstructorResult(
	                    targetClass = AditionalVisitorDetails.class,
	                    columns = {
	                        @ColumnResult(name = "status",type = String.class),
	                        @ColumnResult(name = "AdditionalVisitorID",type = Long.class),
	                        @ColumnResult(name = "CheckIN",type = String.class),
	                        @ColumnResult(name = "CheckOut",type = String.class),
	                        @ColumnResult(name = "PersonName",type = String.class),
	                        @ColumnResult(name = "visitorId",type = Long.class),
	                        @ColumnResult(name = "unitCheckIn",type = String.class),
	                        @ColumnResult(name = "unitCheckOut",type = String.class),
	                        @ColumnResult(name = "unitStatus",type = String.class),
	                        @ColumnResult(name = "mainGateStatus",type = String.class)
	                       }))
   
})

@Table(name="ADDITIONAL_VISITOR_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "additionalVisitorId")
public class AdditionalVisitor implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="ADDITIONAL_VISITOR_ID")
	private Long additionalVisitorId;
	
	@Column(name="PERSON_NAME")
	private String personName;
	
	@Column(name="ACTUAL_CHECKIN")	
//	@Temporal(TemporalType.TIME)
	private String actualCheckIn;
	
	@Column(name="ACTUAL_CHECKOUT")
//	@Temporal(TemporalType.TIME)
	private String actualCheckOut;
	
	@Column(name = "STATUS")
	private String status;
	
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
	
//	@Column(name = "VISITOR_ID")
//	private Long visitorId;
	
//	@OneToMany(mappedBy = "additionalVisitor",cascade = CascadeType.ALL,fetch = FetchType.LAZY )
//	@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
//	private Set<VisitingDetails> visitingDetails = new HashSet<VisitingDetails>();
	
	
	@ManyToOne(cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="VISITOR_ID")
	@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"}) 
	private Visitor visitor;

	
	
//	public Set<VisitingDetails> getVisitingDetails() {
//		return visitingDetails;
//	}
//
//	public void setVisitingDetails(Set<VisitingDetails> visitingDetails) {
//		this.visitingDetails = visitingDetails;
//	}

	public Visitor getVisitor() {
		return visitor;
	}

	public void setVisitor(Visitor visitor) {
		this.visitor = visitor;
	}

	public Long getAdditionalVisitorId() {
		return additionalVisitorId;
	}

	public void setAdditionalVisitorId(Long additionalVisitorId) {
		this.additionalVisitorId = additionalVisitorId;
	}

	public String getPersonName() {
		return personName;
	}

	public void setPersonName(String personName) {
		this.personName = personName;
	}


	public String getActualCheckIn() {
		return actualCheckIn;
	}

	public void setActualCheckIn(String actualCheckIn) {
		this.actualCheckIn = actualCheckIn;
	}

	public String getActualCheckOut() {
		return actualCheckOut;
	}

	public void setActualCheckOut(String actualCheckOut) {
		this.actualCheckOut = actualCheckOut;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}
	
	

//	public Long getVisitorId() {
//		return visitorId;
//	}
//
//	public void setVisitorId(Long visitorId) {
//		this.visitorId = visitorId;
//	}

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
		result = prime * result + ((actualCheckIn == null) ? 0 : actualCheckIn.hashCode());
		result = prime * result + ((actualCheckOut == null) ? 0 : actualCheckOut.hashCode());
		result = prime * result + ((additionalVisitorId == null) ? 0 : additionalVisitorId.hashCode());
		result = prime * result + ((personName == null) ? 0 : personName.hashCode());
		result = prime * result + ((status == null) ? 0 : status.hashCode());
		result = prime * result + ((unitCheckIn == null) ? 0 : unitCheckIn.hashCode());
		result = prime * result + ((unitCheckOut == null) ? 0 : unitCheckOut.hashCode());
		result = prime * result + ((unitStatus == null) ? 0 : unitStatus.hashCode());
		result = prime * result + ((mainGateStatus == null) ? 0 : mainGateStatus.hashCode());
		result = prime * result + ((remarks == null) ? 0 : remarks.hashCode());
//		result = prime * result + ((visitorId == null) ? 0 : visitorId.hashCode());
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
		AdditionalVisitor other = (AdditionalVisitor) obj;
		if (actualCheckIn == null) {
			if (other.actualCheckIn != null)
				return false;
		} else if (!actualCheckIn.equals(other.actualCheckIn))
			return false;
		if (actualCheckOut == null) {
			if (other.actualCheckOut != null)
				return false;
		} else if (!actualCheckOut.equals(other.actualCheckOut))
			return false;
		if (additionalVisitorId == null) {
			if (other.additionalVisitorId != null)
				return false;
		} else if (!additionalVisitorId.equals(other.additionalVisitorId))
			return false;
		if (personName == null) {
			if (other.personName != null)
				return false;
		} else if (!personName.equals(other.personName))
			return false;
		if (status == null) {
			if (other.status != null)
				return false;
		} else if (!status.equals(other.status))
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
	
//		if (visitorId == null) {
//			if (other.visitorId != null)
//				return false;
//		} else if (!visitorId.equals(other.visitorId))
//			return false;
		return true;
	}

	@Override
	public String toString() {
		return "AdditionalVisitor [additionalVisitorId=" + additionalVisitorId + ", personName=" + personName
				+ ", actualCheckIn=" + actualCheckIn + ", actualCheckOut=" + actualCheckOut + ", status=" + status
				+  ",unitCheckIn="+ unitCheckIn +",unitCheckOut="+ unitCheckOut +","
						+ "unitStatus="+ unitStatus +",mainGateStatus="+ mainGateStatus +",remarks="+ remarks +"]";
	}

	
}
