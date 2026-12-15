import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, SimpleChanges, OnChanges } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { VehicleInsurance, VehicleInsuranceModel } from '../../../models/vehicleinsurance.model';
import { VehicleRegistration } from '../../../models/vehicleregistration.model';
import { VendorbusesService } from '../../../services/vendorbuses.service';
import { Vendorbuses } from 'src/app/vehicle/models/Vendorbuses.model';
import { VehicleRegistrationService } from '../../../services/vehicleregistration.service';
import { VehicleInsuranceService } from '../../../services/vehicleinsurance.service';
import { MessageService } from 'primeng/api';
import { FirmRegistrationService } from '../../../../vendor/services/firmregistration.service';
import { FirmRegistrationModel } from '../../../../vendor/models/firmregistration.model';
import { Router, ActivatedRoute } from '@angular/router';
import { AuthService } from '../../../../auth.service';
@Component({
    selector: 'app-vehicleinsurance-form',
    templateUrl: './vehicleinsurance-form.component.html',
    styleUrls: ['./vehicleinsurance-form.component.css']
})
export class VehicleinsuranceFormComponent implements OnInit {
    insuranceForm: FormGroup;
    @Input() details: VehicleInsurance;
    @Input() action: string;
    @Output() visitorType = new EventEmitter();
    @Input() disabled = false;
    submitted = false; requiredmsg = false;
    selectedfittId: number; selectedinsuranceId = 0;
    vendorbuslst: Array<Vendorbuses>;
    vehiclereglst = []; currentDate = new Date(); firmReglst: FirmRegistrationModel[] = [];
    vendorId = 0; selectedDocument: File; documentUpload = ""; status = true; insurancedetails: Array<VehicleInsuranceModel>;
    constructor(private router: Router, private route: ActivatedRoute, private fb: FormBuilder, private vendorbusService: VendorbusesService, private registrationService: VehicleRegistrationService, private insuranceService: VehicleInsuranceService, private messageService: MessageService, private firmegSerive: FirmRegistrationService, private authService: AuthService) {
        this.route.queryParams.subscribe(params => {
            this.vendorId = params["firmregId"];
        });
    }
    ngOnInit() {
        this.createForm();
        const startDateIn = new Date();
        this.retrieveInsurancedetails();
        this.insuranceForm.get('insuranceValidUpto').setValue(startDateIn);
        this.insuranceForm.get('isInsuranceSubmitted').setValue('true');
        this.insuranceForm.get('isInsuranceValid').setValue('true');
        this.selectedinsuranceId = 0;
        //this.getVindorbuses()
        this.getVehicleRegNo();
        ; this.getvenodrFirmList();
        this.insuranceService.VehicleinsuranceCreatedObservable.subscribe((resp: boolean) => {
            if (resp) {
                this.retrieveInsurancedetails();
            }
        });
        this.insuranceService.VehicleinsuranceActionObservable.subscribe((insuranceId: number) => {
            if (insuranceId) {
                this.selectedinsuranceId = insuranceId;
                this.insuranceService.getVehicleinsurance(insuranceId).subscribe((fitnessdata: VehicleInsurance) => {
                    this.populateInsurancesnDetais(fitnessdata);
                    console.log(fitnessdata);
                });
            }
            this.requiredmsg = false;
        });
        this.registrationService.VehicleregistrationCreatedObservable.subscribe((resp: boolean) => {
            if (resp) {
                this.getVehicleRegNo();
            }
        });
    }
    onSelectedDocChange(event) {
        if (event.target.files.length > 0) {
            this.selectedDocument = event.target.files[0];
        }
    }
    createForm() {
        this.insuranceForm = this.fb.group({
            //  vendorId: ['', Validators.required],
            vehicleRegId: ['', Validators.required],
            insuranceCompanyName: ['', Validators.required],
            basicPremium: ['', Validators.required],
            taxes: ['', Validators.required],
            insuranceValidUpto: ['', Validators.required],
            isInsuranceSubmitted: ['', Validators.required],
            isInsuranceValid: ['', Validators.required],
            remarks: [''],
        });

        if (this.insuranceForm.valid) {
            this.disabled = true;
        }
    }
    populateInsurancesnDetais(getDetails: VehicleInsurance) {
        // this.insuranceForm.get("vendorId").setValue(getDetails.vendorId);
        this.insuranceForm.get("vehicleRegId").setValue(getDetails.vehicleRegId);
        this.insuranceForm.get('vehicleRegId').disable();
        this.insuranceForm.get("insuranceCompanyName").setValue(getDetails.insuranceCompanyName);
        this.insuranceForm.get("basicPremium").setValue(getDetails.basicPremium);
        this.insuranceForm.get("taxes").setValue(getDetails.taxes);
        //const insuranceValidUpto = new Date(getDetails.insuranceValidUpto);
        this.insuranceForm.get("insuranceValidUpto").setValue(getDetails.insuranceValidUpto);
        this.insuranceForm.get("isInsuranceSubmitted").setValue(getDetails.isInsuranceSubmitted + "");
        this.insuranceForm.get("isInsuranceValid").setValue(getDetails.isInsuranceValid + "");
        this.insuranceForm.get("remarks").setValue(getDetails.remarks);
        this.documentUpload = getDetails.documentUpload;
        this.status = getDetails.isActive;
        this.getVehicleRegNo();
    }
    retrieveInsurancedetails() {
        var unitID = this.authService.getUser().unitId;
        this.insuranceService.getallVehicleinsurancesbyUnitId(unitID).subscribe((response: any) => {
            this.insurancedetails = response; 
        });
    }
    registerInsurance() {
        if (this.insuranceForm.valid) {
            this.requiredmsg = false;
            const InsuranceData = this.insuranceForm.value;
            InsuranceData.insuranceValidUpto = this.formatDate(this.insuranceForm.get("insuranceValidUpto").value);
            InsuranceData.vendorId = this.vendorId;
            InsuranceData.vehicleRegId=this.insuranceForm.get("vehicleRegId").value;
            InsuranceData.unitID = this.authService.getUser().unitId;
            if (this.selectedinsuranceId == 0) {
                InsuranceData.vehicleInsuranceId = this.selectedinsuranceId;
                InsuranceData.isActive = true;
                InsuranceData.createDate = new Date();
                var vehicleregId = Number(this.insuranceForm.get("vehicleRegId").value); var regflag = true;
                for (let data in this.insurancedetails) {
                    if (vehicleregId == this.insurancedetails[data].vehicleRegId) {
                        regflag = false
                    }
                }
                if (regflag) {
                    this.insuranceService.addVehicleinsurance(InsuranceData).subscribe((response: any) => {
                        if (response) {
                            const uploadImageData = new FormData();
                            uploadImageData.append('vehicleInsuranceId', response.vehicleInsuranceId);
                            if (this.selectedDocument != undefined || this.selectedDocument != null) {
                                uploadImageData.append('documentUploadUrl', this.selectedDocument, this.selectedDocument.name);
                                this.insuranceService.uploadDocument(uploadImageData).subscribe((response: any) => {
                                    this.messageService.add({ severity: 'success', summary: 'Vehicle Insurance added successfully', detail: '', sticky: false });
                                    this.insuranceService.notifyVehicleinsuranceCreated();
                                });
                            }
                            else {
                                this.messageService.add({ severity: 'success', summary: 'Vehicle Insurance added successfully', detail: '', sticky: false });
                                this.insuranceService.notifyVehicleinsuranceCreated();
                            }
                            this.selectedinsuranceId = 0;
                            this.formreset();

                        }
                    });
                }
                else {
                    this.messageService.add({ severity: 'error', summary: 'This vehicle registraion number already exist', detail: '', sticky: false });
                }
            }
            else {
                InsuranceData.isActive = this.status;
                InsuranceData.documentUpload = this.documentUpload;
                InsuranceData.vehicleInsuranceId = this.selectedinsuranceId;
                this.insuranceService.addVehicleinsurance(InsuranceData).subscribe((response: any) => {
                    if (response) {
                        const uploadImageData = new FormData();
                        uploadImageData.append('vehicleInsuranceId', response.vehicleInsuranceId);
                        if (this.selectedDocument != undefined || this.selectedDocument != null) {
                            uploadImageData.append('documentUploadUrl', this.selectedDocument, this.selectedDocument.name);
                            this.insuranceService.uploadDocument(uploadImageData).subscribe((response: any) => {
                                this.messageService.add({ severity: 'success', summary: 'Vehicle Insurance update successfully', detail: '', sticky: false });
                                this.insuranceService.notifyVehicleinsuranceCreated();
                            });
                        } else {
                            this.messageService.add({ severity: 'success', summary: 'Vehicle Insurance update successfully', detail: '', sticky: false });
                            this.insuranceService.notifyVehicleinsuranceCreated();
                        }
                        this.selectedinsuranceId = 0;
                        this.formreset();

                    }
                });
            }
            this.retrieveInsurancedetails();
        }
        else {
            this.requiredmsg = true;
        }
    }
    formreset() {
       // this.insuranceForm.reset();
        // this.insuranceForm.get('vendorId').setValue('');
        
        if(this.selectedinsuranceId!=0){
            this.insuranceForm.get('vehicleRegId').disable();
        }
        else{
            this.insuranceForm.get('vehicleRegId').setValue('');
            this.insuranceForm.get('vehicleRegId').enable();
        }
      
        const startDateIn = new Date();
        this.insuranceForm.get('insuranceValidUpto').setValue(this.formatDate(startDateIn));
        this.insuranceForm.get('isInsuranceSubmitted').setValue('true');
        this.insuranceForm.get('isInsuranceValid').setValue('true');
        this.insuranceForm.get("insuranceCompanyName").setValue('');
        this.insuranceForm.get("basicPremium").setValue('');
        this.insuranceForm.get("taxes").setValue('');
        this.insuranceForm.get("remarks").setValue('');
        this.selectedDocument = null;
    }
    getVindorbuses() {
        this.vendorbusService.getallVendorBusses().subscribe((response: [any]) => {
            if (response) {
                this.vendorbuslst = response;
                console.log(this.vendorbuslst);
            }
        });
    }
    getVehicleRegNo() {
        // var vendorid=this.insuranceForm.get('vendorId').value;
        //this.insuranceForm.get('vehicleRegId').setValue('');
        this.vehiclereglst = [];
        var unitid = this.authService.getUser().unitId;
        this.registrationService.getDetailsByVendorId(this.vendorId).subscribe((response: any) => {
            if (response) {
                this.vehiclereglst = [];
                response.forEach(element => {
                    if (element.unitID == unitid && element.isActive == true) {
                        this.vehiclereglst.push(element);
                    }
                });

                //this.vehiclereglst = this.vehiclereglst.filter(status=>status.isActive==true);
            }
        })
    }
    getvenodrFirmList() {
        this.firmegSerive.getallfirmregistration().subscribe((response: any) => {
            
            this.firmReglst = response;

        });
    }
    numberOnly(event): boolean {
        const charCode = (event.which) ? event.which : event.keyCode;
        if (charCode > 31 && (charCode < 48 || charCode > 57)) {
            return false;
        }
        return true;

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
