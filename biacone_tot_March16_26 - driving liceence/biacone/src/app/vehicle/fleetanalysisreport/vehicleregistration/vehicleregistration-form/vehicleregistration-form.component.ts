import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, SimpleChanges, OnChanges } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { VehicleRegistration } from '../../../models/vehicleregistration.model';
import { VendorbusesService } from '../../../services/vendorbuses.service';
import { Vendorbuses } from 'src/app/vehicle/models/Vendorbuses.model';
import { VehicleRegistrationService } from '../../../services/vehicleregistration.service';
import { VendorbusesListComponent } from '../../vendorbuses/vendorbuses-list/vendorbuses-list.component';
import { MessageService } from 'primeng/api';
import { FirmRegistrationService } from '../../../../vendor/services/firmregistration.service';
import { FirmRegistrationModel } from '../../../../vendor/models/firmregistration.model';
import { Router, ActivatedRoute } from '@angular/router';
import { AuthService } from '../../../../auth.service';
import { VehicleMasterModel } from '../../../models/vehiclemasters.model';
import { VehicleMastersService } from '../../../services/vehiclemasters.services';

@Component({
    selector: 'app-vehicleregistration-form',
    templateUrl: './vehicleregistration-form.component.html',
    styleUrls: ['./vehicleregistration-form.component.css']
})
export class VehicleregistrationFormComponent implements OnInit {

    registrationForm: FormGroup;
    @Input() details: VehicleRegistration;
    @Input() action: string;
    @Output() visitorType = new EventEmitter();
    @Input() disabled = false;
    submitted = false; requiredmsg = false;
    selectedRegId: number;
    vendorbuslst: Array<Vendorbuses>; currentDate = new Date();
    firmReglst: FirmRegistrationModel[] = [];
    vendorId = 0; selectedDocument: File; documentUpload = ""; status = true;
    vehiclemasterlst: VehicleMasterModel[] = [];
    vehicleReglist=Array<VehicleRegistration>();vehicleReglistbyunitandvendorcount=0;unitId=0;noofCount=0;
    constructor(private router: Router, private route: ActivatedRoute, private fb: FormBuilder, private vendorbusService: VendorbusesService, private registrationService: VehicleRegistrationService, private messageService: MessageService, private firmegSerive: FirmRegistrationService, private authService: AuthService, private vehiclemasterServices: VehicleMastersService) {
      this.unitId=  this.authService.getUser().unitId;
        this.route.queryParams.subscribe(params => {
            this.vendorId = params["firmregId"];
            this.noofCount=params["noofcount"];
        });
    }

    ngOnInit() {
        this.selectedRegId = 0;
        this.createForm();
        const startDateIn = new Date();
        this.registrationForm.get('manufactureDate').setValue(startDateIn);
        this.registrationForm.get('vehicleType').setValue('');
        //this.getVindorbuses();
        this.getvenodrFirmList();
        this.VehicletypeMaters();
        this.getAllVehicleRegNos();
        this.registrationService.vehicleregistrationActionObservable.subscribe((regId: number) => {
            if (regId) {
                this.selectedRegId = regId;
                this.registrationService.getVehicleregistration(regId).subscribe((regdetails: VehicleRegistration) => {
                    this.populateRegistraionDetais(regdetails);
                    console.log(regdetails);
                });
            }
            this.requiredmsg = false;
        });

    }
    getAllVehicleRegNos() {
        this.registrationService.getallVehicleregistrations().subscribe((regdetails: VehicleRegistration[]) => {
            this.vehicleReglist = regdetails;
            this.vehicleReglistbyunitandvendorcount=this.vehicleReglist.filter(s=>s.unitID==this.unitId && s.vendorId==this.vendorId).length+1;
        });
    }
    createForm() {
        this.registrationForm = this.fb.group({
            // vendorId: ['', Validators.required],
            vehicleRegNo: ['', Validators.required],
            manufacture: ['', Validators.required],
            manufactureDate: ['', Validators.required],
            seatingCapaciy: ['', Validators.required],
            description: [''],
            vehicleType: ['', Validators.required]

        });

        if (this.registrationForm.valid) {
            this.disabled = true;
        }
    }
    VehicletypeMaters() {
        this.vehiclemasterServices.getallVehicleMasterss().subscribe((masterlst: VehicleMasterModel[]) => {
            masterlst.forEach(data => {
                if (data.status == true) {
                    this.vehiclemasterlst.push(data);
                }
            });

        });
    }
    RegistrationFormreset() {
        this.registrationForm.reset();
        //this.registrationForm.get('vendorId').setValue('');
        const startDateIn = new Date();
        this.registrationForm.get('manufactureDate').setValue(this.formatDate(startDateIn));
        this.registrationForm.get('vehicleType').setValue('');
        this.selectedDocument = null;
    }
    onSelectedDocChange(event) {
        if (event.target.files.length > 0) {
            this.selectedDocument = event.target.files[0];
        }
    }
    populateRegistraionDetais(getRegdetails: VehicleRegistration) {
        // this.registrationForm.get("vendorId").setValue(getRegdetails.vendorId);
        this.registrationForm.get("vehicleRegNo").setValue(getRegdetails.vehicleRegNo);
        this.registrationForm.get("manufacture").setValue(getRegdetails.manufacture);
        //const manufactureDate = new Date(getRegdetails.manufactureDate);
        this.registrationForm.get("manufactureDate").setValue(getRegdetails.manufactureDate);
        this.registrationForm.get("seatingCapaciy").setValue(getRegdetails.seatingCapaciy);
        this.registrationForm.get("description").setValue(getRegdetails.description);
        this.registrationForm.get("vehicleType").setValue(getRegdetails.vehicleType);
        this.documentUpload = getRegdetails.documentUpload;
        this.status = getRegdetails.isActive;
    }
    registerVehicle() {
        if (this.registrationForm.valid) {
            this.requiredmsg = false;
            const RegistraionData = this.registrationForm.value;
            var regno = String(this.registrationForm.get("vehicleRegNo").value);
             var regflag = true;
            for (let regData in this.vehicleReglist) {
                if (regno.toLowerCase() == this.vehicleReglist[regData].vehicleRegNo.toLowerCase() && this.selectedRegId == 0) {
                    regflag = false
                }
            }
            if(this.noofCount>=this.vehicleReglistbyunitandvendorcount){
                if (regflag) {
                    RegistraionData.vehicleRegNo = regno.toUpperCase();
                    RegistraionData.vendorId = this.vendorId;
                    RegistraionData.unitID = this.authService.getUser().unitId;
                    RegistraionData.manufactureDate = this.formatDate(this.registrationForm.get("manufactureDate").value);
                    if (this.selectedRegId == 0) {
                        RegistraionData.vehicleRegId = this.selectedRegId;
                        RegistraionData.isActive = true;
                        // RegistraionData.effectiveDate=new Date();
                        this.registrationService.addVehicleregistration(RegistraionData).subscribe((response: any) => {
                            if (response) {
                                const uploadImageData = new FormData();
                                uploadImageData.append('vehicleRegId', response.vehicleRegId);
                                if (this.selectedDocument != undefined || this.selectedDocument != null) {
                                    uploadImageData.append('documentUploadUrl', this.selectedDocument, this.selectedDocument.name);
                                    this.registrationService.uploadDocument(uploadImageData).subscribe((response: any) => {
                                        this.messageService.add({ severity: 'success', summary: 'Vehicle Registraion added successfully', detail: '', sticky: false });
                                        this.registrationService.notifyVehicleregistrationCreated();
                                    });
                                }
                                else {
                                    this.messageService.add({ severity: 'success', summary: 'Vehicle Registraion added successfully', detail: '', sticky: false });
                                    this.registrationService.notifyVehicleregistrationCreated();
                                }
                                this.RegistrationFormreset();
                                this.selectedRegId = 0;
    
                            }
                        });
                    }
                    else {
                        RegistraionData.vehicleRegId = this.selectedRegId;
                        RegistraionData.documentUpload = this.documentUpload;
                        RegistraionData.isActive = this.status;
                        this.registrationService.addVehicleregistration(RegistraionData).subscribe((response: any) => {
                            if (response) {
                                const uploadImageData = new FormData();
                                uploadImageData.append('vehicleRegId', response.vehicleRegId);
                                if (this.selectedDocument != undefined || this.selectedDocument != null) {
                                    uploadImageData.append('documentUploadUrl', this.selectedDocument, this.selectedDocument.name);
                                    this.registrationService.uploadDocument(uploadImageData).subscribe((response: any) => {
                                        this.messageService.add({ severity: 'success', summary: 'Vehicle Registraion update successfully', detail: '', sticky: false });
                                        this.registrationService.notifyVehicleregistrationCreated();
                                    });
                                }
                                else {
                                    
                                    this.messageService.add({ severity: 'success', summary: 'Vehicle Registraion update successfully', detail: '', sticky: false });
                                    this.registrationService.notifyVehicleregistrationCreated();
                                }
                                this.RegistrationFormreset();
                                this.selectedRegId = 0;
                            }
                        });
                    }
                }
                else{
                    this.messageService.add({ severity: 'error', summary: ' This vehicle registraion number already exist', detail: '', sticky: false });
                }
            }else{
                this.messageService.add({ severity: 'error', summary: 'you can apply maximum ' + this.noofCount + ' no of vehicles only ', detail: '', sticky: false });
               
            }
           
        }
        else {
            this.requiredmsg = true;
        }
    }
    getVindorbuses() {
        this.vendorbusService.getallVendorBusses().subscribe((response: [any]) => {
            this.vendorbuslst = response;
            // console.log(this.vendorbuslst);
        });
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
