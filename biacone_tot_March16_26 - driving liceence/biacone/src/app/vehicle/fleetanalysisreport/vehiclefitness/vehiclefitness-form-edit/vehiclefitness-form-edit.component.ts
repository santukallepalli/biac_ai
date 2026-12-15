import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, SimpleChanges, OnChanges } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { VehicleFitness } from '../../../models/vehiclefitness.model';
import { VehicleRegistration } from '../../../models/vehicleregistration.model';
import { VendorbusesService } from '../../../services/vendorbuses.service';
import { VehicleRegistrationService } from '../../../services/vehicleregistration.service';
import { VehicleFitnessService } from '../../../services/vehiclefitness.service';
import { MessageService } from 'primeng/api';
import { FirmRegistrationService } from '../../../../vendor/services/firmregistration.service';
import { FirmRegistrationModel } from '../../../../vendor/models/firmregistration.model';
import { AuthService } from '../../../../auth.service';
import { Router, ActivatedRoute } from '@angular/router';
import { Vendorbuses } from 'src/app/vehicle/models/Vendorbuses.model';

@Component({
  selector: 'app-vehiclefitness-form-edit',
  templateUrl: './vehiclefitness-form-edit.component.html',
  styleUrls: ['./vehiclefitness-form-edit.component.css']
})
export class VehiclefitnessFormEditComponent implements OnInit {

  fitnessForm: FormGroup;
    @Input() details: VehicleFitness;
    @Input() action: string;
    @Output() visitorType = new EventEmitter();
    @Input() disabled = false;
    submitted = false; requiredmsg = false;
    selectedfittId: number;selectedFitnessId=0;
    vendorbuslst:Array<Vendorbuses>;
    vehiclereglst=[];currentDate=new Date();
    firmReglst: FirmRegistrationModel[]=[];vendorId = 0;vehicleRegId=0;selectedDocument: File;documentUpload="";status=true;
    constructor(private router: Router, private route: ActivatedRoute,private fb: FormBuilder, private vendorbusService: VendorbusesService, private registrationService: VehicleRegistrationService, private fitnessService: VehicleFitnessService,private messageService: MessageService,private firmegSerive: FirmRegistrationService,private authService: AuthService) { 
        
    }
    ngOnInit() {
        this.createForm();
        const startDateIn = new Date();
        this.fitnessForm.get('fitnessValidity').setValue(startDateIn);
        this.fitnessForm.get('isFitnessSubmitted').setValue('true');
        this.fitnessForm.get('isFitnessValid').setValue('true');
        this.selectedFitnessId = 0;
        //this.getVindorbuses();
       // this.getvenodrFirmList();
        this.getVehicleRegNo();
        this.route.queryParams.subscribe(params => {
          this.vehicleRegId = params["firmregId"];
          this.fitnessService.getVehiclefitnessByRegId(this.vehicleRegId).subscribe((fitnessdata: VehicleFitness) => {
            this.populateFitnessnDetais(fitnessdata);
            console.log(fitnessdata);
          });
        });
     
    }
    createForm() {
        this.fitnessForm = this.fb.group({
            //vendorId: ['', Validators.required],
            vehicleRegId: ['', Validators.required],
            fitnessValidity: ['', Validators.required],
            isFitnessSubmitted: ['',Validators.required],
            isFitnessValid: ['', Validators.required],
            description: ['', Validators.required],
        });
        
        if (this.fitnessForm.valid) {
            this.disabled = true;
        }
    }
    onSelectedDocChange(event) {
        if (event.target.files.length > 0) {
          this.selectedDocument = event.target.files[0];
        }
      }
    populateFitnessnDetais(getDetails: VehicleFitness) {
      this.vendorId=getDetails.vendorId;
    this.selectedFitnessId=getDetails.vehiclefitnessId;
        //this.fitnessForm.get("vendorId").setValue(getDetails.vendorId);
        this.fitnessForm.get("vehicleRegId").setValue(getDetails.vehicleRegId);
       // const fitnessValidity = new Date(getDetails.fitnessValidity);
        this.fitnessForm.get("fitnessValidity").setValue(getDetails.fitnessValidity);
        this.fitnessForm.get("isFitnessSubmitted").setValue(getDetails.isFitnessSubmitted+"");
        this.fitnessForm.get("isFitnessValid").setValue(getDetails.isFitnessValid+"");
        this.fitnessForm.get("description").setValue(getDetails.description);
        this.documentUpload=getDetails.documentUpload;
        this.status=getDetails.isActive;
        this.getVehicleRegNo();
    }
    registerFitness () {
        if (this.fitnessForm.valid) {
            this.requiredmsg = false;
            const FitnessData = this.fitnessForm.value;
            FitnessData.fitnessValidity=this.formatDate(this.fitnessForm.get("fitnessValidity").value);
            FitnessData.vendorId=this.vendorId;
            FitnessData.unitID=this.authService.getUser().unitId;
            FitnessData.documentUpload=this.documentUpload;
                FitnessData.vehiclefitnessId = this.selectedFitnessId;
                FitnessData.vehicleRegId=this.vehicleRegId;
                FitnessData.isActive=this.status;
                this.fitnessService.addVehiclefitness(FitnessData).subscribe((response: any) => {
                    if (response) {
                        const uploadImageData = new FormData();
                        uploadImageData.append('vehicleRegId', response.vehiclefitnessId);
                        if (this.selectedDocument != undefined || this.selectedDocument!=null) {
                            uploadImageData.append('documentUploadUrl', this.selectedDocument, this.selectedDocument.name);
                            this.registrationService.uploadDocument(uploadImageData).subscribe((response: any) => {
                                this.messageService.add({ severity: 'success', summary: 'Vehicle Fitness update successfully', detail: '', sticky: false });
                        this.fitnessService.notifyVehiclefitnessCreated();
                            });
                        }
                        else{ 
                        this.messageService.add({ severity: 'success', summary: 'Vehicle Fitness update successfully', detail: '', sticky: false });
                        this.fitnessService.notifyVehiclefitnessCreated();
                        }
                      
                    }
               
                });
            
        }
        else {
            this.requiredmsg = true;
        }
    }
    formreset() {
        this.fitnessForm.reset();
        //this.fitnessForm.get('vendorId').setValue('');
        this.fitnessForm.get('vehicleRegId').setValue('');
        const startDateIn = new Date();
        this.fitnessForm.get('fitnessValidity').setValue(this.formatDate(startDateIn));
        this.fitnessForm.get('isFitnessSubmitted').setValue('true');
        this.fitnessForm.get('isFitnessValid').setValue('true');    
    }
    getVindorbuses() {
        this.vendorbusService.getallVendorBusses().subscribe((response: [any]) => {
            if (response) { 
            this.vendorbuslst=response;
            console.log(this.vendorbuslst);
        }
        });
    }
    getVehicleRegNo(){
       // var vendorid=this.fitnessForm.get('vendorId').value;
       this.vehiclereglst=[];
       var unitid = this.authService.getUser().unitId;
       this.registrationService.getDetailsByVendorId(this.vendorId).subscribe((response: any) => {
        if (response) {
            this.vehiclereglst = [];
            response.forEach(element => {
                if (element.unitID == unitid && element.isActive==true) {
                    this.vehiclereglst.push(element);
                }
            });

            //this.vehiclereglst = this.vehiclereglst.filter(status=>status.isActive==true);
        }
    })
    }
    getvenodrFirmList(){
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
    formatDateCreateForm(date) {
        var d = new Date(date),
            month = '' + (d.getMonth() + 1),
            day = '' + d.getDate(),
            year = d.getFullYear();
    
        if (month.length < 2) 
            month = '0' + month;
        if (day.length < 2) 
            day = '0' + day;
    
        return [day, month, year].join('-');
    }

}

