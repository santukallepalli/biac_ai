package com.biac.vehicle.fleet.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.fasterxml.jackson.annotation.JsonFormat;

@Entity
@Table(name="tblEvents")
public class VehicleEvents implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="IdAutoEvents")
	private int IdAutoEvents;
	
	@Column(name="IdEmpSlot")
	private int IdEmpSlot;
	
	@Column(name="tDesc")
	private String tDesc;

//	@JsonFormat(pattern="yyyy-MM-dd")
//	@Temporal(TemporalType.DATE)
	@Column(name="dtEventReal")
	private String dtEventReal;
	
	@Column(name="IdReader")
	private int IdReader;
	
	@Column(name="IdDoor")
	private int IdDoor;
	
	@Column(name="IdPanel")
	private int IdPanel;
	
	@Column(name="iEventType")
	private int iEventType;
	
	@Column(name="iEventSubType")
	private int iEventSubType;
	
	@Column(name="iEventSource")
	private int iEventSource;
	
	@Column(name="IdCardSlot")
	private int IdCardSlot;
	
	@Column(name="eAlarmHandler")
	private int eAlarmHandler;
	
	@Column(name="bCameraPopup")
	private  Boolean bCameraPopup;
	
//	@JsonFormat(pattern="yyyy-MM-dd")
//	@Temporal(TemporalType.DATE)
	@Column(name="dtEventUpload")
	private String dtEventUpload;
	
	@Column(name="IdEmpNum")
	private int IdEmpNum;
	
	@Column(name="iEventNum")
	private int iEventNum;
	
	@Column(name="IdInput")
	private int IdInput;
	
	@Column(name="IdOutput")
	private int IdOutput;
	
	@Column(name="iSiteCode")
	private int iSiteCode;
	
	@Column(name="iCardCode")
	private String iCardCode;
	
	@Column(name="tFullName")
	private String tFullName;
	
	@Column(name="CameraId")
	private int CameraId;
	
	@Column(name="wCarParkingSubGroup")
	private int wCarParkingSubGroup;
	
	@Column(name="iSiteCodeInt")
	private int iSiteCodeInt;
	
	@Column(name="TerminalId")
	private int TerminalId;
	
	@Column(name="REMARKS")
	private String remarks;

	public int getIdAutoEvents() {
		return IdAutoEvents;
	}

	public void setIdAutoEvents(int idAutoEvents) {
		IdAutoEvents = idAutoEvents;
	}

	public int getIdEmpSlot() {
		return IdEmpSlot;
	}

	public void setIdEmpSlot(int idEmpSlot) {
		IdEmpSlot = idEmpSlot;
	}

	public String gettDesc() {
		return tDesc;
	}

	public void settDesc(String tDesc) {
		this.tDesc = tDesc;
	}

	public String getDtEventReal() {
		return dtEventReal;
	}

	public void setDtEventReal(String dtEventReal) {
		this.dtEventReal = dtEventReal;
	}

	public int getIdReader() {
		return IdReader;
	}

	public void setIdReader(int idReader) {
		IdReader = idReader;
	}

	public int getIdDoor() {
		return IdDoor;
	}

	public void setIdDoor(int idDoor) {
		IdDoor = idDoor;
	}

	public int getIdPanel() {
		return IdPanel;
	}

	public void setIdPanel(int idPanel) {
		IdPanel = idPanel;
	}

	public int getiEventType() {
		return iEventType;
	}

	public void setiEventType(int iEventType) {
		this.iEventType = iEventType;
	}

	public int getiEventSubType() {
		return iEventSubType;
	}

	public void setiEventSubType(int iEventSubType) {
		this.iEventSubType = iEventSubType;
	}

	public int getiEventSource() {
		return iEventSource;
	}

	public void setiEventSource(int iEventSource) {
		this.iEventSource = iEventSource;
	}

	public int getIdCardSlot() {
		return IdCardSlot;
	}

	public void setIdCardSlot(int idCardSlot) {
		IdCardSlot = idCardSlot;
	}

	public int geteAlarmHandler() {
		return eAlarmHandler;
	}

	public void seteAlarmHandler(int eAlarmHandler) {
		this.eAlarmHandler = eAlarmHandler;
	}

	public Boolean getbCameraPopup() {
		return bCameraPopup;
	}

	public void setbCameraPopup(Boolean bCameraPopup) {
		this.bCameraPopup = bCameraPopup;
	}

	public String getDtEventUpload() {
		return dtEventUpload;
	}

	public void setDtEventUpload(String dtEventUpload) {
		this.dtEventUpload = dtEventUpload;
	}

	public int getIdEmpNum() {
		return IdEmpNum;
	}

	public void setIdEmpNum(int idEmpNum) {
		IdEmpNum = idEmpNum;
	}

	public int getiEventNum() {
		return iEventNum;
	}

	public void setiEventNum(int iEventNum) {
		this.iEventNum = iEventNum;
	}

	public int getIdInput() {
		return IdInput;
	}

	public void setIdInput(int idInput) {
		IdInput = idInput;
	}

	public int getIdOutput() {
		return IdOutput;
	}

	public void setIdOutput(int idOutput) {
		IdOutput = idOutput;
	}

	public int getiSiteCode() {
		return iSiteCode;
	}

	public void setiSiteCode(int iSiteCode) {
		this.iSiteCode = iSiteCode;
	}

	public String getiCardCode() {
		return iCardCode;
	}

	public void setiCardCode(String iCardCode) {
		this.iCardCode = iCardCode;
	}

	public String gettFullName() {
		return tFullName;
	}

	public void settFullName(String tFullName) {
		this.tFullName = tFullName;
	}

	public int getCameraId() {
		return CameraId;
	}

	public void setCameraId(int cameraId) {
		CameraId = cameraId;
	}

	public int getwCarParkingSubGroup() {
		return wCarParkingSubGroup;
	}

	public void setwCarParkingSubGroup(int wCarParkingSubGroup) {
		this.wCarParkingSubGroup = wCarParkingSubGroup;
	}

	public int getiSiteCodeInt() {
		return iSiteCodeInt;
	}

	public void setiSiteCodeInt(int iSiteCodeInt) {
		this.iSiteCodeInt = iSiteCodeInt;
	}

	public int getTerminalId() {
		return TerminalId;
	}

	public void setTerminalId(int terminalId) {
		TerminalId = terminalId;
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
		result = prime * result + CameraId;
		result = prime * result + IdAutoEvents;
		result = prime * result + IdCardSlot;
		result = prime * result + IdDoor;
		result = prime * result + IdEmpNum;
		result = prime * result + IdEmpSlot;
		result = prime * result + IdInput;
		result = prime * result + IdOutput;
		result = prime * result + IdPanel;
		result = prime * result + IdReader;
		result = prime * result + TerminalId;
		result = prime * result + ((bCameraPopup == null) ? 0 : bCameraPopup.hashCode());
		result = prime * result + ((dtEventReal == null) ? 0 : dtEventReal.hashCode());
		result = prime * result + ((dtEventUpload == null) ? 0 : dtEventUpload.hashCode());
		result = prime * result + eAlarmHandler;
		result = prime * result + ((iCardCode == null) ? 0 : iCardCode.hashCode());
		result = prime * result + iEventNum;
		result = prime * result + iEventSource;
		result = prime * result + iEventSubType;
		result = prime * result + iEventType;
		result = prime * result + iSiteCode;
		result = prime * result + iSiteCodeInt;
		result = prime * result + ((remarks == null) ? 0 : remarks.hashCode());
		result = prime * result + ((tDesc == null) ? 0 : tDesc.hashCode());
		result = prime * result + ((tFullName == null) ? 0 : tFullName.hashCode());
		result = prime * result + wCarParkingSubGroup;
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
		VehicleEvents other = (VehicleEvents) obj;
		if (CameraId != other.CameraId)
			return false;
		if (IdAutoEvents != other.IdAutoEvents)
			return false;
		if (IdCardSlot != other.IdCardSlot)
			return false;
		if (IdDoor != other.IdDoor)
			return false;
		if (IdEmpNum != other.IdEmpNum)
			return false;
		if (IdEmpSlot != other.IdEmpSlot)
			return false;
		if (IdInput != other.IdInput)
			return false;
		if (IdOutput != other.IdOutput)
			return false;
		if (IdPanel != other.IdPanel)
			return false;
		if (IdReader != other.IdReader)
			return false;
		if (TerminalId != other.TerminalId)
			return false;
		if (bCameraPopup == null) {
			if (other.bCameraPopup != null)
				return false;
		} else if (!bCameraPopup.equals(other.bCameraPopup))
			return false;
		if (dtEventReal == null) {
			if (other.dtEventReal != null)
				return false;
		} else if (!dtEventReal.equals(other.dtEventReal))
			return false;
		if (dtEventUpload == null) {
			if (other.dtEventUpload != null)
				return false;
		} else if (!dtEventUpload.equals(other.dtEventUpload))
			return false;
		if (eAlarmHandler != other.eAlarmHandler)
			return false;
		if (iCardCode == null) {
			if (other.iCardCode != null)
				return false;
		} else if (!iCardCode.equals(other.iCardCode))
			return false;
		if (iEventNum != other.iEventNum)
			return false;
		if (iEventSource != other.iEventSource)
			return false;
		if (iEventSubType != other.iEventSubType)
			return false;
		if (iEventType != other.iEventType)
			return false;
		if (iSiteCode != other.iSiteCode)
			return false;
		if (iSiteCodeInt != other.iSiteCodeInt)
			return false;
		if (remarks == null) {
			if (other.remarks != null)
				return false;
		} else if (!remarks.equals(other.remarks))
			return false;
		if (tDesc == null) {
			if (other.tDesc != null)
				return false;
		} else if (!tDesc.equals(other.tDesc))
			return false;
		if (tFullName == null) {
			if (other.tFullName != null)
				return false;
		} else if (!tFullName.equals(other.tFullName))
			return false;
		if (wCarParkingSubGroup != other.wCarParkingSubGroup)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "VehicleEvents [IdAutoEvents=" + IdAutoEvents + ", IdEmpSlot=" + IdEmpSlot + ", tDesc=" + tDesc
				+ ", dtEventReal=" + dtEventReal + ", IdReader=" + IdReader + ", IdDoor=" + IdDoor + ", IdPanel="
				+ IdPanel + ", iEventType=" + iEventType + ", iEventSubType=" + iEventSubType + ", iEventSource="
				+ iEventSource + ", IdCardSlot=" + IdCardSlot + ", eAlarmHandler=" + eAlarmHandler + ", bCameraPopup="
				+ bCameraPopup + ", dtEventUpload=" + dtEventUpload + ", IdEmpNum=" + IdEmpNum + ", iEventNum="
				+ iEventNum + ", IdInput=" + IdInput + ", IdOutput=" + IdOutput + ", iSiteCode=" + iSiteCode
				+ ", iCardCode=" + iCardCode + ", tFullName=" + tFullName + ", CameraId=" + CameraId
				+ ", wCarParkingSubGroup=" + wCarParkingSubGroup + ", iSiteCodeInt=" + iSiteCodeInt + ", TerminalId="
				+ TerminalId + ", remarks=" + remarks + "]";
	}

	
}