import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, SimpleChanges, OnChanges } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { VendorSupervisorModel } from '../../models/vendorsupervisor.model';
import { VendorSupervisorService } from '../../services/vendorsupervisor.services';
import { MessageService } from 'primeng/api';
import { FirmRegistrationService } from '../../../vendor/services/firmregistration.service';
import { FirmRegistrationModel } from '../../../vendor/models/firmregistration.model';
import { AuthService } from '../../../auth.service';
import { Router, ActivatedRoute } from '@angular/router';
import { FirmRegistrationStffService } from '../../services/firmregistrationstaff.service';
import { VehicleRegistrationService } from '../../../vehicle/services/vehicleregistration.service';
@Component({
    selector: 'app-supervisor-form',
    templateUrl: './supervisor-form.component.html',
    styleUrls: ['./supervisor-form.component.css']
})
export class SupervisorFormComponent implements OnInit {

    vendorForm: FormGroup;
    @Input() details: VendorSupervisorModel;
    @Input() action: string;
    @Output() visitorType = new EventEmitter();
    @Input() disabled = false;
    submitted = false; requiredmsg = false;
    selectedfittId: number; selectedSupperid = 0;
    vehiclereglst = []; currentDate = new Date();
    firmReglst: FirmRegistrationModel[] = []; vendorId = 0; status = "Active";
    selectedDocument: File; documentUpload = ""; unitID; noofcount = 0; nooflst = 0;
    constructor(private router: Router, private route: ActivatedRoute, private fb: FormBuilder, private vendorsuperService: VendorSupervisorService, private messageService: MessageService, private firmegStaffSerive: FirmRegistrationStffService, private authService: AuthService, private registrationService: VehicleRegistrationService) {
        this.route.queryParams.subscribe(params => {
            this.vendorId = params["firmregId"];
            this.unitID = this.authService.getUser().unitId;
            this.firmegStaffSerive.getfirmRegStaffValues(this.unitID, this.vendorId).subscribe((staffData: any) => {
                if (staffData.length > 0) {
                    this.noofcount = staffData[0].noOfSupervisingStaff == null ? 0 : staffData[0].noOfSupervisingStaff;
                }
            });
            this.vendorsuperService.getVendorSupervisorbyUnitVendorID(this.unitID, this.vendorId).subscribe((response: VendorSupervisorModel[]) => {
                response.forEach(data => {
                    if (data.status == 'Active') {
                        this.nooflst++;
                    }
                });
            });
        });
    }

    ngOnInit() {
        this.createForm();
        this.selectedSupperid = 0;
        this.getVehicleRegNo();
        //this.getVindorbuses();
        // this.getvenodrFirmList();
        this.vendorsuperService.VendorSupervisorActionObservable.subscribe((SupperID: number) => {
            if (SupperID) {
                this.selectedSupperid = SupperID;
                this.vendorsuperService.getVendorSupervisor(SupperID).subscribe((SuperData: VendorSupervisorModel) => {
                    this.populateDetais(SuperData);
                    console.log(SuperData);
                });
            }
            this.requiredmsg = false;
        });
        this.vendorForm.get('iDProofType').valueChanges.subscribe(val => {
            this.updateValidation(val);
          });
    }
    updateValidation(idProofType: string) {
        const idProofNumberControl = this.vendorForm.get('iDProofNo');
    
        if (!idProofNumberControl) return;
    
        // Clear existing validators
        idProofNumberControl.clearValidators();
    
        // Apply validation based on idProofType
        switch (idProofType) {
          case 'Aadhar Card':
            idProofNumberControl.setValidators([
              Validators.required,
              Validators.pattern(/^\d{12}$/) // Aadhar: 12-digit numeric
            ]);
            break;
    
          case 'Pan No':
            idProofNumberControl.setValidators([
              Validators.required,
              Validators.pattern(/^[A-Z]{5}[0-9]{4}[A-Z]{1}$/) // PAN format: ABCDE1234F
            ]);
            break;
    
          case 'Passport':
            idProofNumberControl.setValidators([
              Validators.required,
              Validators.pattern(/^[A-Z][0-9]{7}$/) // Passport: One letter followed by 7 digits
            ]);
            break;
    
          case 'Driving License':
            idProofNumberControl.setValidators([
              Validators.required,
            //   Validators.pattern(/^[A-Z]{2}[0-9]{2} [0-9]{4} [0-9]{7}$/) // DL format: XX00 0000 0000000
            ]);
            break;
    
          default:
            idProofNumberControl.setValidators([Validators.required]);
            break;
        }
    
        // Update validity
        idProofNumberControl.updateValueAndValidity();
      }
    
    createForm() {
        this.vendorForm = this.fb.group({
            //vendorId: ['', Validators.required],
            nameOfSupervisor: ['', Validators.required],
            designation: ['', Validators.required],
            contactNo: ['', Validators.required],
            iDProofType: ['', Validators.required],
            iDProofNo: ['', Validators.required],
            driverPhoneNo: [''],
            country: ['', Validators.required],
            passportNo: [''],
            visaType: [''],
            visaNo: [''],
            personalVehicleRegNo: [''],
            remarks: [''],
            photo: [''],
            village: [''],
            gender: ['', Validators.required]
        });

        if (this.vendorForm.valid) {
            this.disabled = true;
        }
    }
    populateDetais(getDetails: VendorSupervisorModel) {
        this.vendorForm.get("nameOfSupervisor").setValue(getDetails.nameOfSupervisor);
        this.vendorForm.get("designation").setValue(getDetails.designation);
        this.vendorForm.get("contactNo").setValue(getDetails.contactNo + "");
        this.vendorForm.get("iDProofType").setValue(getDetails.iDProofType + "");
        this.vendorForm.get("iDProofNo").setValue(getDetails.iDProofNo + "");
        this.vendorForm.get("driverPhoneNo").setValue(getDetails.driverPhoneNo);
        this.vendorForm.get("country").setValue(getDetails.country);
        this.vendorForm.get("passportNo").setValue(getDetails.passportNo);
        this.vendorForm.get("visaType").setValue(getDetails.visaType);
        this.vendorForm.get("visaNo").setValue(getDetails.visaNo);
        this.vendorForm.get("personalVehicleRegNo").setValue(getDetails.personalVehicleRegNo);
        this.vendorForm.get("village").setValue(getDetails.village);
        this.vendorForm.get("remarks").setValue(getDetails.remarks);
        this.vendorForm.get("gender").setValue(getDetails.gender);
        this.status = getDetails.status;
        this.documentUpload = getDetails.photo;
    }
    onSelectedDocChange(event) {
        if (event.target.files.length > 0) {
            this.selectedDocument = event.target.files[0];
        }
    }
    getVehicleRegNo() {
        this.vehiclereglst = [];
        this.registrationService.getVechilRegbyVendorId(this.vendorId).subscribe((response: any) => {
            if (response) {
                this.vehiclereglst = response;
            }
        })
    }
    registerVendor() {
        if (this.vendorForm.valid) {
            this.requiredmsg = false;
            const SuperData = this.vendorForm.value;
            SuperData.contractorId = this.vendorId;
            SuperData.unitID = this.authService.getUser().unitId;
            SuperData.status = this.status;
            if (this.selectedSupperid == 0) {
                if (this.noofcount > this.nooflst) {
                    SuperData.contractorSupervisoryId = this.selectedSupperid;
                    this.firmegStaffSerive.ValidateIDProff(SuperData.iDProofNo).subscribe((idresponse: any) => {
                        if (idresponse.supervisior == "0") {
                            this.vendorsuperService.addVendorSupervisor(SuperData).subscribe((response: any) => {
                                if (response) {
                                    const uploadImageData = new FormData();
                                    uploadImageData.append('contractorSupervisoryId', response.contractorSupervisoryId);
                                    if (this.selectedDocument != undefined || this.selectedDocument != null) {
                                        uploadImageData.append('photourl', this.selectedDocument, this.selectedDocument.name);
                                        this.vendorsuperService.uploadDocument(uploadImageData).subscribe((response: any) => {
                                            this.messageService.add({ severity: 'success', summary: 'Supervisor added successfully', detail: '', sticky: false });
                                            this.vendorsuperService.notifyVendorSupervisorreated();
                                        });
                                    } else {
                                        this.messageService.add({ severity: 'success', summary: 'Supervisor added successfully', detail: '', sticky: false });
                                        this.vendorsuperService.notifyVendorSupervisorreated();
                                    }
                                    this.formreset();
                                    this.selectedSupperid = 0;
                                    this.nooflst++;
                                }
                            });
                        }
                        else{
                            this.messageService.add({ severity: 'error', summary: 'This Identity ID already exist', detail: '', sticky: false });
                        }
                    });

                }
                else {
                    this.messageService.add({ severity: 'error', summary: 'you can apply maximum ' + this.noofcount + ' no of people only ', detail: '', sticky: false });
                }
            }
            else {
                SuperData.contractorSupervisoryId = this.selectedSupperid;
                SuperData.photo = this.documentUpload;
                this.vendorsuperService.addVendorSupervisor(SuperData).subscribe((response: any) => {
                    if (response) {
                        
                        const uploadImageData = new FormData();
                        uploadImageData.append('contractorSupervisoryId', response.contractorSupervisoryId);
                        if (this.selectedDocument != undefined || this.selectedDocument != null) {
                            uploadImageData.append('photourl', this.selectedDocument, this.selectedDocument.name);
                            this.vendorsuperService.uploadDocument(uploadImageData).subscribe((response: any) => {
                                this.messageService.add({ severity: 'success', summary: 'Supervisor update successfully', detail: '', sticky: false });
                                this.vendorsuperService.notifyVendorSupervisorreated();
                            });
                        } else {
                            this.messageService.add({ severity: 'success', summary: 'Supervisor update successfully', detail: '', sticky: false });
                            this.vendorsuperService.notifyVendorSupervisorreated();
                        }
                        this.formreset();
                        this.selectedSupperid = 0;
                    }
                });
            }
        }
        else {
            this.requiredmsg = true;
        }
    }
    formreset() {
        this.vendorForm.reset();
        this.vendorForm.get('country').setValue('');
        this.vendorForm.get('iDProofType').setValue('');
        this.vendorForm.get('personalVehicleRegNo').setValue('');

    }
    checkForeign() {
        if (this.vendorForm.controls['country'].value == 'Foreign') {
            this.vendorForm.controls['passportNo'].setValidators([Validators.required]);
            this.vendorForm.controls['passportNo'].updateValueAndValidity();
            this.vendorForm.controls['visaType'].setValidators([Validators.required]);
            this.vendorForm.controls['visaType'].updateValueAndValidity();
            this.vendorForm.controls['visaNo'].setValidators([Validators.required]);
            this.vendorForm.controls['visaNo'].updateValueAndValidity();
        }
        else {
            this.vendorForm.controls['passportNo'].clearValidators();
            this.vendorForm.controls['passportNo'].updateValueAndValidity();
            this.vendorForm.controls['visaType'].clearValidators();
            this.vendorForm.controls['visaType'].updateValueAndValidity();
            this.vendorForm.controls['visaNo'].clearValidators();
            this.vendorForm.controls['visaNo'].updateValueAndValidity();
        }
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

