import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, SimpleChanges, OnChanges } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { VendorDriverModel } from '../../models/vendordriver.model';
import { VendorDriverService } from '../../services/vendordriver.services';
import { MessageService } from 'primeng/api';
import { FirmRegistrationService } from '../../../vendor/services/firmregistration.service';
import { FirmRegistrationModel } from '../../../vendor/models/firmregistration.model';
import { AuthService } from '../../../auth.service';
import { Router, ActivatedRoute } from '@angular/router';
import { FirmRegistrationStffService } from '../../services/firmregistrationstaff.service';
import { VehicleRegistrationService } from '../../../vehicle/services/vehicleregistration.service';
@Component({
    selector: 'app-driver-form',
    templateUrl: './driver-form.component.html',
    styleUrls: ['./driver-form.component.css']
})
export class DriverFormComponent implements OnInit {
    vendorForm: FormGroup;
    @Input() details: VendorDriverModel;
    @Input() action: string;
    @Output() visitorType = new EventEmitter();
    @Input() disabled = false;
    submitted = false; requiredmsg = false;
    selectedfittId: number; selectedDriverId = 0;
    vehiclereglst = []; currentDate = new Date();
    firmReglst: FirmRegistrationModel[] = []; vendorId = 0; status = "Active";
    selectedDocument: File; documentUpload = ""; unitID; noofcount = 0; nooflst = 0;
    constructor(private router: Router, private route: ActivatedRoute, private fb: FormBuilder, private vendordriverService: VendorDriverService, private messageService: MessageService, private firmegSerive: FirmRegistrationService, private authService: AuthService, private firmegStaffSerive: FirmRegistrationStffService, private registrationService: VehicleRegistrationService) {
        this.route.queryParams.subscribe(params => {
            this.vendorId = params["firmregId"];
            this.unitID = this.authService.getUser().unitId;
            this.firmegStaffSerive.getfirmRegStaffValues(this.unitID, this.vendorId).subscribe((staffData: any) => {
                if (staffData.length > 0) {
                    this.noofcount = staffData[0].noOfContractDrivers == null ? 0 : staffData[0].noOfContractDrivers;
                }
            });
            this.vendordriverService.getVendorDriverbyUnitVendorID(this.unitID, this.vendorId).subscribe((response: VendorDriverModel[]) => {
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
        const startDateIn = new Date();
        this.vendorForm.get('dateOfBirth').setValue(this.formatDate(startDateIn));
        this.vendorForm.get('driverIdLicenseIdValidity').setValue(this.formatDate(startDateIn));
        this.vendorForm.get('driverIdLicenseIdAvaliable').setValue('true');
        this.selectedDriverId = 0;
        this.getVehicleRegNo();
        //this.getVindorbuses();
        // this.getvenodrFirmList();
        this.vendordriverService.VendorDriverActionObservable.subscribe((DriveID: number) => {
            if (DriveID) {
                this.selectedDriverId = DriveID;
                this.vendordriverService.getVendorDriver(DriveID).subscribe((driverData: VendorDriverModel) => {
                    this.populateDetais(driverData);
                    console.log(driverData);
                });
            }
            this.requiredmsg = false;
        });
        this.vendorForm.get('iDProofType').valueChanges.subscribe(val => {
            this.updateValidation(val);
          });
    }
    createForm() {
        this.vendorForm = this.fb.group({
            //vendorId: ['', Validators.required],
            driverName: ['', Validators.required],
            dateOfBirth: ['', Validators.required],
            contactNo: ['', Validators.required],
            iDProofType: ['', Validators.required],
            iDProofNo: ['', Validators.required],
            driverIdLicenseIdAvaliable: ['', Validators.required],
            driverIdLicenseIdValidity: ['', Validators.required],
            remarks: [''],
            photo: [''],
            village: [''],
            vehicleNo: [''],
            designation: [],
            gender: ['', Validators.required]
            // driverIdType: ['', Validators.required],
        });

        if (this.vendorForm.valid) {
            this.disabled = true;
        }
    }
    populateDetais(getDetails: VendorDriverModel) {
        //this.vendorForm.get("vendorId").setValue(getDetails.vendorId);
        this.vendorForm.get("driverName").setValue(getDetails.driverName);
        // const fitnessValidity = new Date(getDetails.fitnessValidity);
        this.vendorForm.get("dateOfBirth").setValue(getDetails.dateOfBirth);
        this.vendorForm.get("contactNo").setValue(getDetails.contactNo + "");
        this.vendorForm.get("iDProofType").setValue(getDetails.iDProofType + "");
        this.vendorForm.get("iDProofNo").setValue(getDetails.iDProofNo + "");
        this.vendorForm.get("driverIdLicenseIdAvaliable").setValue(getDetails.driverIdLicenseIdAvaliable);
        this.vendorForm.get("remarks").setValue(getDetails.remarks);
        this.vendorForm.get("village").setValue(getDetails.village);
        this.vendorForm.get("vehicleNo").setValue(getDetails.vehicleNo);
        this.vendorForm.get("designation").setValue(getDetails.designation);
        this.vendorForm.get("gender").setValue(getDetails.gender);
        //this.vendorForm.get("driverIdType").setValue(getDetails.driverIdType);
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
            const DriverData = this.vendorForm.value;
            DriverData.dateOfBirth = this.formatDate(this.vendorForm.get("dateOfBirth").value);
            DriverData.driverIdLicenseIdValidity = this.formatDate(this.vendorForm.get("driverIdLicenseIdValidity").value);
            DriverData.contractorId = this.vendorId;
            DriverData.unitID = this.authService.getUser().unitId;
            DriverData.status = this.status;
            if (this.selectedDriverId == 0) {
                if (this.noofcount > this.nooflst) {
                    DriverData.contractorDriverId = this.selectedDriverId;
                    this.firmegStaffSerive.ValidateIDProff(DriverData.iDProofNo).subscribe((idresponse: any) => {
                        if (idresponse.driver == "0") {
                            this.vendordriverService.addVendorDriver(DriverData).subscribe((response: any) => {
                                if (response) {
                                    const uploadImageData = new FormData();
                                    uploadImageData.append('contractorDriverId', response.contractorDriverId);
                                    if (this.selectedDocument != undefined || this.selectedDocument != null) {
                                        uploadImageData.append('photourl', this.selectedDocument, this.selectedDocument.name);
                                        this.vendordriverService.uploadDocument(uploadImageData).subscribe((response: any) => {
                                            this.messageService.add({ severity: 'success', summary: 'Driver added successfully', detail: '', sticky: false });
                                            this.vendordriverService.notifyVendorDriverreated();
                                        });
                                    } else {
                                        this.messageService.add({ severity: 'success', summary: 'Driver added successfully', detail: '', sticky: false });
                                        this.vendordriverService.notifyVendorDriverreated();
                                    }
                                    this.formreset();
                                    this.selectedDriverId = 0;
            
                                }
                            });
                        }
                        else {
                            this.messageService.add({ severity: 'error', summary: 'This Identity ID already exist', detail: '', sticky: false });
                        }
                    });
                }
                else {
                    this.messageService.add({ severity: 'error', summary: 'you can apply maximum ' + this.noofcount + ' no of people only ', detail: '', sticky: false });
                }
            }
            else {
                DriverData.contractorDriverId = this.selectedDriverId;
                DriverData.photo = this.documentUpload;
                this.vendordriverService.addVendorDriver(DriverData).subscribe((response: any) => {
                    if (response) {
                        
                        const uploadImageData = new FormData();
                        uploadImageData.append('contractorDriverId', response.contractorDriverId);
                        if (this.selectedDocument != undefined || this.selectedDocument != null) {
                            uploadImageData.append('photourl', this.selectedDocument, this.selectedDocument.name);
                            this.vendordriverService.uploadDocument(uploadImageData).subscribe((response: any) => {
                                this.messageService.add({ severity: 'success', summary: 'Driver update successfully', detail: '', sticky: false });
                                this.vendordriverService.notifyVendorDriverreated();
                            });
                        } else {
                            this.messageService.add({ severity: 'success', summary: 'Driver update successfully', detail: '', sticky: false });
                            this.vendordriverService.notifyVendorDriverreated();
                        }
                        this.formreset();
                        this.selectedDriverId = 0;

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
        this.vendorForm.get('iDProofType').setValue('');
        const startDateIn = new Date();
        this.vendorForm.get('dateOfBirth').setValue(this.formatDate(startDateIn));
        this.vendorForm.get('driverIdLicenseIdValidity').setValue(this.formatDate(startDateIn));
        this.vendorForm.get('driverIdLicenseIdAvaliable').setValue('true');
        this.vendorForm.get('vehicleNo').setValue('');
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

}
