import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, SimpleChanges, OnChanges } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { VehicleRegistration } from '../../../../vehicle/models/vehicleregistration.model';

import { VehicleRegistrationService } from '../../../../vehicle/services/vehicleregistration.service';
import { MessageService } from 'primeng/api';
import { LabourPassRequestServices } from './../../../services/labour-passrequest.services';
import { LabourPassRequestModel, Labourpasslistmodel } from '../../../models/labour-passrequest.model';
import { Router, ActivatedRoute } from '@angular/router';
import { AuthService } from './../../../../auth.service';
import { Organization } from 'src/app/admin/models/organization.model';
import { OrganizationService } from 'src/app/admin/organization.service';
import { FirmRegistrationModel } from '../../../../vendor/models/firmregistration.model'
import { FirmRegistrationService } from '../../../../vendor/services/firmregistration.service';
@Component({
  selector: 'app-labour-passrequest-form',
  templateUrl: './labour-passrequest-form.component.html',
  styleUrls: ['./labour-passrequest-form.component.css']
})
export class LabourPassrequestFormComponent implements OnInit {

  labourPassForm: FormGroup;
  firmregdetails: Array<FirmRegistrationModel>;
  @Input() action: string;
  @Output() visitorType = new EventEmitter();
  @Input() disabled = false;
  submitted = false; requiredmsg = false;
  selectedPollId: number; sno = 1;
  vehiclereglst: VehicleRegistration[] = []; currentDate = new Date(); labourlst: Labourpasslistmodel[] = []; vehicleRegId = 0;
  organizationUnits: Array<Organization>;
  labourrqestlst: LabourPassRequestModel[] = []; labourpassId = 0; isActive = true; status = ""; submission = "Not Applied"; rejectedRemarks = "";
  selectedPhoto: File; isselectedPhoto = false;photourl="";
  constructor(private router: Router, private route: ActivatedRoute, private fb: FormBuilder, private orgService: OrganizationService, private labourpassService: LabourPassRequestServices, private registrationService: VehicleRegistrationService, private messageService: MessageService, private authService: AuthService, private firmegSerive: FirmRegistrationService) {
    this.createForm();
    const startDateIn = new Date();
    this.labourPassForm.get('requestDate').setValue(this.formatDate(startDateIn));

  }
  ngOnInit() {
    this.getOrganizationUnitlist();
    this.retrieveRegistraiondetails();
    this.retrievefirmregdetails();
    this.labourlst = [];
    // this.Addlabourpass();
    this.labourpassService.labourPassRequestActionObservable.subscribe((labourId: number) => {
      if (labourId) {
        this.labourpassId = labourId;
        this.labourpassService.getlabourPassRequest(labourId).subscribe((laboourpassRequest: LabourPassRequestModel) => {
          this.populatelabourData(laboourpassRequest);
        });
      }
      this.requiredmsg = false;
    });
  }
  onselectedPhoto(event) {
    if (event.target.files.length > 0) {
      this.selectedPhoto = event.target.files[0];
    }
  }
  populatelabourData(labourData: LabourPassRequestModel) {
    this.labourPassForm.get("contractorId").setValue(labourData.contractorId);
    this.labourPassForm.get("requestDate").setValue(this.formatDate(labourData.requestDate));
    this.labourPassForm.get("purpose").setValue(labourData.purpose);
    this.labourPassForm.get("workUnitId").setValue(labourData.workUnitId);
    this.labourPassForm.get("letterNo").setValue(labourData.letterNo);
    this.labourPassForm.get("passFor").setValue(labourData.passFor);
    this.labourPassForm.get("typeOfPass").setValue(labourData.typeOfPass);
    this.labourPassForm.get("passValidityMonths").setValue(labourData.passValidityMonths);
    this.labourPassForm.get("name").setValue(labourData.name);
    this.labourPassForm.get("village").setValue(labourData.village);
    this.labourPassForm.get("vehicleNo").setValue(labourData.vehicleNo);
    this.labourPassForm.get("aadharNumber").setValue(labourData.aadharNumber);
    this.labourPassForm.get("mobileNo").setValue(labourData.mobileNo);
    //this.labourPassForm.get("photo").setValue(labourData.photo);
    this.labourPassForm.get("remarks").setValue(labourData.remarks);
    this.isActive = labourData.isActive;
    this.status = labourData.status;
    this.status = labourData.status;
    this.submission = labourData.submission;
    this.rejectedRemarks = labourData.rejectedRemarks;
    this.photourl=labourData.photo;
    this.sno = 1; this.labourrqestlst = []; this.labourlst = [];
    // this.labourlst.push({ labourPassId: labourData.labourPassId, sno: this.sno++, name: labourData.name, village: labourData.village, vehicleNo: labourData.vehicleNo, aadharNumber: labourData.aadharNumber, mobileNo: labourData.mobileNo, photo: labourData.photo, remarks: labourData.remarks })
    //this.labourlst.push({ labourPassId: 0, sno: this.sno++, name: "", village: "", vehicleNo: "", aadharNumber: "", mobileNo: "", photo: "", remarks: "" })
  }
  createForm() {

    this.labourPassForm = this.fb.group({
      // vendorId: ['', Validators.required],
      contractorId: ['', Validators.required],
      requestDate: ['', Validators.required],
      purpose: ['', Validators.required],
      workUnitId: ['', Validators.required],
      letterNo: ['', Validators.required],
      passFor: ['', Validators.required],
      typeOfPass: ['', Validators.required],
      passValidityMonths: ['', Validators.required],
      name: ['', Validators.required],
      village: ['', Validators.required],
      vehicleNo: ['', Validators.required],
      aadharNumber: ['', Validators.required],
      mobileNo: ['', Validators.required],
      //photo: ['', Validators.required],
      remarks: ['', Validators.required],
    });

    if (this.labourPassForm.valid) {
      this.disabled = true;
    }

  }
  formReset() {
    this.labourPassForm.reset();
    this.labourPassForm.get('contractorId').setValue('');
    this.labourPassForm.get('workUnitId').setValue('');
    this.labourPassForm.get('passFor').setValue('');
    this.labourPassForm.get('passValidityMonths').setValue('');
    this.labourPassForm.get('vehicleNo').setValue('');
    const startDateIn = new Date();
    this.labourPassForm.get('requestDate').setValue(this.formatDate(startDateIn));
    this.selectedPhoto=null;
  }
  getOrganizationUnitlist() {
    // console.log('getOrganizationUnits');
    this.orgService.getOrganizationUnits().subscribe((response: any) => {
      this.organizationUnits = response;
    });
  }
  retrieveRegistraiondetails() {
    var unitid = this.authService.getUser().unitId;;
    this.registrationService.getDetailsByUnitID(unitid).subscribe((response: any) => {
      this.vehiclereglst = response;

    });
  }
  retrievefirmregdetails() {
    this.firmegSerive.getallfirmregistration().subscribe((response: any) => {
      
      this.firmregdetails = response;

    });
  }
  getlabourlst() {
    var contractorId = this.labourPassForm.get("contractorId").value; this.sno = 1; this.labourrqestlst = []; this.labourlst = [];
    if (contractorId) {
      this.labourpassService.getByContractorId(contractorId).subscribe((response: any) => {
        this.labourrqestlst = response;
        if (this.labourrqestlst.length > 0) {
          this.labourrqestlst.forEach(element => {
            this.labourlst.push({ labourPassId: element.labourPassId, sno: this.sno++, name: element.name, village: element.village, vehicleNo: element.vehicleNo, aadharNumber: element.aadharNumber, mobileNo: element.mobileNo, photo: element.photo, remarks: element.remarks })
          });
        }
        this.labourlst.push({ labourPassId: 0, sno: this.sno++, name: "", village: "", vehicleNo: "", aadharNumber: "", mobileNo: "", photo: "", remarks: "" })
      });
    }
    else {
      this.labourlst.push({ labourPassId: 0, sno: this.sno++, name: "", village: "", vehicleNo: "", aadharNumber: "", mobileNo: "", photo: "", remarks: "" })
    }
  }
  SavePassRequest() {
    if (this.labourPassForm.valid) {
      const labourpassRequest = new LabourPassRequestModel();
      labourpassRequest.labourPassId = this.labourpassId;
      labourpassRequest.requestUnitId = this.authService.getUser().unitId;
      labourpassRequest.contractorId = this.labourPassForm.get("contractorId").value;
      labourpassRequest.requestDate = this.formatDate(this.labourPassForm.get("requestDate").value);
      labourpassRequest.purpose = this.labourPassForm.get("purpose").value;
      labourpassRequest.workUnitId = this.labourPassForm.get("workUnitId").value;
      labourpassRequest.letterNo = this.labourPassForm.get("letterNo").value;
      labourpassRequest.passFor = this.labourPassForm.get("passFor").value;
      labourpassRequest.typeOfPass = this.labourPassForm.get("typeOfPass").value;
      labourpassRequest.passValidityMonths = this.labourPassForm.get("passValidityMonths").value;
      labourpassRequest.name = this.labourPassForm.get("name").value;
      labourpassRequest.village = this.labourPassForm.get("village").value;
      labourpassRequest.vehicleNo = this.labourPassForm.get("vehicleNo").value;
      labourpassRequest.aadharNumber = this.labourPassForm.get("aadharNumber").value;
      labourpassRequest.mobileNo = this.labourPassForm.get("mobileNo").value;
      labourpassRequest.photo = this.photourl;
      labourpassRequest.remarks = this.labourPassForm.get("remarks").value;
      labourpassRequest.isActive = this.isActive;
      labourpassRequest.status = this.status;
      labourpassRequest.submission = this.submission;
      labourpassRequest.rejectedRemarks = this.rejectedRemarks;
      this.labourpassService.addlabourPassRequest(labourpassRequest).subscribe((response: any) => {
        const uploadImageData = new FormData();
        uploadImageData.append('labourPassId', response.labourPassId + "");
        if (this.selectedPhoto != undefined&& this.selectedPhoto != null) {
          uploadImageData.append('photourl', this.selectedPhoto, this.selectedPhoto.name);
          this.labourpassService.uploadlabourPhoto(uploadImageData).subscribe((response: any) => {
          });
        }
        this.labourpassService.notifylabourPassRequestCreated();
        this.labourpassId = 0;
        this.formReset();
        this.messageService.add({ severity: 'success', summary: 'Temporary Labour Pass Request Save Successfully', detail: '', sticky: false });

      });
    }

  }
  ApplyPassRequest() {


  }
  ClearPassRequest() {

  }
  Addlabourpass() {
    this.labourlst.push({ labourPassId: 0, sno: this.sno++, name: "", village: "", vehicleNo: "", aadharNumber: "", mobileNo: "", photo: "", remarks: "" });
  }
  formatDate(date) {
    var d = new Date(date),
      month = '' + (d.getMonth() + 1),
      day = '' + d.getDate(),
      year = d.getFullYear();

    if (month.length < 2)
      month = '0' + month;
    if (day.length < 2)
      day = '0' + day;

    return [year, month, day].join('-');
  }

}
