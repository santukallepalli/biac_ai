import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, SimpleChanges, OnChanges } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { VendorworkerModel } from '../../models/vendorworker.model';
import { VendorWorkerService } from '../../services/vendorworker.services';
import { MessageService } from 'primeng/api';
import { FirmRegistrationService } from '../../../vendor/services/firmregistration.service';
import { FirmRegistrationModel } from '../../../vendor/models/firmregistration.model';
import { AuthService } from '../../../auth.service';
import { Router, ActivatedRoute } from '@angular/router';
import { FirmRegistrationStffService } from '../../services/firmregistrationstaff.service';
import { VehicleRegistrationService } from '../../../vehicle/services/vehicleregistration.service';
@Component({
    selector: 'app-worker-form',
    templateUrl: './worker-form.component.html',
    styleUrls: ['./worker-form.component.css']
})
export class WorkerFormComponent implements OnInit {

    vendorForm: FormGroup;
    @Input() details: VendorworkerModel;
    @Input() action: string;
    @Output() visitorType = new EventEmitter();
    @Input() disabled = false;
    submitted = false; requiredmsg = false;
    selectedfittId: number; selectedWorkerId = 0;
    vehiclereglst = []; currentDate = new Date();
    firmReglst: FirmRegistrationModel[] = []; vendorId = 0; status = "Active";
    selectedDocument: File; documentUpload = ""; unitID; noofcount = 0; nooflst = 0;
    constructor(private router: Router, private route: ActivatedRoute, private fb: FormBuilder, private vendorworkerService: VendorWorkerService, private messageService: MessageService, private firmegSerive: FirmRegistrationService, private authService: AuthService, private firmegStaffSerive: FirmRegistrationStffService, private registrationService: VehicleRegistrationService) {
        this.route.queryParams.subscribe(params => {
            this.vendorId = params["firmregId"];
            this.unitID = this.authService.getUser().unitId;
            this.firmegStaffSerive.getfirmRegStaffValues(this.unitID, this.vendorId).subscribe((staffData: any) => {
                if (staffData.length > 0) {
                    this.noofcount = staffData[0].noOfWorkers == null ? 0 : staffData[0].noOfWorkers;
                }
            });
            this.vendorworkerService.getVendorWorkerbyUnitVendorID(this.unitID, this.vendorId).subscribe((response: any) => {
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
        this.selectedWorkerId = 0;
        this.getVehicleRegNo();
        //this.getVindorbuses();
        // this.getvenodrFirmList();
        this.vendorworkerService.VendorWorkerActionObservable.subscribe((WorkerID: number) => {
            if (WorkerID) {
                this.selectedWorkerId = WorkerID;
                this.vendorworkerService.getVendorWorker(WorkerID).subscribe((WorkerData: VendorworkerModel) => {
                    this.populateDetais(WorkerData);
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
            nameOfWorker: ['', Validators.required],
            village: ['', Validators.required],
            iDProofType: ['', Validators.required],
            iDProofNo: ['', Validators.required],
            vehicleNo: [''],
            photo: [''],
            contactNo: [''],
            designation: [''],
            remarks: [''],
            gender: ['', Validators.required]
        });

        if (this.vendorForm.valid) {
            this.disabled = true;
        }
    }
    populateDetais(getDetails: VendorworkerModel) {
        //this.vendorForm.get("vendorId").setValue(getDetails.vendorId);
        this.vendorForm.get("nameOfWorker").setValue(getDetails.nameOfWorker);
        // const fitnessValidity = new Date(getDetails.fitnessValidity);
        this.vendorForm.get("village").setValue(getDetails.village);
        this.vendorForm.get("iDProofType").setValue(getDetails.iDProofType + "");
        this.vendorForm.get("iDProofNo").setValue(getDetails.iDProofNo + "");
        this.vendorForm.get("vehicleNo").setValue(getDetails.vehicleNo);
        //this.vendorForm.get("photo").setValue(getDetails.photo);
        this.vendorForm.get("contactNo").setValue(getDetails.contactNo);
        this.vendorForm.get("designation").setValue(getDetails.designation);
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
            const WorkerData = this.vendorForm.value;
            WorkerData.contractorId = this.vendorId;
            WorkerData.unitID = this.authService.getUser().unitId;
            WorkerData.status = this.status;
            if (this.selectedWorkerId == 0) {
                if (this.noofcount > this.nooflst) {
                    WorkerData.contractorDriverId = this.selectedWorkerId;
                    this.firmegStaffSerive.ValidateIDProff(WorkerData.iDProofNo).subscribe((idresponse: any) => {
                        if (idresponse.worker === "0") {
                            this.vendorworkerService.addVendorWorker(WorkerData).subscribe((response: any) => {
                                if (response) {

                                    const uploadImageData = new FormData();
                                    uploadImageData.append('contractorWorkerId', response.contractorWorkerId);
                                    if (this.selectedDocument != undefined || this.selectedDocument != null) {
                                        uploadImageData.append('photourl', this.selectedDocument, this.selectedDocument.name);
                                        this.vendorworkerService.uploadDocument(uploadImageData).subscribe((response: any) => {
                                            this.messageService.add({ severity: 'success', summary: 'Worker added successfully', detail: '', sticky: false });
                                            this.vendorworkerService.notifyVendorWorkerreated();
                                        });
                                    } else {
                                        this.messageService.add({ severity: 'success', summary: 'Worker added successfully', detail: '', sticky: false });
                                        this.vendorworkerService.notifyVendorWorkerreated();
                                    }
                                    this.formreset();
                                    this.selectedWorkerId = 0;
                                    this.nooflst++;
                                }
                            });
                        } else {
                            this.messageService.add({ severity: 'error', summary: 'This Identity ID already exist', detail: '', sticky: false });
                        }
                    });

                } else {
                    this.messageService.add({ severity: 'error', summary: 'you can apply maximum ' + this.noofcount + ' no of people only ', detail: '', sticky: false });
                }
            }

            else {
                WorkerData.contractorWorkerId = this.selectedWorkerId;
                WorkerData.photo = this.documentUpload;
                this.vendorworkerService.addVendorWorker(WorkerData).subscribe((response: any) => {
                    if (response) {
                        const uploadImageData = new FormData();
                        uploadImageData.append('contractorWorkerId', response.contractorWorkerId);
                        if (this.selectedDocument != undefined || this.selectedDocument != null) {
                            uploadImageData.append('photourl', this.selectedDocument, this.selectedDocument.name);
                            this.vendorworkerService.uploadDocument(uploadImageData).subscribe((response: any) => {
                                this.messageService.add({ severity: 'success', summary: 'Worker update successfully', detail: '', sticky: false });
                                this.vendorworkerService.notifyVendorWorkerreated();
                            });
                        } else {
                            this.messageService.add({ severity: 'success', summary: 'Worker update successfully', detail: '', sticky: false });
                            this.vendorworkerService.notifyVendorWorkerreated();
                        }
                        this.formreset();
                        this.selectedWorkerId = 0;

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
                    // Validators.pattern(/^[A-Z]{2}[0-9]{2} [0-9]{4} [0-9]{7}$/) // DL format: XX00 0000 0000000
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
