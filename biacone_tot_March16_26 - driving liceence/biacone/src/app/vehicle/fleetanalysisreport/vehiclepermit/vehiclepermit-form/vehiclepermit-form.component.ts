import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, SimpleChanges, OnChanges } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { VehiclePermit, VehiclePermimodel } from '../../../models/vehiclepermit.model';
import { VehicleRegistration } from '../../../models/vehicleregistration.model';
import { VendorbusesService } from '../../../services/vendorbuses.service';
import { Vendorbuses } from 'src/app/vehicle/models/Vendorbuses.model';
import { VehicleRegistrationService } from '../../../services/vehicleregistration.service';
import { VehiclePermitService } from '../../../services/vehiclepermit.service';
import { MessageService } from 'primeng/api';
import { FirmRegistrationService } from '../../../../vendor/services/firmregistration.service';
import { FirmRegistrationModel } from '../../../../vendor/models/firmregistration.model';
import { AuthService } from '../../../../auth.service';
import { Router, ActivatedRoute } from '@angular/router';
@Component({
    selector: 'app-vehiclepermit-form',
    templateUrl: './vehiclepermit-form.component.html',
    styleUrls: ['./vehiclepermit-form.component.css']
})
export class VehiclepermitFormComponent implements OnInit {
    permitForm: FormGroup;
    @Input() details: VehiclePermit;
    @Input() action: string;
    @Output() visitorType = new EventEmitter();
    @Input() disabled = false;
    submitted = false; requiredmsg = false;
    selectedpermittId = 0;
    vendorbuslst: Array<Vendorbuses>;
    vehiclereglst = []; currentDate = new Date(); permitdetails: Array<VehiclePermimodel>;
    firmReglst: FirmRegistrationModel[] = []; vendorId = 0; selectedDocument: File; documentUpload = ""; status = true;
    constructor(private router: Router, private route: ActivatedRoute, private fb: FormBuilder, private vendorbusService: VendorbusesService, private registrationService: VehicleRegistrationService, private permitService: VehiclePermitService, private messageService: MessageService, private firmegSerive: FirmRegistrationService, private authService: AuthService) {
        this.route.queryParams.subscribe(params => {
            this.vendorId = params["firmregId"];
        });
    }
    ngOnInit() {
        this.createForm();
        const startDateIn = new Date();
        this.permitForm.get('permitValidity').setValue(startDateIn);
        this.permitForm.get('isPermitSubmitted').setValue('true');
        this.permitForm.get('isPermitValid').setValue('true');
        //this.getVindorbuses();
        //this.getvenodrFirmList();
        this.retrievepermitdetails();
        this.getVehicleRegNo();
        this.permitService.VehiclepermitCreatedObservable.subscribe((resp: boolean) => {
            if (resp) {
                this.retrievepermitdetails();
            }
        });
        this.permitService.VehiclepermitActionObservable.subscribe((permitId: number) => {
            if (permitId) {
                this.selectedpermittId = permitId;
                this.permitService.getVehiclepermit(permitId).subscribe((permitdata: VehiclePermit) => {
                    this.populatePermitDetais(permitdata);
                    console.log(permitdata);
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
    createForm() {
        this.permitForm = this.fb.group({
            // vendorId: ['', Validators.required],
            vehicleRegId: ['', Validators.required],
            permitValidity: ['', Validators.required],
            isPermitSubmitted: ['', Validators.required],
            isPermitValid: ['', Validators.required],
            description: [''],
        });

        if (this.permitForm.valid) {
            this.disabled = true;
        }

    }
    onSelectedDocChange(event) {
        if (event.target.files.length > 0) {
            this.selectedDocument = event.target.files[0];
        }
    }
    retrievepermitdetails() {
        var unitID = this.authService.getUser().unitId;
        this.permitService.getallVehiclepermitbyunitId(unitID).subscribe((response: any) => {
            this.permitdetails= response; 
        });
    }
    populatePermitDetais(getDetails: VehiclePermit) {
        //this.permitForm.get("vendorId").setValue(getDetails.vendorId);
        this.permitForm.get("vehicleRegId").setValue(getDetails.vehicleRegId);
        this.permitForm.get('vehicleRegId').disable();
        //const permitValidity = new Date(getDetails.permitValidity);
        this.permitForm.get("permitValidity").setValue(getDetails.permitValidity);
        this.permitForm.get("isPermitSubmitted").setValue(getDetails.isPermitSubmitted + "");
        this.permitForm.get("isPermitValid").setValue(getDetails.isPermitValid + "");
        this.permitForm.get("description").setValue(getDetails.description);
        this.documentUpload = getDetails.documentUpload;
        this.status = getDetails.isActive;
        this.getVehicleRegNo();
    }
    registerPermit() {
        if (this.permitForm.valid) {
            this.requiredmsg = false;
            const PermitData = this.permitForm.value;
            PermitData.insuranceValidUpto = this.formatDate(this.permitForm.get("permitValidity").value);
            PermitData.vendorId = this.vendorId;
            PermitData.unitID = this.authService.getUser().unitId;
            PermitData.vehicleRegId=this.permitForm.get("vehicleRegId").value;
            if (this.selectedpermittId == 0) {
                PermitData.vehiclepermitId = this.selectedpermittId;
                PermitData.isActive = this.status;
                PermitData.createDate = new Date();
                var vehicleregId = Number(this.permitForm.get("vehicleRegId").value); var regflag = true;
                for (let data in this.permitdetails) {
                    if (vehicleregId == this.permitdetails[data].vehicleRegId) {
                        regflag = false
                    }
                }
                if (regflag) {
                    this.permitService.addVehiclepermit(PermitData).subscribe((response: any) => {
                        if (response) {
                            const uploadImageData = new FormData();
                            uploadImageData.append('vehiclepermitId', response.vehiclepermitId);
                            if (this.selectedDocument != undefined || this.selectedDocument != null) {
                                uploadImageData.append('documentUploadUrl', this.selectedDocument, this.selectedDocument.name);
                                this.permitService.uploadDocument(uploadImageData).subscribe((response: any) => {
                                    this.messageService.add({ severity: 'success', summary: 'Vehicle Permit added successfully', detail: '', sticky: false });
                                    this.permitService.notifyVehiclepermitCreated();
                                });
                            }
                            else {
                                this.messageService.add({ severity: 'success', summary: 'Vehicle Permit added successfully', detail: '', sticky: false });
                                this.permitService.notifyVehiclepermitCreated();
                            }
                            this.selectedpermittId = 0;
                            this.formreset();
                            this.retrievepermitdetails();

                        }
                    });
                }
                else {
                    this.messageService.add({ severity: 'error', summary: 'This vehicle registraion number already exist', detail: '', sticky: false });
                }
            }
            else {
                PermitData.isActive = true;
                PermitData.documentUpload = this.documentUpload;
                PermitData.vehiclepermitId = this.selectedpermittId;
                this.permitService.addVehiclepermit(PermitData).subscribe((response: any) => {
                    if (response) {
                        const uploadImageData = new FormData();
                        uploadImageData.append('vehiclepermitId', response.vehiclepermitId);
                        if (this.selectedDocument != undefined || this.selectedDocument != null) {
                            uploadImageData.append('documentUploadUrl', this.selectedDocument, this.selectedDocument.name);
                            this.permitService.uploadDocument(uploadImageData).subscribe((response: any) => {
                                this.messageService.add({ severity: 'success', summary: 'Vehicle Permit update successfully', detail: '', sticky: false });
                                this.permitService.notifyVehiclepermitCreated();
                            });
                        }
                        else {
                            this.messageService.add({ severity: 'success', summary: 'Vehicle Permit update successfully', detail: '', sticky: false });
                            this.permitService.notifyVehiclepermitCreated();
                        }
                        this.selectedpermittId = 0;
                        this.formreset();
                        this.retrievepermitdetails();

                    }
                });
            }

        }
        else {
            this.requiredmsg = true;
        }
    }
    formreset() {
        //this.permitForm.reset();
        //this.permitForm.get('vendorId').setValue('');
        if(this.selectedpermittId){
            this.permitForm.get('vehicleRegId').disable();
        }else{
        this.permitForm.get('vehicleRegId').setValue('');
        this.permitForm.get('vehicleRegId').enable();
        }
        const startDateIn = new Date();
        this.permitForm.get('permitValidity').setValue(this.formatDate(startDateIn));
        this.permitForm.get('isPermitSubmitted').setValue('true');
        this.permitForm.get('isPermitValid').setValue('true');
        this.permitForm.get("description").setValue('');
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
        // var vendorid=this.permitForm.get('vendorId').value;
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
